package com.ck8.sepulchremaster.session;

import com.ck8.sepulchremaster.SepulchreMasterConfig;
import com.ck8.sepulchremaster.floor.SepulchreFloor;
import com.ck8.sepulchremaster.model.FloorSplit;
import com.ck8.sepulchremaster.model.MistakeEvent;
import com.ck8.sepulchremaster.model.ObstacleType;
import com.ck8.sepulchremaster.model.RunRecord;
import com.ck8.sepulchremaster.model.SepulchreProfileData;
import com.ck8.sepulchremaster.persistence.SepulchreStorageService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.coords.WorldPoint;

/**
 * Tracks live Hallowed Sepulchre sessions, floor splits, Agility XP, personal bests,
 * and observable retrospective mistakes.
 */
@Singleton
public class SessionTrackerService
{
	private final SepulchreStorageService storageService;
	private final SepulchreMasterConfig config;

	@Getter
	private long sessionStartedMs = System.currentTimeMillis();
	@Getter
	private int sessionXpGained = 0;
	@Getter
	private int sessionRunsStarted = 0;
	@Getter
	private int sessionRunsCompleted = 0;

	@Getter
	private boolean runActive = false;
	private long currentRunStartMs = 0L;
	private int currentFloorNumber = 0;
	private long currentFloorStartMs = 0L;
	private int currentFloorXp = 0;
	private int currentFloorMistakes = 0;
	private int currentRunXp = 0;
	private int currentRunMarks = 0;
	private int currentRunCoffins = 0;
	private int highestFloorInRun = 0;
	private List<FloorSplit> activeSplits = new ArrayList<>();
	private List<MistakeEvent> activeMistakes = new ArrayList<>();

	@Getter
	private RunRecord lastFinishedRun;
	@Getter
	private long lastPbImprovementMs = 0L;

	@Inject
	public SessionTrackerService(SepulchreStorageService storageService, SepulchreMasterConfig config)
	{
		this.storageService = storageService;
		this.config = config;
	}

	public synchronized void onFloorChanged(SepulchreFloor previous, SepulchreFloor next, long nowMs)
	{
		if (next == null)
		{
			return;
		}
		if (next == SepulchreFloor.FLOOR_1 && (previous == null || previous == SepulchreFloor.LOBBY))
		{
			if (runActive)
			{
				finishRun(false, true, nowMs);
			}
			startNewRun(nowMs);
			return;
		}

		if (runActive && next.isActiveCourse())
		{
			if (currentFloorNumber > 0 && next.getNumber() != currentFloorNumber)
			{
				recordCurrentFloorSplit(nowMs);
				currentFloorNumber = next.getNumber();
				currentFloorStartMs = nowMs;
				currentFloorXp = 0;
				currentFloorMistakes = 0;
				highestFloorInRun = Math.max(highestFloorInRun, currentFloorNumber);
			}
		}
		else if (runActive && next == SepulchreFloor.LOBBY)
		{
			// Returned to lobby without Grand Coffin completion -> mark abandoned unless already completed
			finishRun(false, true, nowMs);
		}
	}

	public synchronized void onGrandCoffinCompleted(long nowMs)
	{
		if (runActive)
		{
			finishRun(true, false, nowMs);
		}
	}

	public synchronized void onAgilityXpGained(int deltaXp)
	{
		if (deltaXp <= 0)
		{
			return;
		}
		sessionXpGained += deltaXp;
		if (runActive)
		{
			currentRunXp += deltaXp;
			currentFloorXp += deltaXp;
		}
	}

	public synchronized void onMarksGained(int deltaMarks)
	{
		if (deltaMarks > 0 && runActive)
		{
			currentRunMarks += deltaMarks;
		}
	}

	public synchronized void onCoffinLooted()
	{
		if (runActive)
		{
			currentRunCoffins++;
		}
	}

	/**
	 * Records an observable player setback (damage/teleport/fail message).
	 * Unknown causes are always classified as {@link ObstacleType#INDETERMINATE}.
	 */
	public synchronized void recordMistake(
		int floorNumber,
		WorldPoint templatePoint,
		ObstacleType obstacleType,
		long estimatedTimeLostMs,
		String description,
		long nowMs)
	{
		if (!runActive || floorNumber < 1 || floorNumber > 5)
		{
			return;
		}
		MistakeEvent event = MistakeEvent.builder()
			.timestampMs(nowMs)
			.floorNumber(floorNumber)
			.regionId(templatePoint != null ? templatePoint.getRegionID() : 0)
			.regionX(templatePoint != null ? templatePoint.getRegionX() : 0)
			.regionY(templatePoint != null ? templatePoint.getRegionY() : 0)
			.obstacleType(obstacleType != null ? obstacleType : ObstacleType.INDETERMINATE)
			.estimatedTimeLostMs(Math.max(0L, estimatedTimeLostMs))
			.description(description != null ? description : "")
			.build();

		activeMistakes.add(event);
		currentFloorMistakes++;
	}

