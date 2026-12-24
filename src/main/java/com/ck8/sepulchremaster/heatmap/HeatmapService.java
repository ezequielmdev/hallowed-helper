package com.ck8.sepulchremaster.heatmap;

import com.ck8.sepulchremaster.model.MistakeEvent;
import com.ck8.sepulchremaster.model.RunRecord;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Singleton;
import lombok.Value;

/**
 * Builds purely retrospective sidebar heatmap cells from historical mistake records.
 * Never functions as a live in-world safety indicator.
 */
@Singleton
public class HeatmapService
{
	@Value
	public static class HeatmapCell
	{
		int floorNumber;
		int gridX;
		int gridY;
		int failureCount;
		long totalTimeLostMs;
		double normalizedIntensity;
	}

	public List<HeatmapCell> buildFloorHeatmap(List<RunRecord> history, int floorNumber, int maxRunsToInspect)
	{
		if (history == null || history.isEmpty())
		{
			return List.of();
		}
		Map<String, int[]> counts = new HashMap<>();
		Map<String, Long> timeLost = new HashMap<>();

		int inspected = 0;
		for (RunRecord run : history)
		{
			if (maxRunsToInspect > 0 && inspected >= maxRunsToInspect)
			{
				break;
			}
			inspected++;
			if (run.getMistakes() == null)
			{
				continue;
			}
			for (MistakeEvent m : run.getMistakes())
			{
				if (m.getFloorNumber() != floorNumber)
				{
					continue;
				}
				int gx = Math.max(0, Math.min(15, m.getRegionX() / 4));
				int gy = Math.max(0, Math.min(15, m.getRegionY() / 4));
				String key = gx + ":" + gy;
				counts.computeIfAbsent(key, k -> new int[]{gx, gy, 0})[2]++;
				timeLost.merge(key, Math.max(0L, m.getEstimatedTimeLostMs()), Long::sum);
			}
		}

		int maxCount = counts.values().stream().mapToInt(a -> a[2]).max().orElse(1);
		List<HeatmapCell> cells = new ArrayList<>(counts.size());
		for (Map.Entry<String, int[]> e : counts.entrySet())
		{
			int[] v = e.getValue();
			double intensity = Math.min(1.0, (double) v[2] / Math.max(1, maxCount));
			cells.add(new HeatmapCell(
				floorNumber,
				v[0],
				v[1],
				v[2],
				timeLost.getOrDefault(e.getKey(), 0L),
				intensity
			));
		}
		return cells;
	}
}
