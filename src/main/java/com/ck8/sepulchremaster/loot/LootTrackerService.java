package com.ck8.sepulchremaster.loot;

import com.ck8.sepulchremaster.model.LootRecord;
import com.ck8.sepulchremaster.model.SepulchreProfileData;
import com.ck8.sepulchremaster.persistence.SepulchreStorageService;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.ItemID;

/**
 * Tracks actual received Hallowed Sepulchre rewards (marks, tokens, coffins, uniques, and loot drops).
 * Clearly separates estimated GE values from real received quantities and supports Ironman utility mode.
 */
@Singleton
public class LootTrackerService
{
	public static final String UNIQUE_RING_OF_ENDURANCE = "Ring of endurance";
	public static final String UNIQUE_STRANGE_OLD_LOCKPICK = "Strange old lockpick";
	public static final String UNIQUE_MYSTERIOUS_PAGE = "Mysterious page";

	private static final int MAX_LOOT_LOG = 150;

	private final SepulchreStorageService storageService;

	@Inject
	public LootTrackerService(SepulchreStorageService storageService)
	{
		this.storageService = storageService;
	}

	public synchronized void recordItemLoot(int itemId, String itemName, int quantity, long estimatedUnitGePrice)
	{
		if (quantity <= 0)
		{
			return;
		}
		SepulchreProfileData profile = storageService.getActiveProfile();

		if (itemId == ItemID.HALLOWED_MARK)
		{
			profile.setTotalMarks(profile.getTotalMarks() + quantity);
		}
		else if (itemId == ItemID.HALLOWED_TOKEN)
		{
			profile.setTotalTokens(profile.getTotalTokens() + quantity);
		}
		else if (itemId == ItemID.RING_OF_ENDURANCE_UNCHARGED || itemId == ItemID.RING_OF_ENDURANCE)
		{
			profile.getUniqueCounts().merge(UNIQUE_RING_OF_ENDURANCE, quantity, Integer::sum);
		}
		else if (itemId == ItemID.STRANGE_OLD_LOCKPICK || itemId == ItemID.STRANGE_OLD_LOCKPICK_FULL)
		{
			profile.getUniqueCounts().merge(UNIQUE_STRANGE_OLD_LOCKPICK, quantity, Integer::sum);
		}
		else if (itemName != null && itemName.toLowerCase().contains("mysterious page"))
		{
			profile.getUniqueCounts().merge(UNIQUE_MYSTERIOUS_PAGE, quantity, Integer::sum);
		}

		LootRecord record = LootRecord.builder()
			.timestampMs(System.currentTimeMillis())
			.itemId(itemId)
			.itemName(itemName != null ? itemName : ("Item #" + itemId))
			.quantity(quantity)
			.estimatedUnitGeValue(Math.max(0L, estimatedUnitGePrice))
			.ironmanUtilityNote(resolveIronmanNote(itemId, itemName))
			.build();

		List<LootRecord> log = profile.getLootHistory();
		log.add(0, record);
		while (log.size() > MAX_LOOT_LOG)
		{
			log.remove(log.size() - 1);
		}

		storageService.saveActiveProfile();
	}

	public synchronized void recordCoffinOpened(boolean grandCoffin)
	{
		SepulchreProfileData profile = storageService.getActiveProfile();
		if (grandCoffin)
		{
			profile.setTotalGrandCoffins(profile.getTotalGrandCoffins() + 1);
		}
		else
		{
			profile.setTotalCoffins(profile.getTotalCoffins() + 1);
		}
		storageService.saveActiveProfile();
	}

	public synchronized long getTotalEstimatedGeValue()
	{
		long sum = 0L;
		for (LootRecord r : storageService.getActiveProfile().getLootHistory())
		{
			sum += r.getTotalEstimatedGeValue();
		}
		return sum;
	}

	public synchronized double getEstimatedGpPerHour(long sessionElapsedMs)
	{
		long elapsed = Math.max(60_000L, sessionElapsedMs);
		return (getTotalEstimatedGeValue() * 3_600_000.0) / elapsed;
	}

	/**
	 * Cumulative probability (%) of receiving at least 1 Ring of Endurance (1/200 per Grand Coffin).
	 */
	public static double computeRingOfEnduranceChancePercent(int grandCoffinsOpened)
	{
		if (grandCoffinsOpened <= 0)
		{
			return 0.0;
		}
		return (1.0 - Math.pow(199.0 / 200.0, grandCoffinsOpened)) * 100.0;
	}

	public synchronized double getAverageMarksPerRun()
	{
		SepulchreProfileData profile = storageService.getActiveProfile();
		int runsWithMarks = 0;
		int marksSum = 0;
		for (com.ck8.sepulchremaster.model.RunRecord r : profile.getRunHistory())
		{
			if (r.getMarksGained() > 0)
			{
				runsWithMarks++;
				marksSum += r.getMarksGained();
			}
		}
		if (runsWithMarks > 0)
		{
			return (double) marksSum / runsWithMarks;
		}
		return 28.0; // Realistic F4-F5 average fallback
	}

	public synchronized int estimateRunsRemainingForMarks(int targetMarksCost)
	{
		int current = storageService.getActiveProfile().getTotalMarks();
		int missing = Math.max(0, targetMarksCost - current);
		if (missing == 0)
		{
			return 0;
		}
		double avg = Math.max(1.0, getAverageMarksPerRun());
		return (int) Math.ceil(missing / avg);
	}

	public static String resolveIronmanNote(int itemId, String itemName)
	{
		if (itemId == ItemID.HALLOWED_MARK)
		{
			return "Shop currency: Hallowed tools -> Dark Graceful -> Hallowed Sacks";
		}
		if (itemId == ItemID.RING_OF_ENDURANCE_UNCHARGED || itemId == ItemID.RING_OF_ENDURANCE)
		{
			return "BiS endgame stamina ring for raids, skilling, and bossing";
		}
		if (itemId == ItemID.STRANGE_OLD_LOCKPICK || itemId == ItemID.STRANGE_OLD_LOCKPICK_FULL)
		{
			return "Huge Barrows & Sepulchre coffin speed upgrade";
		}
		if (itemId == ItemID.HALLOWED_TOKEN)
		{
			return "Grants +1 minute in Sepulchre for learning Floor 4-5";
		}
		String lower = itemName != null ? itemName.toLowerCase() : "";
		if (lower.contains("ranarr") || lower.contains("prayer potion"))
		{
			return "High-value Herblore / Prayer sustain for Ironman";
		}
		if (lower.contains("rune") || lower.contains("blood") || lower.contains("soul") || lower.contains("law"))
		{
			return "Core Magic & teleport rune supply";
		}
		if (lower.contains("sanfew"))
		{
			return "Rare Nightmare / Raids utility potion";
		}
		return "Useful skilling / alchable progression drop";
	}
}
