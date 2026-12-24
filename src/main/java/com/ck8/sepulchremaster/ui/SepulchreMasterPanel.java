package com.ck8.sepulchremaster.ui;

import com.ck8.sepulchremaster.SepulchreMasterConfig;
import com.ck8.sepulchremaster.analysis.PerformanceAnalysisService;
import com.ck8.sepulchremaster.compliance.ComplianceAuditEntry;
import com.ck8.sepulchremaster.compliance.ComplianceRegistry;
import com.ck8.sepulchremaster.equipment.EquipmentHelperService;
import com.ck8.sepulchremaster.equipment.GearCheckItem;
import com.ck8.sepulchremaster.floor.FloorDetectionService;
import com.ck8.sepulchremaster.floor.SepulchreFloor;
import com.ck8.sepulchremaster.guide.FloorGuideData;
import com.ck8.sepulchremaster.guide.FloorGuideRepository;
import com.ck8.sepulchremaster.heatmap.HeatmapService;
import com.ck8.sepulchremaster.i18n.LocalizationService;
import com.ck8.sepulchremaster.i18n.PluginLanguage;
import com.ck8.sepulchremaster.loot.LootTrackerService;
import com.ck8.sepulchremaster.model.LootRecord;
import com.ck8.sepulchremaster.model.ManualTileMarker;
import com.ck8.sepulchremaster.model.ObstacleType;
import com.ck8.sepulchremaster.model.RunRecord;
import com.ck8.sepulchremaster.model.SepulchreProfileData;
import com.ck8.sepulchremaster.model.TileCategory;
import com.ck8.sepulchremaster.persistence.SepulchreStorageService;
import com.ck8.sepulchremaster.progression.ProgressionService;
import com.ck8.sepulchremaster.progression.ProgressionSnapshot;
import com.ck8.sepulchremaster.routes.RouteFocus;
import com.ck8.sepulchremaster.routes.RouteLibraryService;
import com.ck8.sepulchremaster.routes.StaticRouteEntry;
import com.ck8.sepulchremaster.session.SessionTrackerService;
import com.ck8.sepulchremaster.tiles.ManualTileManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultCaret;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.DynamicGridLayout;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.Filepath;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.LinkBrowser;

/**
 * Clean 5-tab RuneLite sidebar panel for Sepulchre Master (100% offline):
 * Guide (Guides + Static Maps + Routes), Tiles, Stats (Stats + Mistake Analysis + Heatmap),
 * Loot (Loot + Ironman + Gear Helper), Progress (52-99 Agility + About/Compliance).
 */
public class SepulchreMasterPanel extends PluginPanel
{
	private static final String PLUGIN_VERSION = "1.0.1";
	private static final String OSRS_WIKI_URL = "https://oldschool.runescape.wiki/w/Hallowed_Sepulchre";
	private static final String DISCORD_SUPPORT_URL = "https://discord.gg/pm6MeJT55w";

	private static final Color COLOR_BG = ColorScheme.DARK_GRAY_COLOR;
	private static final Color COLOR_CARD = new Color(36, 36, 42);
	private static final Color COLOR_CARD_BORDER = new Color(62, 62, 74);
	private static final Color COLOR_ACCENT = new Color(226, 186, 86);
	private static final Color COLOR_CYAN = new Color(95, 205, 245);
	private static final Color COLOR_GREEN = new Color(85, 205, 115);
	private static final Color COLOR_TAB_ACTIVE = new Color(62, 54, 82);
	private static final Color COLOR_TAB_IDLE = new Color(38, 38, 44);

	public static final String TAB_GUIDE = "GUIDE";
	public static final String TAB_TILES = "TILES";
	public static final String TAB_STATS = "STATS";
	public static final String TAB_LOOT = "LOOT";
	public static final String TAB_PROGRESS = "PROGRESS";

	private final SepulchreMasterConfig config;
	private final FloorDetectionService floorDetectionService;
	private final FloorGuideRepository floorGuideRepository;
	private final ManualTileManager tileManager;
	private final RouteLibraryService routeLibraryService;
	private final SessionTrackerService sessionTrackerService;
	private final PerformanceAnalysisService analysisService;
	private final HeatmapService heatmapService;
	private final LootTrackerService lootTrackerService;
	private final EquipmentHelperService equipmentHelperService;
	private final ProgressionService progressionService;
	private final SepulchreStorageService storageService;

	private Consumer<PluginLanguage> onLanguageChanged;
	private Consumer<Boolean> onCompactToggled;
	private Consumer<Color> onTileColorSelected;
	private Runnable onMarkCurrentTile;
	private Runnable onResetSession;

	private volatile String activeCharacterName = "";
	private volatile int currentAgilityLevel = 52;
	private volatile int currentAgilityXp = 123_660;
	private volatile List<GearCheckItem> latestGearItems = List.of();

	private final JLabel titleLabel = new JLabel("Hallowed Helper");
	private final JLabel statusLabel = new JLabel();
	private final JCheckBox compactCheck = new JCheckBox();
	private final Map<PluginLanguage, JButton> flagButtons = new EnumMap<>(PluginLanguage.class);
	private final Map<String, JButton> tabButtons = new LinkedHashMap<>();

	private final CardLayout viewCards = new CardLayout();
	private final JPanel viewContainer = new JPanel(viewCards)
	{
		@Override
		public Dimension getPreferredSize()
		{
			for (Component c : getComponents())
			{
				if (c.isVisible())
				{
					return c.getPreferredSize();
				}
			}
			return super.getPreferredSize();
		}
	};
	private String activeTab = TAB_GUIDE;

	private final JPanel guideContent = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
	private final JPanel tilesContent = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
	private final JPanel statsContent = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
	private final JPanel lootContent = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
	private final JPanel progressContent = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
	private final JScrollPane mainScrollPane;

	private SepulchreFloor selectedGuideFloor = SepulchreFloor.FLOOR_1;
	private int selectedTileFloor = 1;
	private int selectedHeatmapFloor = 1;
	private final HeatmapCanvas heatmapCanvas = new HeatmapCanvas();
	private final PerformanceChartCanvas chartCanvas = new PerformanceChartCanvas();

