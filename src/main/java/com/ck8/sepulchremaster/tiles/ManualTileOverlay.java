package com.ck8.sepulchremaster.tiles;

import com.ck8.sepulchremaster.SepulchreMasterConfig;
import com.ck8.sepulchremaster.floor.FloorDetectionService;
import com.ck8.sepulchremaster.model.ManualTileMarker;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.Collection;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Renders strictly user-created static manual tile markers inside instanced Hallowed Sepulchre regions.
 * Uses {@link WorldPoint#toLocalInstance} so markers align cleanly in dynamic instances.
 * Never predicts traps, never changes color dynamically, and never indicates the next safe tile.
 */
public class ManualTileOverlay extends Overlay
{
	private final Client client;
	private final SepulchreMasterConfig config;
	private final FloorDetectionService floorDetectionService;
	private final ManualTileManager tileManager;

	@Inject
	public ManualTileOverlay(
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
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showManualTiles() || !floorDetectionService.isInSepulchreArea())
		{
			return null;
		}
		int floorNumber = floorDetectionService.getCurrentFloor().getNumber();
		if (floorNumber < 1 || floorNumber > 5)
		{
			return null;
		}

		List<ManualTileMarker> markers = tileManager.getVisibleMarkersForFloor(floorNumber);
		if (markers.isEmpty())
		{
			return null;
		}

		int fillAlpha = (int) Math.round((Math.max(0, Math.min(100, config.tileFillOpacity())) / 100.0) * 255.0);
		int borderAlpha = (int) Math.round((Math.max(15, Math.min(100, config.tileBorderOpacity())) / 100.0) * 255.0);
		Color fallback = config.defaultTileColor();

		for (ManualTileMarker marker : markers)
		{
			WorldPoint templatePoint = WorldPoint.fromRegion(
				marker.getRegionId(),
				marker.getRegionX(),
				marker.getRegionY(),
				marker.getPlane()
			);

			Collection<WorldPoint> instancePoints = WorldPoint.toLocalInstance(client.getTopLevelWorldView(), templatePoint);
			for (WorldPoint wp : instancePoints)
			{
				if (wp.getPlane() != client.getTopLevelWorldView().getPlane())
				{
					continue;
				}
				LocalPoint lp = LocalPoint.fromWorld(client.getTopLevelWorldView(), wp);
				if (lp == null)
				{
					continue;
				}
				Polygon poly = Perspective.getCanvasTilePoly(client, lp);
				if (poly == null)
				{
					continue;
				}

				Color baseColor = marker.resolveColor(fallback);
				boolean isGuideSpacer = marker.getCategory() == com.ck8.sepulchremaster.model.TileCategory.CUSTOM_NOTE;
				int effectiveBorderAlpha = isGuideSpacer ? Math.max(25, borderAlpha / 2) : borderAlpha;
				int effectiveFillAlpha = isGuideSpacer ? 0 : fillAlpha;
				Color borderColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), effectiveBorderAlpha);
				Color fillColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), effectiveFillAlpha);
				BasicStroke subtleStroke = new BasicStroke(
					1.2f,
					BasicStroke.CAP_BUTT,
					BasicStroke.JOIN_MITER,
					10.0f,
					new float[]{4.0f, 3.0f},
					0.0f
				);
				OverlayUtil.renderPolygon(graphics, poly, borderColor, fillColor, subtleStroke);

				if (config.showTileLabels() && marker.getLabel() != null && !marker.getLabel().isBlank())
				{
					Point textLocation = Perspective.getCanvasTextLocation(client, graphics, lp, marker.getLabel(), 0);
					if (textLocation != null)
					{
						OverlayUtil.renderTextLocation(graphics, textLocation, marker.getLabel(), borderColor);
					}
				}
			}
		}

		return null;
	}
}
