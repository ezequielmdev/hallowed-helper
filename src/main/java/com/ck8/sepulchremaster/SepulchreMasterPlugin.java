package com.ck8.sepulchremaster;

import com.ck8.sepulchremaster.analysis.PerformanceAnalysisService;
import com.ck8.sepulchremaster.equipment.EquipmentHelperService;
import com.ck8.sepulchremaster.equipment.GearCheckItem;
import com.ck8.sepulchremaster.floor.FloorDetectionService;
import com.ck8.sepulchremaster.floor.SepulchreFloor;
import com.ck8.sepulchremaster.guide.FloorGuideRepository;
import com.ck8.sepulchremaster.heatmap.HeatmapService;
import com.ck8.sepulchremaster.loot.LootTrackerService;
import com.ck8.sepulchremaster.model.ObstacleType;
import com.ck8.sepulchremaster.persistence.SepulchreStorageService;
import com.ck8.sepulchremaster.progression.ProgressionService;
import com.ck8.sepulchremaster.routes.RouteLibraryService;
import com.ck8.sepulchremaster.session.SessionTrackerService;
import com.ck8.sepulchremaster.tiles.ManualTileManager;
import com.ck8.sepulchremaster.tiles.ManualTileMinimapOverlay;
import com.ck8.sepulchremaster.tiles.ManualTileOverlay;
import com.ck8.sepulchremaster.tiles.MovingObstacleOverlay;
import com.ck8.sepulchremaster.ui.SepulchreMasterPanel;
import com.ck8.sepulchremaster.ui.SepulchreSessionOverlay;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.loottracker.LootReceived;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Hallowed Helper",
	internalName = "hallowed-helper",
	description = "Educational guide, manual tile organizer, active obstacle highlights, retrospective mistake analyzer, performance tracker, loot tracker, and Agility progression assistant for Hallowed Sepulchre.",
	tags = {"hallowed", "sepulchre", "agility", "guide", "tiles", "routes", "stats", "loot", "ironman", "ck8"}
)
public class SepulchreMasterPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private SepulchreMasterConfig config;

	@Inject
	private FloorDetectionService floorDetectionService;

	@Inject
	private FloorGuideRepository floorGuideRepository;

	@Inject
	private ManualTileManager manualTileManager;

	@Inject
	private ManualTileOverlay manualTileOverlay;

	@Inject
	private ManualTileMinimapOverlay manualTileMinimapOverlay;

	@Inject
	private MovingObstacleOverlay movingObstacleOverlay;

	@Inject
	private SepulchreSessionOverlay sessionOverlay;

	@Inject
	private RouteLibraryService routeLibraryService;

	@Inject
	private SessionTrackerService sessionTrackerService;

	@Inject
	private PerformanceAnalysisService analysisService;

	@Inject
	private HeatmapService heatmapService;

	@Inject
	private LootTrackerService lootTrackerService;

	@Inject
	private EquipmentHelperService equipmentHelperService;

	@Inject
	private ProgressionService progressionService;

	@Inject
	private SepulchreStorageService storageService;

	private SepulchreMasterPanel panel;
	private NavigationButton navButton;
	private boolean navButtonAdded = false;

	private int lastAgilityXp = -1;
	private int lastHp = -1;
	private int tickCounter = 0;

	@Provides
	SepulchreMasterConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SepulchreMasterConfig.class);
	}

	@Override
	protected void startUp() throws Exception
	{
		try
		{
			storageService.setStorageDir(getPluginDirectory().joinSegment("profiles"));
		}
		catch (java.io.IOException ex)
		{
			log.error("Failed to initialize Sepulchre Master storage directory", ex);
		}
		storageService.loadProfile("offline_default", "Offline");

		panel = new SepulchreMasterPanel(
			config,
			floorDetectionService,
			floorGuideRepository,
			manualTileManager,
			routeLibraryService,
			sessionTrackerService,
			analysisService,
			heatmapService,
			lootTrackerService,
			equipmentHelperService,
			progressionService,
			storageService
		);

		panel.setCallbacks(
			lang -> configManager.setConfiguration(SepulchreMasterConfig.GROUP, "language", lang),
			compact -> configManager.setConfiguration(SepulchreMasterConfig.GROUP, "compactPanel", compact),
			color -> configManager.setConfiguration(SepulchreMasterConfig.GROUP, "defaultTileColor", color),
			this::handleMarkCurrentTileFromPanel,
			() ->
			{
				sessionTrackerService.resetSession(System.currentTimeMillis());
				refreshPanelSnapshot();
			}
		);

		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/com/ck8/sepulchremaster/panel_icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Hallowed Helper")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();

		syncSidePanelVisibility();
		overlayManager.add(manualTileOverlay);
		overlayManager.add(manualTileMinimapOverlay);
		overlayManager.add(movingObstacleOverlay);
		overlayManager.add(sessionOverlay);

		clientThread.invokeLater(this::syncLoggedInProfile);
	}

	@Override
	protected void shutDown()
	{
		storageService.saveActiveProfile();
		overlayManager.remove(manualTileOverlay);
		overlayManager.remove(manualTileMinimapOverlay);
		overlayManager.remove(movingObstacleOverlay);
		overlayManager.remove(sessionOverlay);
		movingObstacleOverlay.clear();
		if (navButton != null && navButtonAdded)
		{
			clientToolbar.removeNavigation(navButton);
			navButtonAdded = false;
		}
		navButton = null;
		floorDetectionService.reset();
		lastAgilityXp = -1;
		lastHp = -1;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			clientThread.invokeLater(this::syncLoggedInProfile);
		}
		else if (event.getGameState() == GameState.LOADING)
		{
			movingObstacleOverlay.clear();
		}
		else if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			storageService.saveActiveProfile();
			floorDetectionService.reset();
			movingObstacleOverlay.clear();
			lastAgilityXp = -1;
			lastHp = -1;
			if (panel != null)
			{
				panel.updateLiveClientSnapshot("", 52, 123_660, equipmentHelperService.evaluateAgainstIds(java.util.Set.of()));
			}
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!SepulchreMasterConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		if ("hideSidePanel".equals(event.getKey()))
		{
			syncSidePanelVisibility();
		}
		if (panel != null)
		{
			SwingUtilities.invokeLater(panel::refreshAll);
		}
	}

	private void syncSidePanelVisibility()
	{
		if (navButton == null)
		{
			return;
		}
		if (config.hideSidePanel())
		{
			if (navButtonAdded)
			{
				clientToolbar.removeNavigation(navButton);
				navButtonAdded = false;
			}
		}
		else if (!navButtonAdded)
		{
			clientToolbar.addNavigation(navButton);
			navButtonAdded = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		SepulchreFloor previous = floorDetectionService.getCurrentFloor();
		boolean floorChanged = floorDetectionService.updateFromClient(client);
		SepulchreFloor current = floorDetectionService.getCurrentFloor();
		long now = System.currentTimeMillis();

		if (floorChanged)
		{
			sessionTrackerService.onFloorChanged(previous, current, now);
			if (panel != null)
			{
				panel.onActiveFloorChanged(current);
			}
			refreshPanelSnapshot();
		}

		// Observable retrospective HP drop detection inside active course (never predicts traps)
		if (current.isActiveCourse())
		{
			int hp = client.getBoostedSkillLevel(Skill.HITPOINTS);
			if (lastHp > 0 && hp < lastHp)
			{
				WorldPoint wp = floorDetectionService.resolveTemplateWorldPoint(client);
				sessionTrackerService.recordMistake(
					current.getNumber(),
					wp,
					ObstacleType.INDETERMINATE,
					2_400L,
					"Observable HP loss inside Floor " + current.getNumber(),
					now
				);
			}
			lastHp = hp;
		}
		else
		{
			lastHp = client.getBoostedSkillLevel(Skill.HITPOINTS);
		}

		tickCounter++;
		if (tickCounter % 10 == 0 && floorDetectionService.isInSepulchreArea())
		{
			refreshPanelSnapshot();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() != Skill.AGILITY)
		{
			return;
		}
		int xp = event.getXp();
		if (lastAgilityXp >= 0 && xp > lastAgilityXp && floorDetectionService.isInSepulchreArea())
		{
			sessionTrackerService.onAgilityXpGained(xp - lastAgilityXp);
		}
		lastAgilityXp = xp;
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		movingObstacleOverlay.onGameObjectSpawned(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		movingObstacleOverlay.onGameObjectDespawned(event.getGameObject());
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (floorDetectionService.isInSepulchreArea())
		{
			refreshPanelSnapshot();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE && event.getType() != ChatMessageType.SPAM)
		{
			return;
		}
		String msg = event.getMessage();
		if (msg == null || msg.isBlank())
		{
			return;
		}
		String lower = msg.toLowerCase();
		long now = System.currentTimeMillis();
		SepulchreFloor floor = floorDetectionService.getCurrentFloor();

		if (lower.contains("grand hallowed coffin") && (lower.contains("loot") || lower.contains("open")))
		{
			lootTrackerService.recordCoffinOpened(true);
			sessionTrackerService.onCoffinLooted();
			sessionTrackerService.onGrandCoffinCompleted(now);
			if (config.notifyPersonalBest() && sessionTrackerService.getLastPbImprovementMs() > 0L)
			{
				client.addChatMessage(
					ChatMessageType.GAMEMESSAGE,
					"",
					"<col=00b894>[Hallowed Helper]</col> New Personal Best! Improved by "
						+ PerformanceAnalysisService.formatDuration(sessionTrackerService.getLastPbImprovementMs()),
					null
				);
			}
			refreshPanelSnapshot();
			return;
		}

		if (lower.contains("you loot the coffin") || lower.contains("you open the coffin"))
		{
			lootTrackerService.recordCoffinOpened(false);
			sessionTrackerService.onCoffinLooted();
			refreshPanelSnapshot();
			return;
		}

		if (floor.isActiveCourse())
		{
			ObstacleType detected = classifyObservableMistakeMessage(lower);
			if (detected != null)
			{
				WorldPoint wp = floorDetectionService.resolveTemplateWorldPoint(client);
				sessionTrackerService.recordMistake(
					floor.getNumber(),
					wp,
					detected,
					3_600L,
					msg,
					now
				);
			}
		}
	}

	@Subscribe
	public void onLootReceived(LootReceived event)
	{
		if (event == null || event.getName() == null)
		{
			return;
		}
		String nameLower = event.getName().toLowerCase();
		if (!nameLower.contains("coffin") && !nameLower.contains("sepulchre") && !nameLower.contains("hallowed"))
		{
			return;
		}
		event.getItems().forEach(stack ->
		{
			int itemId = stack.getId();
			int qty = stack.getQuantity();
			String itemName = itemManager.getItemComposition(itemId).getName();
			long gePrice = itemManager.getItemPrice(itemId);
			lootTrackerService.recordItemLoot(itemId, itemName, qty, gePrice);
			if (itemId == net.runelite.api.ItemID.HALLOWED_MARK)
			{
				sessionTrackerService.onMarksGained(qty);
			}
		});
		refreshPanelSnapshot();
	}

	public static ObstacleType classifyObservableMistakeMessage(String lowerMessage)
	{
		if (lowerMessage == null)
		{
			return null;
		}
		if (lowerMessage.contains("wizard statue") || lowerMessage.contains("searing flame") || lowerMessage.contains("burn"))
		{
			return ObstacleType.WIZARD_STATUE;
		}
		if (lowerMessage.contains("bolt") || lowerMessage.contains("crossbow") || lowerMessage.contains("arrow"))
		{
			return ObstacleType.CROSSBOW_BOLT;
		}
		if (lowerMessage.contains("sword") || lowerMessage.contains("knight"))
		{
			return ObstacleType.KNIGHT_SWORD;
		}
		if (lowerMessage.contains("teleport"))
		{
			return ObstacleType.TELEPORTER_TILE;
		}
		if (lowerMessage.contains("lightning") || lowerMessage.contains("shocked"))
		{
			return ObstacleType.LIGHTNING_BOLT;
		}
		if (lowerMessage.contains("fail") && (lowerMessage.contains("grapple") || lowerMessage.contains("bridge") || lowerMessage.contains("portal") || lowerMessage.contains("coffin")))
		{
			return ObstacleType.COFFIN_SKILL_CHECK;
		}
		return null;
	}

	private void handleMarkCurrentTileFromPanel()
	{
		clientThread.invokeLater(() ->
		{
			WorldPoint templatePoint = floorDetectionService.resolveTemplateWorldPoint(client);
			if (templatePoint == null)
			{
				return;
			}
			SepulchreFloor floor = floorDetectionService.getCurrentFloor();
			int floorNum = floor.isActiveCourse() ? floor.getNumber() : 1;
			SwingUtilities.invokeLater(() ->
			{
				SepulchreMasterPanel.ManualTilePromptResult res = panel.promptNewManualTile(floorNum);
				if (res != null)
				{
					manualTileManager.addMarker(
						floorNum,
						templatePoint,
						res.label,
						res.note,
						res.category,
						config.defaultTileColor()
					);
					panel.refreshAll();
				}
			});
		});
	}

	private void syncLoggedInProfile()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		Player player = client.getLocalPlayer();
		String name = player != null && player.getName() != null ? player.getName() : "Player";
		long hash = client.getAccountHash();
		String key = hash != -1L ? ("acc_" + Long.toHexString(hash)) : name;
		storageService.loadProfile(key, name);
		lastAgilityXp = client.getSkillExperience(Skill.AGILITY);
		lastHp = client.getBoostedSkillLevel(Skill.HITPOINTS);
		floorDetectionService.updateFromClient(client);
		refreshPanelSnapshot();
	}

	private void refreshPanelSnapshot()
	{
		if (panel == null)
		{
			return;
		}
		clientThread.invokeLater(() ->
		{
			Player player = client.getLocalPlayer();
			String name = player != null && player.getName() != null ? player.getName() : "";
			int level = client.getRealSkillLevel(Skill.AGILITY);
			int xp = client.getSkillExperience(Skill.AGILITY);
			List<GearCheckItem> gear = equipmentHelperService.evaluate(client);
			panel.updateLiveClientSnapshot(name, level > 0 ? level : 52, xp, gear);
		});
	}
}