	public SepulchreMasterPanel(
		SepulchreMasterConfig config,
		FloorDetectionService floorDetectionService,
		FloorGuideRepository floorGuideRepository,
		ManualTileManager tileManager,
		RouteLibraryService routeLibraryService,
		SessionTrackerService sessionTrackerService,
		PerformanceAnalysisService analysisService,
		HeatmapService heatmapService,
		LootTrackerService lootTrackerService,
		EquipmentHelperService equipmentHelperService,
		ProgressionService progressionService,
		SepulchreStorageService storageService)
	{
		super(false);
		this.config = config;
		this.floorDetectionService = floorDetectionService;
		this.floorGuideRepository = floorGuideRepository;
		this.tileManager = tileManager;
		this.routeLibraryService = routeLibraryService;
		this.sessionTrackerService = sessionTrackerService;
		this.analysisService = analysisService;
		this.heatmapService = heatmapService;
		this.lootTrackerService = lootTrackerService;
		this.equipmentHelperService = equipmentHelperService;
		this.progressionService = progressionService;
		this.storageService = storageService;

		setLayout(new BorderLayout());
		setBackground(COLOR_BG);

		add(buildHeader(), BorderLayout.NORTH);

		viewContainer.setBackground(COLOR_BG);
		viewContainer.add(wrapTab(guideContent), TAB_GUIDE);
		viewContainer.add(wrapTab(tilesContent), TAB_TILES);
		viewContainer.add(wrapTab(statsContent), TAB_STATS);
		viewContainer.add(wrapTab(lootContent), TAB_LOOT);
		viewContainer.add(wrapTab(progressContent), TAB_PROGRESS);

		ScrollableSidebarPanel scrollHost = new ScrollableSidebarPanel(new BorderLayout());
		scrollHost.setBackground(COLOR_BG);
		scrollHost.add(viewContainer, BorderLayout.NORTH);

		this.mainScrollPane = new JScrollPane(scrollHost);
		mainScrollPane.setBorder(null);
		mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
		mainScrollPane.getViewport().setBackground(COLOR_BG);
		add(mainScrollPane, BorderLayout.CENTER);

		latestGearItems = equipmentHelperService.evaluateAgainstIds(java.util.Set.of());
		refreshAll();
	}

	public void setCallbacks(
		Consumer<PluginLanguage> onLanguageChanged,
		Consumer<Boolean> onCompactToggled,
		Consumer<Color> onTileColorSelected,
		Runnable onMarkCurrentTile,
		Runnable onResetSession)
	{
		this.onLanguageChanged = onLanguageChanged;
		this.onCompactToggled = onCompactToggled;
		this.onTileColorSelected = onTileColorSelected;
		this.onMarkCurrentTile = onMarkCurrentTile;
		this.onResetSession = onResetSession;
	}

	public void updateLiveClientSnapshot(
		String characterName,
		int agilityLevel,
		int agilityXp,
		List<GearCheckItem> gearItems)
	{
		this.activeCharacterName = characterName != null ? characterName : "";
		this.currentAgilityLevel = agilityLevel;
		this.currentAgilityXp = agilityXp;
		this.latestGearItems = gearItems != null ? gearItems : List.of();
		SwingUtilities.invokeLater(this::refreshDynamicOnly);
	}

	/**
	 * Auto-Follow Floor: when player moves to a new Sepulchre floor (F1-F5),
	 * automatically selects that floor in Guide, Tiles, and Heatmap.
	 */
	public void onActiveFloorChanged(SepulchreFloor newFloor)
	{
		if (!config.autoFollowFloor() || newFloor == null || !newFloor.isActiveCourse())
		{
			return;
		}
		SwingUtilities.invokeLater(() ->
		{
			boolean changed = selectedGuideFloor != newFloor || selectedTileFloor != newFloor.getNumber();
			if (!changed)
			{
				return;
			}
			selectedGuideFloor = newFloor;
			selectedTileFloor = newFloor.getNumber();
			selectedHeatmapFloor = newFloor.getNumber();
			PluginLanguage lang = config.language();
			updateHeaderState(lang);
			rebuildGuideTab(lang);
			rebuildTilesTab(lang);
			if (TAB_STATS.equals(activeTab))
			{
				rebuildStatsTab(lang);
			}
			revalidate();
			repaint();
			if (TAB_GUIDE.equals(activeTab) || TAB_TILES.equals(activeTab))
			{
				restoreScrollPosition(0);
			}
		});
	}

	/**
	 * Lightweight live update called on periodic ticks / inventory changes.
	 * Never rebuilds static Guide or Tiles tabs and always preserves scroll position.
	 */
	public void refreshDynamicOnly()
	{
		PluginLanguage lang = config.language();
		updateHeaderState(lang);

		// Only rebuild the currently visible tab if it displays live dynamic stats/loot/progress
		if (TAB_GUIDE.equals(activeTab) || TAB_TILES.equals(activeTab))
		{
			return;
		}

		int savedScroll = mainScrollPane != null ? mainScrollPane.getVerticalScrollBar().getValue() : 0;
		if (TAB_STATS.equals(activeTab))
		{
			rebuildStatsTab(lang);
		}
		else if (TAB_LOOT.equals(activeTab))
		{
			rebuildLootTab(lang);
		}
		else if (TAB_PROGRESS.equals(activeTab))
		{
			rebuildProgressTab(lang);
		}
		revalidate();
		repaint();
		restoreScrollPosition(savedScroll);
	}

	public void refreshAll()
	{
		int savedScroll = mainScrollPane != null ? mainScrollPane.getVerticalScrollBar().getValue() : 0;
		PluginLanguage lang = config.language();
		updateHeaderState(lang);
		rebuildGuideTab(lang);
		rebuildTilesTab(lang);
		rebuildStatsTab(lang);
		rebuildLootTab(lang);
		rebuildProgressTab(lang);
		revalidate();
		repaint();
		restoreScrollPosition(savedScroll);
	}

	private void runPreservingScroll(Runnable action)
	{
		int savedScroll = mainScrollPane != null ? mainScrollPane.getVerticalScrollBar().getValue() : 0;
		action.run();
		revalidate();
		repaint();
		restoreScrollPosition(savedScroll);
	}

	private void restoreScrollPosition(int targetValue)
	{
		if (mainScrollPane == null)
		{
			return;
		}
		SwingUtilities.invokeLater(() ->
		{
			javax.swing.JScrollBar bar = mainScrollPane.getVerticalScrollBar();
			int clamped = Math.max(bar.getMinimum(), Math.min(targetValue, Math.max(0, bar.getMaximum() - bar.getVisibleAmount())));
			bar.setValue(clamped);
		});
	}

	private JPanel buildHeader()
	{
		JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setBackground(new Color(28, 26, 36));
		header.setBorder(new CompoundBorder(
			BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_CARD_BORDER),
			new EmptyBorder(6, 6, 6, 6)
		));

		titleLabel.setFont(FontManager.getRunescapeBoldFont());
		titleLabel.setForeground(COLOR_ACCENT);
		titleLabel.setAlignmentX(LEFT_ALIGNMENT);
		header.add(titleLabel);

		statusLabel.setFont(FontManager.getRunescapeSmallFont());
		statusLabel.setForeground(COLOR_CYAN);
		statusLabel.setAlignmentX(LEFT_ALIGNMENT);
		header.add(statusLabel);

