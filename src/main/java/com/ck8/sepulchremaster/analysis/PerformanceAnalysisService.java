package com.ck8.sepulchremaster.analysis;

import com.ck8.sepulchremaster.i18n.LocalizationService;
import com.ck8.sepulchremaster.i18n.PluginLanguage;
import com.ck8.sepulchremaster.model.MistakeEvent;
import com.ck8.sepulchremaster.model.ObstacleType;
import com.ck8.sepulchremaster.model.RunRecord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Singleton;
import lombok.Builder;
import lombok.Value;

/**
 * Purely retrospective performance and mistake analytics engine.
 * Computes averages across 10/25/50/100 runs, mistake distributions, time lost,
 * and post-run educational feedback.
 */
@Singleton
public class PerformanceAnalysisService
{
	@Value
	@Builder
	public static class AnalysisSummary
	{
		int totalRuns;
		int completedRuns;
		int abandonedRuns;
		double completionRatePercent;
		long averageCompletedDurationMs;
		long avgLast10Ms;
		long avgLast25Ms;
		long avgLast50Ms;
		long avgLast100Ms;
		int totalMistakes;
		long totalEstimatedTimeLostMs;
		Map<ObstacleType, Integer> mistakesByObstacle;
		Map<Integer, Integer> mistakesByFloor;
		Integer hardestFloor;
		ObstacleType topMistakeObstacle;
	}

	public AnalysisSummary analyze(List<RunRecord> history)
	{
		if (history == null || history.isEmpty())
		{
			return AnalysisSummary.builder()
				.mistakesByObstacle(new EnumMap<>(ObstacleType.class))
				.mistakesByFloor(new HashMap<>())
				.build();
		}

		int completed = 0;
		int abandoned = 0;
		long completedDurationSum = 0L;
		int totalMistakes = 0;
		long totalTimeLost = 0L;
		Map<ObstacleType, Integer> byObstacle = new EnumMap<>(ObstacleType.class);
		Map<Integer, Integer> byFloor = new HashMap<>();

		for (RunRecord r : history)
		{
			if (r.isCompleted())
			{
				completed++;
				completedDurationSum += Math.max(0L, r.getTotalDurationMs());
			}
			else if (r.isAbandoned())
			{
				abandoned++;
			}

			if (r.getMistakes() != null)
			{
				for (MistakeEvent m : r.getMistakes())
				{
					totalMistakes++;
					totalTimeLost += Math.max(0L, m.getEstimatedTimeLostMs());
					ObstacleType type = m.getObstacleType() != null ? m.getObstacleType() : ObstacleType.INDETERMINATE;
					byObstacle.merge(type, 1, Integer::sum);
					if (m.getFloorNumber() >= 1 && m.getFloorNumber() <= 5)
					{
						byFloor.merge(m.getFloorNumber(), 1, Integer::sum);
					}
				}
			}
		}

		Integer hardestFloor = byFloor.entrySet().stream()
			.max(Comparator.comparingInt(Map.Entry::getValue))
			.map(Map.Entry::getKey)
			.orElse(null);

		ObstacleType topObstacle = byObstacle.entrySet().stream()
			.max(Comparator.comparingInt(Map.Entry::getValue))
			.map(Map.Entry::getKey)
			.orElse(null);

		double rate = history.isEmpty() ? 0.0 : (completed * 100.0) / history.size();
		long avgCompleted = completed > 0 ? completedDurationSum / completed : 0L;

		return AnalysisSummary.builder()
			.totalRuns(history.size())
			.completedRuns(completed)
			.abandonedRuns(abandoned)
			.completionRatePercent(rate)
			.averageCompletedDurationMs(avgCompleted)
			.avgLast10Ms(averageLastNCompleted(history, 10))
			.avgLast25Ms(averageLastNCompleted(history, 25))
			.avgLast50Ms(averageLastNCompleted(history, 50))
			.avgLast100Ms(averageLastNCompleted(history, 100))
			.totalMistakes(totalMistakes)
			.totalEstimatedTimeLostMs(totalTimeLost)
			.mistakesByObstacle(byObstacle)
			.mistakesByFloor(byFloor)
			.hardestFloor(hardestFloor)
			.topMistakeObstacle(topObstacle)
			.build();
	}

	/**
	 * Generates post-run educational recommendations (never shown as timed cues during active obstacles).
	 */
	public List<String> generateSmartFeedback(
		PluginLanguage lang,
		AnalysisSummary summary,
		long lastPbImprovementMs)
	{
		List<String> tips = new ArrayList<>();
		if (summary == null || summary.getTotalRuns() == 0)
		{
			tips.add(LocalizationService.t(lang, "analysis.no_data"));
			return tips;
		}

		if (lastPbImprovementMs > 0L)
		{
			tips.add(LocalizationService.tf(lang, "analysis.pb_beat", formatDuration(lastPbImprovementMs)));
		}
		if (summary.getHardestFloor() != null)
		{
			int count = summary.getMistakesByFloor().getOrDefault(summary.getHardestFloor(), 0);
			tips.add(LocalizationService.tf(lang, "analysis.focus_floor", summary.getHardestFloor(), count));
		}
		if (summary.getTopMistakeObstacle() != null)
		{
			int count = summary.getMistakesByObstacle().getOrDefault(summary.getTopMistakeObstacle(), 0);
			tips.add(LocalizationService.tf(
				lang,
				"analysis.focus_obstacle",
				summary.getTopMistakeObstacle().getDisplayName(),
				count
			));
		}
		if (tips.isEmpty())
		{
			tips.add(LocalizationService.t(lang, "analysis.steady"));
		}
		return tips;
	}

	private long averageLastNCompleted(List<RunRecord> history, int limit)
	{
		long sum = 0L;
		int count = 0;
		for (RunRecord r : history)
		{
			if (r.isCompleted() && r.getTotalDurationMs() > 0L)
			{
				sum += r.getTotalDurationMs();
				count++;
				if (count >= limit)
				{
					break;
				}
			}
		}
		return count > 0 ? sum / count : 0L;
	}

	public static String formatDuration(long ms)
	{
		if (ms <= 0L)
		{
			return "--:--";
		}
		long totalSeconds = ms / 1000L;
		long minutes = totalSeconds / 60L;
		long seconds = totalSeconds % 60L;
		return String.format("%d:%02d", minutes, seconds);
	}
}
