package com.ck8.sepulchremaster.tiles;

import com.ck8.sepulchremaster.SepulchreMasterConfig;
import com.ck8.sepulchremaster.floor.FloorDetectionService;
import com.ck8.sepulchremaster.model.ManualTileMarker;
import com.ck8.sepulchremaster.model.TileCategory;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.Collection;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Renders the player's static Sepulchre tile markers on the minimap.
 */
@Singleton
public class ManualTileMinimapOverlay extends Overlay
{
	private final Client client;
	private final SepulchreMasterConfig config;
	private final FloorDetectionService floorDetectionService;
	private final ManualTileManager tileManager;

	@Inject
	public ManualTileMinimapOverlay(
		Client client,
		SepulchreMasterConfig config,
		FloorDetectionService floorDetectionService,
		ManualTileManager tileManager)
	{
		this.client = client;
		this.config = config;
		this.floorDetectionService = floorDetectionService;
		this.tileManager = tileManager;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showManualTiles() || !config.showMinimapTiles() || !floorDetectionService.isInSepulchreArea())
		{
			return null;
		}
		int floorNumber = floorDetectionService.getCurrentFloor().getNumber();
		if (floorNumber < 1 || floorNumber > 5)
		{
			return null;
		}

		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return null;
		}

		List<ManualTileMarker> markers = tileManager.getVisibleMarkersForFloor(floorNumber);
		if (markers.isEmpty())
		{
			return null;
		}

		Color fallback = config.defaultTileColor();
		int plane = worldView.getPlane();

		for (ManualTileMarker marker : markers)
		{
			WorldPoint templatePoint = WorldPoint.fromRegion(
				marker.getRegionId(),
				marker.getRegionX(),
				marker.getRegionY(),
				marker.getPlane()
			);

			Collection<WorldPoint> instancePoints = WorldPoint.toLocalInstance(worldView, templatePoint);
			for (WorldPoint wp : instancePoints)
			{
				if (wp.getPlane() != plane)
				{
					continue;
				}
				LocalPoint lp = LocalPoint.fromWorld(worldView, wp);
				if (lp == null)
				{
					continue;
				}
				Point mm = Perspective.localToMinimap(client, lp);
				if (mm == null)
				{
					continue;
				}

				Color base = marker.resolveColor(fallback);
				boolean isGuide = marker.getCategory() == TileCategory.CUSTOM_NOTE;
				int alpha = isGuide ? 110 : 215;
				int size = isGuide ? 2 : 4;
				Color drawColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
				OverlayUtil.renderMinimapRect(client, graphics, mm, size, size, drawColor);
			}
		}

		return null;
	}
}
