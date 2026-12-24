package com.ck8.sepulchremaster;

import com.ck8.sepulchremaster.analysis.PerformanceAnalysisService;
import com.ck8.sepulchremaster.compliance.ComplianceRegistry;
import com.ck8.sepulchremaster.equipment.EquipmentHelperService;
import com.ck8.sepulchremaster.equipment.GearCheckItem;
import com.ck8.sepulchremaster.floor.FloorDetectionService;
import com.ck8.sepulchremaster.floor.SepulchreFloor;
import com.ck8.sepulchremaster.guide.FloorGuideRepository;
import com.ck8.sepulchremaster.heatmap.HeatmapService;
import com.ck8.sepulchremaster.i18n.LocalizationService;
import com.ck8.sepulchremaster.i18n.PluginLanguage;
import com.ck8.sepulchremaster.loot.LootTrackerService;
import com.ck8.sepulchremaster.model.ManualTileMarker;
import com.ck8.sepulchremaster.model.ObstacleType;
import com.ck8.sepulchremaster.model.TileCategory;
import com.ck8.sepulchremaster.persistence.SepulchreStorageService;
import com.ck8.sepulchremaster.progression.ProgressionService;
import com.ck8.sepulchremaster.progression.ProgressionSnapshot;
import com.ck8.sepulchremaster.routes.RouteFocus;
import com.ck8.sepulchremaster.routes.RouteLibraryService;
import com.ck8.sepulchremaster.session.SessionTrackerService;
import com.ck8.sepulchremaster.tiles.ManualTileManager;
import com.google.gson.Gson;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import net.runelite.api.ItemID;
import net.runelite.api.coords.WorldPoint;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SepulchreMasterCoreTest
{
	private SepulchreMasterConfig config;
	private SepulchreStorageService storageService;
	private ManualTileManager tileManager;
	private SessionTrackerService sessionTracker;
	private PerformanceAnalysisService analysisService;
	private HeatmapService heatmapService;
	private LootTrackerService lootTracker;

	@Before
	public void setUp()
	{
		config = mock(SepulchreMasterConfig.class);
		when(config.language()).thenReturn(PluginLanguage.EN);
		when(config.showManualTiles()).thenReturn(true);
		when(config.defaultTileColor()).thenReturn(Color.CYAN);
		when(config.categorySafeSpot()).thenReturn(true);
		when(config.categoryCoffin()).thenReturn(true);
		when(config.categoryNote()).thenReturn(true);
		when(config.maxRunHistory()).thenReturn(200);
		when(config.targetAgilityLevel()).thenReturn(99);

		storageService = new SepulchreStorageService(new Gson());
		tileManager = new ManualTileManager(storageService, config);
		sessionTracker = new SessionTrackerService(storageService, config);
		analysisService = new PerformanceAnalysisService();
		heatmapService = new HeatmapService();
		lootTracker = new LootTrackerService(storageService);
	}

	@Test
	public void testComplianceRegistryHasZeroProhibitedImplemented()
	{
		assertFalse("Prohibited features must never be implemented", ComplianceRegistry.hasProhibitedImplemented());
		assertTrue(ComplianceRegistry.getEntries().size() >= 10);

		net.runelite.client.plugins.PluginDescriptor descriptor =
			SepulchreMasterPlugin.class.getAnnotation(net.runelite.client.plugins.PluginDescriptor.class);
		assertNotNull(descriptor);
		assertEquals("hallowed-helper", descriptor.internalName());
	}

	@Test
	public void testAllSevenLanguagesHaveCoreTranslations()
	{
		assertEquals(7, PluginLanguage.values().length);
		String[] requiredKeys = {
			"app.title", "tab.guide", "tab.tiles", "tab.routes", "tab.stats",
			"tab.analysis", "tab.loot", "tab.gear", "tab.progress", "tab.about"
		};
		for (PluginLanguage lang : PluginLanguage.values())
		{
			for (String key : requiredKeys)
			{
				assertTrue("Missing key " + key + " in " + lang, LocalizationService.hasKey(lang, key));
				assertFalse(LocalizationService.t(lang, key).isBlank());
			}
		}
	}

	@Test
	public void testFloorDetectionAllFiveFloorsAndLobby()
	{
		FloorDetectionService detector = new FloorDetectionService();
		assertEquals(SepulchreFloor.LOBBY, detector.detectFloorFromRegion(9565, 0));
		assertEquals(SepulchreFloor.FLOOR_1, detector.detectFloorFromRegion(8797, 2));
		assertEquals(SepulchreFloor.FLOOR_2, detector.detectFloorFromRegion(9821, 2));
		assertEquals(SepulchreFloor.FLOOR_3, detector.detectFloorFromRegion(9563, 1));
		assertEquals(SepulchreFloor.FLOOR_4, detector.detectFloorFromRegion(10074, 1));
		assertEquals(SepulchreFloor.FLOOR_5, detector.detectFloorFromRegion(9052, 0));
		assertTrue(detector.isSepulchreRegion(9052));
		assertFalse(detector.isSepulchreRegion(12850));
	}

	@Test
	public void testManualTileManagerCrudAndCategoryFiltering()
	{
		WorldPoint wp = WorldPoint.fromRegion(8797, 24, 30, 2);
		ManualTileMarker m = tileManager.addMarker(1, wp, "Entry Safe", "Wait for flame", TileCategory.SAFE_REFERENCE, Color.GREEN);
		assertNotNull(m);
		assertEquals(1, tileManager.getMarkersForFloor(1).size());
		assertEquals(1, tileManager.getVisibleMarkersForRegion(8797).size());

		tileManager.toggleMarkerVisibility(m.getId());
		assertEquals(0, tileManager.getVisibleMarkersForRegion(8797).size());

		tileManager.toggleMarkerVisibility(m.getId());
		assertTrue(tileManager.removeMarker(m.getId()));
		assertEquals(0, tileManager.getAllMarkers().size());
	}

	@Test
	public void testGroundMarkersJsonImportDetectsAllFloorsAndColors() throws Exception
	{
		FloorDetectionService detector = new FloorDetectionService();
		String sampleJson = "["
			+ "{\"regionId\":9053,\"regionX\":33,\"regionY\":14,\"z\":2,\"color\":\"#FFFFAD00\"},"
			+ "{\"regionId\":9054,\"regionX\":33,\"regionY\":0,\"z\":2,\"color\":\"#FFFFAD00\"},"
			+ "{\"regionId\":10077,\"regionX\":26,\"regionY\":19,\"z\":2,\"color\":\"#FFFFAD00\"},"
			+ "{\"regionId\":9563,\"regionX\":48,\"regionY\":36,\"z\":2,\"color\":\"#FFFFAD00\"},"
			+ "{\"regionId\":10075,\"regionX\":26,\"regionY\":17,\"z\":2,\"color\":\"#FFFFAD00\"},"
			+ "{\"regionId\":9051,\"regionX\":50,\"regionY\":51,\"z\":0,\"color\":\"#FFFF0000\"}"
			+ "]";
		List<ManualTileMarker> parsed = storageService.parseTilesFromJson(sampleJson, detector);
		assertEquals(6, parsed.size());
		assertEquals(1, parsed.get(0).getFloorNumber());
		assertEquals(1, parsed.get(1).getFloorNumber());
		assertEquals(2, parsed.get(2).getFloorNumber());
		assertEquals(3, parsed.get(3).getFloorNumber());
		assertEquals(4, parsed.get(4).getFloorNumber());
		assertEquals(5, parsed.get(5).getFloorNumber());
		assertEquals("#FFAD00", parsed.get(0).getColorHex());
		assertEquals("#FF0000", parsed.get(5).getColorHex());
		assertEquals(6, tileManager.mergeImportedMarkers(parsed));
		assertEquals(2, tileManager.getVisibleMarkersForFloor(1).size());
	}

	@Test
	public void testMovingObstacleNpcIdsMatchOfficialSepulchreBoltsAndSwords()
	{
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isArrowNpc(9672));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isArrowNpc(9673));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isArrowNpc(9674));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isSwordNpc(9669));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isSwordNpc(9670));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isSwordNpc(9671));
		assertFalse(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isArrowNpc(1234));
		assertFalse(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isSwordNpc(1234));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isObjectiveName("Coffin"));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isObjectiveName("Grand Hallowed Coffin"));
		assertTrue(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isObjectiveName("Stairs"));
		assertFalse(com.ck8.sepulchremaster.tiles.MovingObstacleOverlay.isObjectiveName("Bank booth"));
	}

	@Test
	public void testSessionTrackingMistakeAnalysisAndHeatmap()
	{
		long t = 1_000_000L;
		sessionTracker.onFloorChanged(SepulchreFloor.LOBBY, SepulchreFloor.FLOOR_1, t);
		assertTrue(sessionTracker.isRunActive());

		sessionTracker.onAgilityXpGained(1500);
		sessionTracker.recordMistake(1, WorldPoint.fromRegion(8797, 20, 20, 2), ObstacleType.WIZARD_STATUE, 3000L, "Flame hit", t + 10_000L);
		sessionTracker.onFloorChanged(SepulchreFloor.FLOOR_1, SepulchreFloor.FLOOR_2, t + 45_000L);
		sessionTracker.onFloorChanged(SepulchreFloor.FLOOR_2, SepulchreFloor.FLOOR_5, t + 120_000L);
		sessionTracker.onGrandCoffinCompleted(t + 240_000L);

		assertFalse(sessionTracker.isRunActive());
		assertEquals(1, storageService.getActiveProfile().getRunHistory().size());

		PerformanceAnalysisService.AnalysisSummary summary = analysisService.analyze(storageService.getActiveProfile().getRunHistory());
		assertEquals(1, summary.getCompletedRuns());
		assertEquals(100.0, summary.getCompletionRatePercent(), 0.01);
		assertEquals(Integer.valueOf(1), summary.getHardestFloor());
		assertEquals(ObstacleType.WIZARD_STATUE, summary.getTopMistakeObstacle());

		List<HeatmapService.HeatmapCell> heat = heatmapService.buildFloorHeatmap(storageService.getActiveProfile().getRunHistory(), 1, 25);
		assertEquals(1, heat.size());
		assertEquals(1, heat.get(0).getFailureCount());

		List<String> feedback = analysisService.generateSmartFeedback(PluginLanguage.PT_BR, summary, 0L);
		assertFalse(feedback.isEmpty());
	}

	@Test
	public void testLootEquipmentGuidesRoutesAndProgression()
	{
		lootTracker.recordCoffinOpened(true);
		lootTracker.recordItemLoot(ItemID.HALLOWED_MARK, "Hallowed mark", 12, 0);
		lootTracker.recordItemLoot(ItemID.RING_OF_ENDURANCE_UNCHARGED, "Ring of endurance (uncharged)", 1, 20_000_000);
		assertEquals(12, storageService.getActiveProfile().getTotalMarks());
		assertEquals(1, storageService.getActiveProfile().getTotalGrandCoffins());
		assertEquals(20_000_000L, lootTracker.getTotalEstimatedGeValue());
		assertEquals(0.0, LootTrackerService.computeRingOfEnduranceChancePercent(0), 0.001);
		assertEquals(63.30, LootTrackerService.computeRingOfEnduranceChancePercent(200), 0.1);
		assertTrue(lootTracker.estimateRunsRemainingForMarks(300) > 0);
		assertEquals(0, lootTracker.estimateRunsRemainingForMarks(10));

		EquipmentHelperService gear = new EquipmentHelperService();
		List<GearCheckItem> evaluated = gear.evaluateAgainstIds(Set.of(ItemID.HALLOWED_RING, ItemID.HALLOWED_HAMMER));
		long detectedCount = evaluated.stream().filter(GearCheckItem::isDetected).count();
		assertTrue(detectedCount >= 2);

		FloorGuideRepository guides = new FloorGuideRepository();
		assertEquals(52, guides.getGuide(SepulchreFloor.FLOOR_1).getLevelRequirement());
		assertEquals(92, guides.getGuide(SepulchreFloor.FLOOR_5).getLevelRequirement());

		RouteLibraryService routes = new RouteLibraryService();
		assertEquals(1, routes.filterRoutes(5, null).size());

		ProgressionService prog = new ProgressionService();
		ProgressionSnapshot snap = prog.buildSnapshot(72, 900_000, 99, 65_000.0, 260);
		assertEquals(3, snap.getHighestUnlockedFloor());
		assertEquals(Integer.valueOf(4), snap.getNextFloorUnlock());
		assertTrue(snap.getXpRemaining() > 0);
	}
}
