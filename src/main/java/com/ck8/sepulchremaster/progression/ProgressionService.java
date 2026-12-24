package com.ck8.sepulchremaster.progression;

import com.ck8.sepulchremaster.floor.SepulchreFloor;
import java.util.List;
import javax.inject.Singleton;
import net.runelite.api.Experience;

/**
 * Computes personalized Agility progression from level 52 to 99 using
 * the player's historical Sepulchre XP/hr (with realistic floor-based fallbacks).
 */
@Singleton
public class ProgressionService
{
	public ProgressionSnapshot buildSnapshot(
		int currentAgilityLevel,
		int currentAgilityXp,
		int targetLevel,
		double historicalXpPerHour,
		int currentMarks)
	{
		int clampedLevel = Math.max(1, Math.min(99, currentAgilityLevel));
		int clampedTarget = Math.max(Math.max(52, clampedLevel), Math.min(99, targetLevel));
		int targetXp = Experience.getXpForLevel(clampedTarget);
		int xpRemaining = Math.max(0, targetXp - Math.max(0, currentAgilityXp));

		int highestUnlocked = 0;
		Integer nextFloor = null;
		Integer nextFloorLevel = null;

		for (SepulchreFloor f : new SepulchreFloor[]{
			SepulchreFloor.FLOOR_1, SepulchreFloor.FLOOR_2, SepulchreFloor.FLOOR_3,
			SepulchreFloor.FLOOR_4, SepulchreFloor.FLOOR_5
		})
		{
			if (clampedLevel >= f.getAgilityLevelRequired())
			{
				highestUnlocked = f.getNumber();
			}
			else if (nextFloor == null)
			{
				nextFloor = f.getNumber();
				nextFloorLevel = f.getAgilityLevelRequired();
			}
		}

		double effectiveXpHr = historicalXpPerHour >= 10_000.0
			? historicalXpPerHour
			: fallbackXpPerHour(highestUnlocked);
		double hoursRemaining = effectiveXpHr > 0 ? xpRemaining / effectiveXpHr : 0.0;

		List<ProgressionSnapshot.RewardGoal> goals = List.of(
			ProgressionSnapshot.RewardGoal.builder()
				.name("Hallowed Ring")
				.marksCost(250)
				.ironmanNote("Priority #1: prevents trap damage & stun while learning.")
				.affordable(currentMarks >= 250)
				.build(),
			ProgressionSnapshot.RewardGoal.builder()
				.name("Hallowed Grapple")
				.marksCost(100)
				.ironmanNote("Priority #2: 100% success on grapple coffins.")
				.affordable(currentMarks >= 100)
				.build(),
			ProgressionSnapshot.RewardGoal.builder()
				.name("Hallowed Symbol")
				.marksCost(100)
				.ironmanNote("Priority #3: faster braziers + poison protection.")
				.affordable(currentMarks >= 100)
				.build(),
			ProgressionSnapshot.RewardGoal.builder()
				.name("Hallowed Focus")
				.marksCost(100)
				.ironmanNote("Priority #4: faster magic portal coffins.")
				.affordable(currentMarks >= 100)
				.build(),
			ProgressionSnapshot.RewardGoal.builder()
				.name("Hallowed Hammer")
				.marksCost(100)
				.ironmanNote("Priority #5: equippable hammer saves 1 inventory slot.")
				.affordable(currentMarks >= 100)
				.build(),
			ProgressionSnapshot.RewardGoal.builder()
				.name("Dark Graceful (6x)")
				.marksCost(1800)
				.ironmanNote("Cosmetic milestone: 300 marks per piece.")
				.affordable(currentMarks >= 1800)
				.build(),
			ProgressionSnapshot.RewardGoal.builder()
				.name("Dark Acorn (Pet)")
				.marksCost(3000)
				.ironmanNote("Prestige cosmetic for Giant Squirrel pet.")
				.affordable(currentMarks >= 3000)
				.build()
		);

		return ProgressionSnapshot.builder()
			.currentLevel(clampedLevel)
			.currentXp(currentAgilityXp)
			.targetLevel(clampedTarget)
			.targetXp(targetXp)
			.xpRemaining(xpRemaining)
			.effectiveXpPerHour(effectiveXpHr)
			.estimatedHoursRemaining(hoursRemaining)
			.highestUnlockedFloor(highestUnlocked)
			.nextFloorUnlock(nextFloor)
			.nextFloorUnlockLevel(nextFloorLevel)
			.rewardGoals(goals)
			.build();
	}

	public static double fallbackXpPerHour(int highestFloor)
	{
		switch (highestFloor)
		{
			case 5:
				return 88_000.0;
			case 4:
				return 68_000.0;
			case 3:
				return 58_000.0;
			case 2:
				return 48_000.0;
			default:
				return 38_000.0;
		}
	}
}