		JPanel toggles = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
		toggles.setOpaque(false);
		toggles.setAlignmentX(LEFT_ALIGNMENT);
		compactCheck.setOpaque(false);
		compactCheck.setForeground(Color.LIGHT_GRAY);
		compactCheck.setFont(FontManager.getRunescapeSmallFont());
		compactCheck.setSelected(config.compactPanel());
		compactCheck.addActionListener(e ->
		{
			if (onCompactToggled != null)
			{
				onCompactToggled.accept(compactCheck.isSelected());
			}
		});

		toggles.add(compactCheck);
		header.add(toggles);

		// 7-Language Flag Selector Row
		JPanel flagsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 2));
		flagsRow.setOpaque(false);
		flagsRow.setAlignmentX(LEFT_ALIGNMENT);
		for (PluginLanguage lang : PluginLanguage.values())
		{
			JButton flagBtn = new JButton();
			flagBtn.setToolTipText(lang.getDisplayName());
			flagBtn.setFocusPainted(false);
			flagBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			flagBtn.setMargin(new Insets(1, 2, 1, 2));
			flagBtn.setPreferredSize(new Dimension(26, 18));
			BufferedImage flagImg = ImageUtil.loadImageResource(SepulchreMasterPanel.class, lang.getFlagResourcePath());
			if (flagImg != null)
			{
				flagBtn.setIcon(new ImageIcon(flagImg));
			}
			else
			{
				flagBtn.setText(lang.name());
			}
			flagBtn.addActionListener(e ->
			{
				if (onLanguageChanged != null)
				{
					onLanguageChanged.accept(lang);
				}
			});
			flagButtons.put(lang, flagBtn);
			flagsRow.add(flagBtn);
		}
		header.add(flagsRow);
		header.add(Box.createVerticalStrut(4));

		// Clean 5-tab bar (1 row)
		JPanel tabBar = new JPanel(new GridLayout(1, 5, 2, 2));
		tabBar.setOpaque(false);
		tabBar.setAlignmentX(LEFT_ALIGNMENT);
		for (String tabId : new String[]{TAB_GUIDE, TAB_TILES, TAB_STATS, TAB_LOOT, TAB_PROGRESS})
		{
			JButton btn = new JButton(tabId);
			btn.setFocusPainted(false);
			btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			btn.addActionListener(e -> switchTab(tabId));
			tabButtons.put(tabId, btn);
			tabBar.add(btn);
		}
		header.add(tabBar);
		return header;
	}

	private void switchTab(String tabId)
	{
		this.activeTab = tabId;
		PluginLanguage lang = config.language();
		if (TAB_STATS.equals(tabId))
		{
			rebuildStatsTab(lang);
		}
		else if (TAB_LOOT.equals(tabId))
		{
			rebuildLootTab(lang);
		}
		else if (TAB_PROGRESS.equals(tabId))
		{
			rebuildProgressTab(lang);
		}
		viewCards.show(viewContainer, tabId);
		updateTabStyles();
		revalidate();
		repaint();
		restoreScrollPosition(0);
	}

	private void updateHeaderState(PluginLanguage lang)
	{
		titleLabel.setText(LocalizationService.t(lang, "app.title"));
		SepulchreFloor floor = floorDetectionService.getCurrentFloor();
		String charDisplay = (activeCharacterName == null || activeCharacterName.isBlank())
			? LocalizationService.t(lang, "header.offline")
			: activeCharacterName;
		String floorText = floor.isActiveCourse()
			? LocalizationService.tf(lang, "header.floor.active", floor.getNumber())
			: LocalizationService.t(lang, "header.floor.lobby");
		statusLabel.setText(charDisplay + " • " + floorText);

		compactCheck.setText(LocalizationService.t(lang, "header.compact"));
		compactCheck.setSelected(config.compactPanel());

		for (Map.Entry<PluginLanguage, JButton> entry : flagButtons.entrySet())
		{
			boolean selected = entry.getKey() == lang;
			entry.getValue().setBackground(selected ? COLOR_TAB_ACTIVE : COLOR_TAB_IDLE);
			entry.getValue().setBorder(BorderFactory.createLineBorder(selected ? COLOR_ACCENT : COLOR_CARD_BORDER, selected ? 2 : 1));
		}

		tabButtons.get(TAB_GUIDE).setText(LocalizationService.t(lang, "tab.guide"));
		tabButtons.get(TAB_TILES).setText(LocalizationService.t(lang, "tab.tiles"));
		tabButtons.get(TAB_STATS).setText(LocalizationService.t(lang, "tab.stats"));
		tabButtons.get(TAB_LOOT).setText(LocalizationService.t(lang, "tab.loot"));
		tabButtons.get(TAB_PROGRESS).setText(LocalizationService.t(lang, "tab.progress"));
		updateTabStyles();
	}

	private void updateTabStyles()
	{
		Font tabFont = uiSmallFont();
		for (Map.Entry<String, JButton> e : tabButtons.entrySet())
		{
			boolean active = e.getKey().equals(activeTab);
			JButton btn = e.getValue();
			btn.setFont(tabFont);
			btn.setBackground(active ? COLOR_TAB_ACTIVE : COLOR_TAB_IDLE);
			btn.setForeground(active ? Color.WHITE : Color.LIGHT_GRAY);
			btn.setMargin(new Insets(3, 1, 3, 1));
			btn.setBorder(new CompoundBorder(
				BorderFactory.createLineBorder(active ? COLOR_ACCENT : COLOR_CARD_BORDER, 1),
				new EmptyBorder(2, 1, 2, 1)
			));
		}
	}

	private void rebuildGuideTab(PluginLanguage lang)
	{
		guideContent.removeAll();
		FloorGuideData data = floorGuideRepository.getGuide(selectedGuideFloor, lang);

		JPanel floorBar = new JPanel(new GridLayout(1, 5, 2, 2));
		floorBar.setOpaque(false);
		for (int f = 1; f <= 5; f++)
		{
			SepulchreFloor fl = SepulchreFloor.fromNumber(f);
			JButton b = createSmallButton("F" + f, fl == selectedGuideFloor ? COLOR_TAB_ACTIVE : COLOR_TAB_IDLE);
			b.addActionListener(e ->
			{
				selectedGuideFloor = fl;
				rebuildGuideTab(config.language());
				revalidate();
				repaint();
			});
			floorBar.add(b);
		}
		guideContent.add(floorBar);

		JPanel mapCard = createCard();
		mapCard.add(createSectionTitle(data.getFloor().getDisplayName() + " (Lv " + data.getLevelRequirement() + ")", COLOR_ACCENT));
		BufferedImage mapImg = ImageUtil.loadImageResource(SepulchreMasterPanel.class, data.getFloor().getStaticMapResource());
		if (mapImg != null)
		{
			Image scaled = mapImg.getScaledInstance(198, 129, Image.SCALE_SMOOTH);
			JLabel imgLabel = new JLabel(new ImageIcon(scaled));
			imgLabel.setAlignmentX(LEFT_ALIGNMENT);
			imgLabel.setBorder(BorderFactory.createLineBorder(COLOR_CARD_BORDER));
			imgLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			imgLabel.setToolTipText(lang == PluginLanguage.PT_BR ? "Clique para ampliar o mapa" : "Click to zoom map");
			imgLabel.addMouseListener(new java.awt.event.MouseAdapter()
			{
				@Override
				public void mouseClicked(java.awt.event.MouseEvent e)
				{
					JOptionPane.showMessageDialog(
						SepulchreMasterPanel.this,
						new JLabel(new ImageIcon(mapImg)),
						data.getFloor().getDisplayName(),
						JOptionPane.PLAIN_MESSAGE
					);
				}
			});
			mapCard.add(imgLabel);
		}
		mapCard.add(createWrapText(LocalizationService.t(lang, "guide.static_notice"), Color.GRAY));
		mapCard.add(createWrapText(data.getSummary(), Color.WHITE));
		JButton openWikiBtn = createSmallButton(LocalizationService.t(lang, "guide.wiki_btn"), new Color(45, 95, 130));
		openWikiBtn.setAlignmentX(LEFT_ALIGNMENT);
		openWikiBtn.addActionListener(e -> LinkBrowser.browse(OSRS_WIKI_URL));
		mapCard.add(Box.createVerticalStrut(4));
		mapCard.add(openWikiBtn);
		guideContent.add(mapCard);
		guideContent.add(buildVisualTimingGuideCard(lang));

		if (data.getPhaseWalkthrough() != null && !data.getPhaseWalkthrough().isEmpty())
		{
			guideContent.add(createBulletCard(LocalizationService.t(lang, "guide.phases"), data.getPhaseWalkthrough(), COLOR_GREEN));
		}
		guideContent.add(createBulletCard(LocalizationService.t(lang, "guide.variants"), data.getLayoutVariants(), COLOR_CYAN));
		guideContent.add(createBulletCard(LocalizationService.t(lang, "guide.obstacles"), data.getObstacles(), COLOR_ACCENT));
		guideContent.add(createBulletCard(LocalizationService.t(lang, "guide.coffins"), data.getCoffinLocations(), COLOR_ACCENT));
		guideContent.add(createBulletCard(LocalizationService.t(lang, "guide.strategy"), data.getEducationalStrategies(), COLOR_GREEN));
		guideContent.add(createBulletCard(LocalizationService.t(lang, "guide.mistakes"), data.getCommonMistakes(), new Color(240, 125, 110)));

		// Active route card matching the user's exact F1-F5 tile pack (no extra filter clutter)
		for (StaticRouteEntry route : routeLibraryService.filterRoutes(selectedGuideFloor.getNumber(), null, lang))
		{
			JPanel card = createCard();
			card.add(createSectionTitle(route.getVariantName(), COLOR_CYAN));
			card.add(createWrapText(route.getRequirements(), COLOR_ACCENT));
			for (String wp : route.getNumberedWaypoints())
			{
				card.add(createWrapText("  " + wp, Color.WHITE));
			}
			card.add(createWrapText(route.getObstacleExplanation(), Color.LIGHT_GRAY));
			card.add(createWrapText(route.getBeginnerTip(), COLOR_GREEN));
			guideContent.add(card);
		}
	}

	private void rebuildTilesTab(PluginLanguage lang)
	{
		tilesContent.removeAll();
		boolean pt = lang == PluginLanguage.PT_BR;
		JPanel topCard = createCard();
		topCard.add(createSectionTitle(LocalizationService.t(lang, "tiles.title"), COLOR_ACCENT));
		topCard.add(createWrapText(
			pt ? "Tiles protegidos (somente leitura — não podem ser editados ou apagados)."
				: "Tiles are locked (read-only — cannot be edited or removed).",
			COLOR_CYAN
		));

		JPanel floorBar = new JPanel(new GridLayout(1, 5, 2, 2));
		floorBar.setOpaque(false);
		floorBar.setAlignmentX(LEFT_ALIGNMENT);
		for (int f = 1; f <= 5; f++)
		{
			int floorNum = f;
			JButton b = createSmallButton("F" + f, floorNum == selectedTileFloor ? COLOR_TAB_ACTIVE : COLOR_TAB_IDLE);
			b.addActionListener(e -> runPreservingScroll(() ->
			{
				selectedTileFloor = floorNum;
				rebuildTilesTab(config.language());
			}));
			floorBar.add(b);
		}
		topCard.add(Box.createVerticalStrut(4));
		topCard.add(floorBar);
		topCard.add(Box.createVerticalStrut(4));

		JPanel ioRow = new JPanel(new GridLayout(1, 3, 3, 3));
		ioRow.setOpaque(false);
		ioRow.setAlignmentX(LEFT_ALIGNMENT);
		JButton importBtn = createSmallButton(LocalizationService.t(lang, "tiles.import"), COLOR_TAB_IDLE);
		importBtn.addActionListener(e -> handleImportTiles());
		JButton pasteBtn = createSmallButton(LocalizationService.t(lang, "tiles.paste"), new Color(45, 95, 130));
		pasteBtn.addActionListener(e -> handlePasteTilesJson());
		JButton exportBtn = createSmallButton(LocalizationService.t(lang, "tiles.export"), COLOR_TAB_IDLE);
		exportBtn.addActionListener(e -> handleExportTiles());
		ioRow.add(importBtn);
		ioRow.add(pasteBtn);
		ioRow.add(exportBtn);
		topCard.add(ioRow);
		tilesContent.add(topCard);

		List<ManualTileMarker> markers = tileManager.getMarkersForFloor(selectedTileFloor);
		if (markers.isEmpty())
		{
			JPanel emptyCard = createCard();
			emptyCard.add(createWrapText(LocalizationService.t(lang, "tiles.empty"), Color.LIGHT_GRAY));
			tilesContent.add(emptyCard);
		}
		else
		{
			JPanel countCard = createCard();
			countCard.add(createKeyValue("Floor " + selectedTileFloor + " Markers", String.valueOf(markers.size()), COLOR_ACCENT));
			tilesContent.add(countCard);

			for (ManualTileMarker marker : markers)
			{
				JPanel card = createCard();
				String titleText = (marker.getLabel() != null && !marker.getLabel().isBlank())
					? marker.getLabel()
					: ("Tile (" + marker.getRegionX() + "," + marker.getRegionY() + ",z" + marker.getPlane() + ")");
				card.add(createSectionTitle(titleText, marker.resolveColor(COLOR_CYAN)));
				card.add(createWrapText(
					"R" + marker.getRegionId() + " (" + marker.getRegionX() + "," + marker.getRegionY() + ",z" + marker.getPlane() + ")",
					Color.GRAY
				));
				tilesContent.add(card);
			}
		}
	}

	private void rebuildStatsTab(PluginLanguage lang)
	{
		statsContent.removeAll();
		long now = System.currentTimeMillis();
		SepulchreProfileData profile = storageService.getActiveProfile();
		PerformanceAnalysisService.AnalysisSummary summary = analysisService.analyze(profile.getRunHistory());

		JPanel kpiCard = createCard();
		kpiCard.add(createSectionTitle(LocalizationService.t(lang, "stats.title"), COLOR_ACCENT));
		kpiCard.add(createKeyValue(LocalizationService.t(lang, "stats.xp_hr"), String.format("%,.0f", sessionTrackerService.getSessionXpPerHour(now)), COLOR_GREEN));
		kpiCard.add(createKeyValue(LocalizationService.t(lang, "stats.total_xp"), String.format("%,d", sessionTrackerService.getSessionXpGained()), Color.WHITE));
		kpiCard.add(createKeyValue(LocalizationService.t(lang, "stats.session_time"), PerformanceAnalysisService.formatDuration(sessionTrackerService.getSessionElapsedMs(now)), Color.WHITE));
		kpiCard.add(createKeyValue(LocalizationService.t(lang, "stats.runs"), summary.getCompletedRuns() + " / " + summary.getTotalRuns(), COLOR_CYAN));
		kpiCard.add(createKeyValue(LocalizationService.t(lang, "stats.completion_rate"), String.format("%.1f%%", summary.getCompletionRatePercent()), COLOR_CYAN));
		kpiCard.add(createKeyValue(LocalizationService.t(lang, "stats.avg_run"), PerformanceAnalysisService.formatDuration(summary.getAverageCompletedDurationMs()), Color.WHITE));
		kpiCard.add(createKeyValue(LocalizationService.t(lang, "stats.best_run"), PerformanceAnalysisService.formatDuration(profile.getFullRunPersonalBestMs()), COLOR_ACCENT));

		JButton resetSessionBtn = createSmallButton(LocalizationService.t(lang, "stats.reset_session"), new Color(115, 55, 55));
		resetSessionBtn.setAlignmentX(LEFT_ALIGNMENT);
		resetSessionBtn.addActionListener(e ->
		{
			if (onResetSession != null)
			{
				onResetSession.run();
			}
		});
		kpiCard.add(Box.createVerticalStrut(4));
		kpiCard.add(resetSessionBtn);
		statsContent.add(kpiCard);

		// Floor PBs
		JPanel pbCard = createCard();
		pbCard.add(createSectionTitle(LocalizationService.t(lang, "stats.floor_pbs"), COLOR_ACCENT));
		for (int f = 1; f <= 5; f++)
		{
			long pb = profile.getFloorPersonalBestsMs().getOrDefault(f, 0L);
			pbCard.add(createKeyValue("Floor " + f, PerformanceAnalysisService.formatDuration(pb), Color.WHITE));
		}
		statsContent.add(pbCard);

		// Chart + Rolling Averages
		JPanel chartCard = createCard();
		chartCard.add(createSectionTitle(LocalizationService.t(lang, "stats.recent_trend"), COLOR_CYAN));
		chartCanvas.setRuns(profile.getRunHistory());
		chartCanvas.setAlignmentX(LEFT_ALIGNMENT);
		chartCard.add(chartCanvas);
		chartCard.add(createWrapText(
			"10: " + PerformanceAnalysisService.formatDuration(summary.getAvgLast10Ms())
				+ " | 25: " + PerformanceAnalysisService.formatDuration(summary.getAvgLast25Ms())
				+ " | 50: " + PerformanceAnalysisService.formatDuration(summary.getAvgLast50Ms())
				+ " | 100: " + PerformanceAnalysisService.formatDuration(summary.getAvgLast100Ms()),
			Color.LIGHT_GRAY
		));
		statsContent.add(chartCard);

		// Post-run Smart Feedback + Retrospective Heatmap + Mistake Breakdown
		JPanel feedbackCard = createCard();
		feedbackCard.add(createSectionTitle(LocalizationService.t(lang, "analysis.smart_feedback"), COLOR_ACCENT));
		for (String tip : analysisService.generateSmartFeedback(lang, summary, sessionTrackerService.getLastPbImprovementMs()))
		{
			feedbackCard.add(createWrapText("• " + tip, COLOR_GREEN));
		}
		statsContent.add(feedbackCard);

		JPanel heatCard = createCard();
		heatCard.add(createSectionTitle(LocalizationService.t(lang, "analysis.heatmap"), COLOR_CYAN));
		JPanel floorBar = new JPanel(new GridLayout(1, 5, 2, 2));
		floorBar.setOpaque(false);
		floorBar.setAlignmentX(LEFT_ALIGNMENT);
		for (int f = 1; f <= 5; f++)
		{
			int floorNum = f;
			JButton b = createSmallButton("F" + f, selectedHeatmapFloor == f ? COLOR_TAB_ACTIVE : COLOR_TAB_IDLE);
			b.addActionListener(e -> runPreservingScroll(() ->
			{
				selectedHeatmapFloor = floorNum;
				rebuildStatsTab(config.language());
			}));
			floorBar.add(b);
		}
		heatCard.add(floorBar);
		heatCard.add(Box.createVerticalStrut(4));
		heatmapCanvas.setData(selectedHeatmapFloor, heatmapService.buildFloorHeatmap(profile.getRunHistory(), selectedHeatmapFloor, 50));
		heatmapCanvas.setAlignmentX(LEFT_ALIGNMENT);
		heatCard.add(heatmapCanvas);
		heatCard.add(createKeyValue(LocalizationService.t(lang, "analysis.time_lost"), PerformanceAnalysisService.formatDuration(summary.getTotalEstimatedTimeLostMs()), new Color(240, 130, 115)));
		for (Map.Entry<ObstacleType, Integer> e : summary.getMistakesByObstacle().entrySet())
		{
			heatCard.add(createKeyValue(e.getKey().getDisplayName(), String.valueOf(e.getValue()), Color.WHITE));
		}
		statsContent.add(heatCard);

		// Recent Run History
		JPanel histCard = createCard();
		histCard.add(createSectionTitle(LocalizationService.t(lang, "stats.history"), COLOR_CYAN));
		List<RunRecord> runs = profile.getRunHistory();
		if (runs.isEmpty())
		{
			histCard.add(createWrapText(LocalizationService.t(lang, "analysis.no_data"), Color.GRAY));
		}
		else
		{
			int limit = Math.min(8, runs.size());
			for (int i = 0; i < limit; i++)
			{
				RunRecord r = runs.get(i);
				String status = r.isCompleted() ? "OK" : "ABANDONED";
				histCard.add(createWrapText(
					"#" + (i + 1) + " [" + status + "] F" + r.getHighestFloorReached()
						+ " • " + PerformanceAnalysisService.formatDuration(r.getTotalDurationMs())
						+ " • " + r.getMistakes().size() + " err",
					r.isCompleted() ? COLOR_GREEN : new Color(235, 130, 115)
				));
			}
		}
		statsContent.add(histCard);
	}

	private void rebuildLootTab(PluginLanguage lang)
	{
		lootContent.removeAll();
		SepulchreProfileData profile = storageService.getActiveProfile();
		boolean ironman = config.ironmanMode();

		JPanel summaryCard = createCard();
		summaryCard.add(createSectionTitle(LocalizationService.t(lang, "loot.title"), COLOR_ACCENT));
		if (ironman)
		{
			summaryCard.add(createWrapText(LocalizationService.t(lang, "loot.ironman_note"), COLOR_CYAN));
		}
		summaryCard.add(createKeyValue(LocalizationService.t(lang, "loot.marks"), String.valueOf(profile.getTotalMarks()), COLOR_ACCENT));
		summaryCard.add(createKeyValue(LocalizationService.t(lang, "loot.tokens"), String.valueOf(profile.getTotalTokens()), Color.WHITE));
		summaryCard.add(createKeyValue(LocalizationService.t(lang, "loot.coffins"), String.valueOf(profile.getTotalCoffins()), Color.WHITE));
		summaryCard.add(createKeyValue(LocalizationService.t(lang, "loot.grand_coffins"), String.valueOf(profile.getTotalGrandCoffins()), COLOR_GREEN));
		if (!ironman)
		{
			long estVal = lootTrackerService.getTotalEstimatedGeValue();
			double gpHr = lootTrackerService.getEstimatedGpPerHour(sessionTrackerService.getSessionElapsedMs(System.currentTimeMillis()));
			summaryCard.add(createKeyValue(LocalizationService.t(lang, "loot.est_value"), String.format("~%,d gp", estVal), COLOR_ACCENT));
			summaryCard.add(createKeyValue(LocalizationService.t(lang, "loot.gp_hr"), String.format("~%,.0f gp/hr", gpHr), Color.LIGHT_GRAY));
		}
		lootContent.add(summaryCard);

		JPanel uniquesCard = createCard();
		uniquesCard.add(createSectionTitle(LocalizationService.t(lang, "loot.uniques"), COLOR_CYAN));
		uniquesCard.add(createKeyValue(LootTrackerService.UNIQUE_RING_OF_ENDURANCE, String.valueOf(profile.getUniqueCounts().getOrDefault(LootTrackerService.UNIQUE_RING_OF_ENDURANCE, 0)), COLOR_ACCENT));
		uniquesCard.add(createKeyValue(LootTrackerService.UNIQUE_STRANGE_OLD_LOCKPICK, String.valueOf(profile.getUniqueCounts().getOrDefault(LootTrackerService.UNIQUE_STRANGE_OLD_LOCKPICK, 0)), COLOR_GREEN));
		uniquesCard.add(createKeyValue(LootTrackerService.UNIQUE_MYSTERIOUS_PAGE, String.valueOf(profile.getUniqueCounts().getOrDefault(LootTrackerService.UNIQUE_MYSTERIOUS_PAGE, 0)), Color.WHITE));
		lootContent.add(uniquesCard);

		// Ring of Endurance Drop Probability & Shop Runs Estimator
		boolean pt = lang == PluginLanguage.PT_BR;
		double roeChance = LootTrackerService.computeRingOfEnduranceChancePercent(profile.getTotalGrandCoffins());
		double avgMarks = lootTrackerService.getAverageMarksPerRun();
		JPanel calcCard = createCard();
		calcCard.add(createSectionTitle(
			pt ? "Ring of Endurance & Meta da Loja" : "Ring of Endurance & Shop Estimator",
			COLOR_ACCENT
		));
		calcCard.add(createKeyValue(
			pt ? "Chance acumulada (1/200)" : "Cumulative Chance (1/200)",
			String.format("%.1f%% (%d KC)", roeChance, profile.getTotalGrandCoffins()),
			COLOR_GREEN
		));
		calcCard.add(createKeyValue(
			pt ? "Média Marks / Run" : "Avg Marks / Run",
			String.format("~%.1f", avgMarks),
			COLOR_CYAN
		));
		calcCard.add(createKeyValue(
			"Hallowed Sack (100)",
			formatRunsLeft(pt, lootTrackerService.estimateRunsRemainingForMarks(100)),
			Color.WHITE
		));
		calcCard.add(createKeyValue(
			"Dark Dye (300)",
			formatRunsLeft(pt, lootTrackerService.estimateRunsRemainingForMarks(300)),
			Color.WHITE
		));
		calcCard.add(createKeyValue(
			"Dark Graceful (1800)",
			formatRunsLeft(pt, lootTrackerService.estimateRunsRemainingForMarks(1800)),
			Color.WHITE
		));
		calcCard.add(createKeyValue(
			"Dark Acorn (3000)",
			formatRunsLeft(pt, lootTrackerService.estimateRunsRemainingForMarks(3000)),
			Color.WHITE
		));
		lootContent.add(calcCard);

		// Read-only Equipment & Inventory Helper
		JPanel gearCard = createCard();
		gearCard.add(createSectionTitle(LocalizationService.t(lang, "gear.title"), COLOR_ACCENT));
		gearCard.add(createWrapText(LocalizationService.t(lang, "gear.notice"), Color.GRAY));
		for (GearCheckItem item : latestGearItems)
		{
			gearCard.add(createKeyValue(
				item.getName(),
				item.isDetected() ? "✓" : "—",
				item.isDetected() ? COLOR_GREEN : Color.GRAY
			));
		}
		lootContent.add(gearCard);

		JPanel logCard = createCard();
		logCard.add(createSectionTitle(LocalizationService.t(lang, "loot.recent"), COLOR_CYAN));
		List<LootRecord> log = profile.getLootHistory();
		if (log.isEmpty())
		{
			logCard.add(createWrapText("No coffin or Sepulchre loot recorded yet.", Color.GRAY));
		}
		else
		{
			int limit = Math.min(8, log.size());
			for (int i = 0; i < limit; i++)
			{
				LootRecord r = log.get(i);
				String detail = ironman
					? r.getQuantity() + "x " + r.getItemName() + " — " + r.getIronmanUtilityNote()
					: r.getQuantity() + "x " + r.getItemName() + " (~" + String.format("%,d", r.getTotalEstimatedGeValue()) + " gp)";
				logCard.add(createWrapText("• " + detail, Color.LIGHT_GRAY));
			}
		}
		lootContent.add(logCard);
	}

	private void rebuildProgressTab(PluginLanguage lang)
	{
		progressContent.removeAll();
		SepulchreProfileData profile = storageService.getActiveProfile();
		double xpHr = sessionTrackerService.getSessionXpPerHour(System.currentTimeMillis());
		ProgressionSnapshot snap = progressionService.buildSnapshot(
			currentAgilityLevel,
			currentAgilityXp,
			config.targetAgilityLevel(),
			xpHr,
			profile.getTotalMarks()
		);

		JPanel goalCard = createCard();
		goalCard.add(createSectionTitle(LocalizationService.t(lang, "progress.title"), COLOR_ACCENT));
		goalCard.add(createKeyValue(LocalizationService.t(lang, "progress.current"), "Lv " + snap.getCurrentLevel(), Color.WHITE));
		goalCard.add(createKeyValue(LocalizationService.t(lang, "progress.target"), "Lv " + snap.getTargetLevel(), COLOR_ACCENT));
		goalCard.add(createKeyValue(LocalizationService.t(lang, "progress.xp_left"), String.format("%,d XP", snap.getXpRemaining()), COLOR_CYAN));
		goalCard.add(createKeyValue(LocalizationService.t(lang, "progress.eta"), String.format("~%.1f hrs", snap.getEstimatedHoursRemaining()), COLOR_GREEN));
		goalCard.add(createKeyValue(LocalizationService.t(lang, "stats.xp_hr"), String.format("%,.0f XP/hr", snap.getEffectiveXpPerHour()), Color.LIGHT_GRAY));

		int pct = snap.getTargetXp() > 0 ? (int) Math.min(100, Math.round((snap.getCurrentXp() * 100.0) / snap.getTargetXp())) : 100;
		JProgressBar bar = new JProgressBar(0, 100);
		bar.setValue(pct);
		bar.setStringPainted(true);
		bar.setString(pct + "% -> Lv " + snap.getTargetLevel());
		bar.setForeground(COLOR_GREEN);
		bar.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		bar.setAlignmentX(LEFT_ALIGNMENT);
		goalCard.add(Box.createVerticalStrut(4));
		goalCard.add(bar);
		progressContent.add(goalCard);

		JPanel unlocksCard = createCard();
		unlocksCard.add(createSectionTitle(LocalizationService.t(lang, "progress.unlocks"), COLOR_CYAN));
		for (int f = 1; f <= 5; f++)
		{
			SepulchreFloor fl = SepulchreFloor.fromNumber(f);
			boolean unlocked = snap.getCurrentLevel() >= fl.getAgilityLevelRequired();
			unlocksCard.add(createKeyValue(
				"Floor " + f + " (Lv " + fl.getAgilityLevelRequired() + ")",
				unlocked ? "Unlocked" : "Locked",
				unlocked ? COLOR_GREEN : Color.GRAY
			));
		}
		progressContent.add(unlocksCard);

		JPanel rewardsCard = createCard();
		rewardsCard.add(createSectionTitle(LocalizationService.t(lang, "progress.rewards"), COLOR_ACCENT));
		for (ProgressionSnapshot.RewardGoal rg : snap.getRewardGoals())
		{
			rewardsCard.add(createKeyValue(rg.getName(), rg.getMarksCost() + " Marks", rg.isAffordable() ? COLOR_GREEN : Color.WHITE));
		}
		progressContent.add(rewardsCard);

		// Compact About & Compliance Summary
		JPanel aboutCard = createCard();
		aboutCard.add(createSectionTitle(LocalizationService.t(lang, "about.title") + " v" + PLUGIN_VERSION, COLOR_ACCENT));
		aboutCard.add(createWrapText(LocalizationService.t(lang, "about.dev") + " • v" + PLUGIN_VERSION + " • 100% Offline", COLOR_CYAN));
		aboutCard.add(createWrapText(LocalizationService.t(lang, "about.desc"), Color.LIGHT_GRAY));
		JButton discordBtn = createSmallButton("Discord Support", new Color(88, 101, 242));
		discordBtn.setAlignmentX(LEFT_ALIGNMENT);
		discordBtn.addActionListener(e -> LinkBrowser.browse(DISCORD_SUPPORT_URL));
		aboutCard.add(Box.createVerticalStrut(4));
		aboutCard.add(discordBtn);
		aboutCard.add(Box.createVerticalStrut(4));
		for (ComplianceAuditEntry entry : ComplianceRegistry.getEntries())
		{
			String tag = "[" + entry.getStatus().name() + (entry.isImplemented() ? " • ON" : " • OMITTED") + "]";
			aboutCard.add(createWrapText(tag + " " + entry.getFeatureName(), entry.isImplemented() ? Color.WHITE : Color.GRAY));
		}
		progressContent.add(aboutCard);
	}

	public ManualTilePromptResult promptNewManualTile(int defaultFloor)
	{
		JTextField labelField = new JTextField("F" + defaultFloor + " Ref");
		JTextField noteField = new JTextField();
		JComboBox<TileCategory> categoryBox = new JComboBox<>(TileCategory.values());
		JPanel dialog = new JPanel(new GridLayout(0, 1, 2, 2));
		dialog.add(new JLabel("Label:"));
		dialog.add(labelField);
		dialog.add(new JLabel("Note:"));
		dialog.add(noteField);
		dialog.add(new JLabel("Category:"));
		dialog.add(categoryBox);

		int result = JOptionPane.showConfirmDialog(
			this,
			dialog,
			"Add Manual Tile Marker",
			JOptionPane.OK_CANCEL_OPTION,
			JOptionPane.PLAIN_MESSAGE
		);
		if (result != JOptionPane.OK_OPTION)
		{
			return null;
		}
		return new ManualTilePromptResult(
			labelField.getText(),
			noteField.getText(),
			(TileCategory) categoryBox.getSelectedItem()
		);
	}

	public static class ManualTilePromptResult
	{
		public final String label;
		public final String note;
		public final TileCategory category;

		public ManualTilePromptResult(String label, String note, TileCategory category)
		{
			this.label = label;
			this.note = note;
			this.category = category;
		}
	}

	private void handleExportTiles()
	{
		List<Filepath> selected = new Filepath.Chooser()
			.setIsSave()
			.setAcceptsFiles()
			.setDialogTitle("Export Manual Sepulchre Tiles")
			.addExtensionFilter("JSON files (*.json)", "json")
			.setDefaultExtension("json")
			.setFileName("sepulchre-master-tiles.json")
			.showDialog(this);
		if (selected == null || selected.isEmpty())
		{
			return;
		}
		try
		{
			storageService.exportTiles(tileManager.getAllMarkers(), selected.get(0));
			JOptionPane.showMessageDialog(this, "Exported manual tiles successfully.");
		}
		catch (IOException ex)
		{
			JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleImportTiles()
	{
		List<Filepath> selected = new Filepath.Chooser()
			.setIsOpen()
			.setAcceptsFiles()
			.setDialogTitle("Import Manual Sepulchre Tiles")
			.addExtensionFilter("JSON files (*.json)", "json")
			.showDialog(this);
		if (selected == null || selected.isEmpty())
		{
			return;
		}
		try
		{
			List<ManualTileMarker> imported = storageService.importTiles(selected.get(0), floorDetectionService);
			int added = tileManager.mergeImportedMarkers(imported);
			rebuildTilesTab(config.language());
			revalidate();
			JOptionPane.showMessageDialog(this, "Imported " + added + " new manual tile markers.");
		}
		catch (IOException ex)
		{
			JOptionPane.showMessageDialog(this, "Import failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handlePasteTilesJson()
	{
		JTextArea area = new JTextArea(6, 28);
		area.setLineWrap(true);
		int choice = JOptionPane.showConfirmDialog(
			this,
			new JScrollPane(area),
			"Paste RuneLite Ground Markers or Sepulchre JSON",
			JOptionPane.OK_CANCEL_OPTION,
			JOptionPane.PLAIN_MESSAGE
		);
		if (choice != JOptionPane.OK_OPTION)
		{
			return;
		}
		try
		{
			List<ManualTileMarker> imported = storageService.parseTilesFromJson(area.getText(), floorDetectionService);
			int added = tileManager.mergeImportedMarkers(imported);
			rebuildTilesTab(config.language());
			revalidate();
			JOptionPane.showMessageDialog(this, "Imported " + added + " new manual tile markers.");
		}
		catch (IOException ex)
		{
			JOptionPane.showMessageDialog(this, "Paste import failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private JPanel buildVisualTimingGuideCard(PluginLanguage lang)
	{
		boolean pt = lang == PluginLanguage.PT_BR;
		JPanel card = createCard();
		card.add(createSectionTitle(
			pt ? "Guia Visual: Quando Clicar nos Tiles?" : "Visual Guide: When to Click Tiles?",
			COLOR_ACCENT
		));

		card.add(createLegendRow(
			new Color(255, 95, 50),
			pt ? "1. Fogo ACESO na frente → ESPERE no tile atual" : "1. Flame ON ahead → WAIT on your current tile"
		));
		card.add(createLegendRow(
			new Color(0, 230, 118),
			pt ? "2. Fogo APAGOU (1º tick) → CLIQUE no próximo tile" : "2. Flame OFF (1st tick) → CLICK the next tile"
		));
		card.add(createLegendRow(
			new Color(255, 255, 255),
			pt ? "3. Quadrado BRANCO = seu True Tile (Run = 2 tiles/tick)" : "3. WHITE box = your True Tile (Run = 2 tiles/tick)"
		));
		card.add(createLegendRow(
			new Color(255, 45, 45),
			pt ? "4. Quadrado VERMELHO grosso = Bolt / Sword ativo" : "4. Bold RED box = Active Bolt / Sword hazard"
		));
		card.add(createLegendRow(
			new Color(180, 180, 180),
			pt ? "5. Quadrado CINZA claro = onde seu clique vai cair" : "5. Light GRAY box = your Click Destination tile"
		));
		return card;
	}

	private JPanel createLegendRow(Color swatchColor, String text)
	{
		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.setOpaque(false);
		row.setAlignmentX(LEFT_ALIGNMENT);
		row.setBorder(new EmptyBorder(2, 0, 2, 0));

		JPanel swatch = new JPanel();
		swatch.setPreferredSize(new Dimension(12, 12));
		swatch.setMaximumSize(new Dimension(12, 12));
		swatch.setBackground(swatchColor);
		swatch.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));

		JPanel swatchWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
		swatchWrap.setOpaque(false);
		swatchWrap.add(swatch);

		row.add(swatchWrap, BorderLayout.WEST);
		row.add(createWrapText(text, Color.LIGHT_GRAY), BorderLayout.CENTER);
		return row;
	}

	private static String formatRunsLeft(boolean pt, int runs)
	{
		if (runs <= 0)
		{
			return pt ? "Pronto!" : "Ready!";
		}
		return "~" + runs + (runs == 1 ? " run" : " runs");
	}

	private JPanel wrapTab(JPanel content)
	{
		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(COLOR_BG);
		wrapper.setBorder(new EmptyBorder(6, 6, 8, 6));
		content.setBackground(COLOR_BG);
		wrapper.add(content, BorderLayout.NORTH);
		return wrapper;
	}

	private JPanel createCard()
	{
		int pad = config.compactPanel() ? 5 : 7;
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(COLOR_CARD);
		card.setBorder(new CompoundBorder(
			BorderFactory.createLineBorder(COLOR_CARD_BORDER, 1),
			new EmptyBorder(pad, pad, pad, pad)
		));
		return card;
	}

	private JPanel createBulletCard(String title, List<String> lines, Color titleColor)
	{
		JPanel card = createCard();
		card.add(createSectionTitle(title, titleColor));
		for (String line : lines)
		{
			card.add(createWrapText("• " + line, Color.LIGHT_GRAY));
		}
		return card;
	}

	private JTextArea createSectionTitle(String text, Color color)
	{
		JTextArea area = new JTextArea(text);
		if (area.getCaret() instanceof DefaultCaret)
		{
			((DefaultCaret) area.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
		}
		area.setColumns(1);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setForeground(color);
		area.setFont(uiBoldFont());
		area.setBorder(new EmptyBorder(0, 0, 2, 0));
		area.setAlignmentX(LEFT_ALIGNMENT);
		return area;
	}

	private JPanel createKeyValue(String key, String value, Color valueColor)
	{
		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.setOpaque(false);
		row.setAlignmentX(LEFT_ALIGNMENT);
		JLabel k = new JLabel(key);
		k.setFont(uiSmallFont());
		k.setForeground(Color.LIGHT_GRAY);
		k.setMinimumSize(new Dimension(0, 0));
		k.setToolTipText(key);
		JLabel v = new JLabel(value, SwingConstants.RIGHT);
		v.setFont(uiBoldFont());
		v.setForeground(valueColor);
		row.add(k, BorderLayout.CENTER);
		row.add(v, BorderLayout.EAST);
		return row;
	}

	private JTextArea createWrapText(String text, Color fg)
	{
		JTextArea area = new JTextArea(text);
		if (area.getCaret() instanceof DefaultCaret)
		{
			((DefaultCaret) area.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
		}
		area.setColumns(1);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setForeground(fg);
		area.setFont(uiSmallFont());
		area.setBorder(new EmptyBorder(1, 0, 1, 0));
		area.setAlignmentX(LEFT_ALIGNMENT);
		return area;
	}

	private JButton createSmallButton(String text, Color bg)
	{
		JButton btn = new JButton(text);
		btn.setFont(uiSmallFont());
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setMargin(new Insets(3, 4, 3, 4));
		return btn;
	}

	private Font uiSmallFont()
	{
		if (config.language() != null && config.language().isNonLatinScript())
		{
			return new Font(Font.SANS_SERIF, Font.PLAIN, 11);
		}
		return FontManager.getRunescapeSmallFont();
	}

	private Font uiBoldFont()
	{
		if (config.language() != null && config.language().isNonLatinScript())
		{
			return new Font(Font.SANS_SERIF, Font.BOLD, 12);
		}
		return FontManager.getRunescapeBoldFont();
	}
}
