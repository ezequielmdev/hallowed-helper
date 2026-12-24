package com.ck8.sepulchremaster.ui;

import com.ck8.sepulchremaster.SepulchreMasterConfig;
import com.ck8.sepulchremaster.analysis.PerformanceAnalysisService;
import com.ck8.sepulchremaster.floor.FloorDetectionService;
import com.ck8.sepulchremaster.floor.SepulchreFloor;
import com.ck8.sepulchremaster.session.SessionTrackerService;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * Minimal, non-intrusive HUD box shown only inside the Hallowed Sepulchre.
 * Displays current floor, run timer, current floor split vs PB, and session XP/hr.
 */
public class SepulchreSessionOverlay extends OverlayPanel
{
	private final SepulchreMasterConfig config;
	private final FloorDetectionService floorDetectionService;
	private final SessionTrackerService sessionTrackerService;

	@Inject
	public SepulchreSessionOverlay(
		SepulchreMasterConfig config,
		FloorDetectionService floorDetectionService,
		SessionTrackerService sessionTrackerService)
	{
		this.config = config;
		this.floorDetectionService = floorDetectionService;
		this.sessionTrackerService = sessionTrackerService;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showHudStats() || !floorDetectionService.isInSepulchreArea())
		{
			return null;
		}
		panelComponent.getChildren().clear();

		SepulchreFloor floor = floorDetectionService.getCurrentFloor();
		long now = System.currentTimeMillis();

		panelComponent.getChildren().add(TitleComponent.builder()
			.text("Hallowed Helper")
			.color(new Color(235, 195, 90))
			.build());

		panelComponent.getChildren().add(LineComponent.builder()
			.left("Area:")
			.right(floor.isActiveCourse() ? ("Floor " + floor.getNumber()) : "Lobby")
			.rightColor(Color.WHITE)
			.build());

		if (sessionTrackerService.isRunActive())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Run:")
				.right(PerformanceAnalysisService.formatDuration(sessionTrackerService.getCurrentRunElapsedMs(now)))
				.rightColor(new Color(120, 220, 255))
				.build());

			long floorMs = sessionTrackerService.getCurrentFloorElapsedMs(now);
			long floorPbMs = sessionTrackerService.getCurrentFloorPbMs();
			String floorSplitStr = PerformanceAnalysisService.formatDuration(floorMs);
			Color splitColor = Color.WHITE;
			if (floorPbMs > 0L)
			{
				long delta = floorMs - floorPbMs;
				String sign = delta <= 0L ? "-" : "+";
				floorSplitStr += " (" + sign + PerformanceAnalysisService.formatDuration(Math.abs(delta)) + ")";
				splitColor = delta <= 0L ? new Color(95, 225, 130) : new Color(245, 115, 100);
			}
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Floor:")
				.right(floorSplitStr)
				.rightColor(splitColor)
				.build());
		}

		panelComponent.getChildren().add(LineComponent.builder()
			.left("XP/hr:")
			.right(String.format("%,.0f", sessionTrackerService.getSessionXpPerHour(now)))
			.rightColor(new Color(120, 235, 145))
			.build());

		return super.render(graphics);
	}
}