	public synchronized void resetSession(long nowMs)
	{
		sessionStartedMs = nowMs;
		sessionXpGained = 0;
		sessionRunsStarted = 0;
		sessionRunsCompleted = 0;
		runActive = false;
		activeSplits = new ArrayList<>();
		activeMistakes = new ArrayList<>();
	}

	public synchronized double getSessionXpPerHour(long nowMs)
	{
		long elapsedMs = Math.max(1_000L, nowMs - sessionStartedMs);
		return (sessionXpGained * 3_600_000.0) / elapsedMs;
	}

	public synchronized long getSessionElapsedMs(long nowMs)
	{
		return Math.max(0L, nowMs - sessionStartedMs);
	}

	public synchronized long getCurrentRunElapsedMs(long nowMs)
	{
		return runActive ? Math.max(0L, nowMs - currentRunStartMs) : 0L;
	}

	public synchronized long getCurrentFloorElapsedMs(long nowMs)
	{
		return (runActive && currentFloorStartMs > 0L) ? Math.max(0L, nowMs - currentFloorStartMs) : 0L;
	}

	public synchronized long getCurrentFloorPbMs()
	{
		if (currentFloorNumber < 1 || currentFloorNumber > 5)
		{
			return 0L;
		}
		return storageService.getActiveProfile().getFloorPersonalBestsMs().getOrDefault(currentFloorNumber, 0L);
	}

	private void startNewRun(long nowMs)
	{
		runActive = true;
		sessionRunsStarted++;
		currentRunStartMs = nowMs;
		currentFloorNumber = 1;
		currentFloorStartMs = nowMs;
		currentFloorXp = 0;
		currentFloorMistakes = 0;
		currentRunXp = 0;
		currentRunMarks = 0;
		currentRunCoffins = 0;
		highestFloorInRun = 1;
		activeSplits = new ArrayList<>();
		activeMistakes = new ArrayList<>();
		lastPbImprovementMs = 0L;
	}

	private void recordCurrentFloorSplit(long nowMs)
	{
		if (currentFloorNumber < 1 || currentFloorNumber > 5 || currentFloorStartMs <= 0L)
		{
			return;
		}
		long duration = Math.max(0L, nowMs - currentFloorStartMs);
		activeSplits.add(FloorSplit.builder()
			.floorNumber(currentFloorNumber)
			.durationMs(duration)
			.mistakesCount(currentFloorMistakes)
			.xpGained(currentFloorXp)
			.build());

		SepulchreProfileData profile = storageService.getActiveProfile();
		Map<Integer, Long> pbs = profile.getFloorPersonalBestsMs();
		Long prevPb = pbs.get(currentFloorNumber);
		if (duration > 1_000L && (prevPb == null || duration < prevPb))
		{
			pbs.put(currentFloorNumber, duration);
		}
	}

	private void finishRun(boolean completed, boolean abandoned, long nowMs)
	{
		if (!runActive)
		{
			return;
		}
		recordCurrentFloorSplit(nowMs);
		long totalDuration = Math.max(0L, nowMs - currentRunStartMs);

		RunRecord record = RunRecord.builder()
			.id(UUID.randomUUID().toString())
			.startedAtMs(currentRunStartMs)
			.endedAtMs(nowMs)
			.completed(completed)
			.abandoned(abandoned)
			.highestFloorReached(highestFloorInRun)
			.totalDurationMs(totalDuration)
			.xpGained(currentRunXp)
			.marksGained(currentRunMarks)
			.coffinsLooted(currentRunCoffins)
			.floorSplits(new ArrayList<>(activeSplits))
			.mistakes(new ArrayList<>(activeMistakes))
			.build();

		SepulchreProfileData profile = storageService.getActiveProfile();
		if (completed)
		{
			sessionRunsCompleted++;
			long prevBest = profile.getFullRunPersonalBestMs();
			if (totalDuration > 5_000L && (prevBest <= 0L || totalDuration < prevBest))
			{
				lastPbImprovementMs = prevBest > 0L ? (prevBest - totalDuration) : 0L;
				profile.setFullRunPersonalBestMs(totalDuration);
			}
		}

		List<RunRecord> history = profile.getRunHistory();
		history.add(0, record);
		int maxHistory = Math.max(25, config.maxRunHistory());
		while (history.size() > maxHistory)
		{
			history.remove(history.size() - 1);
		}

		lastFinishedRun = record;
		runActive = false;
		storageService.saveActiveProfile();
	}
}
