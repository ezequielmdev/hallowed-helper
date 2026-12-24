package com.ck8.sepulchremaster.progression;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProgressionSnapshot
{
	int currentLevel;
	int currentXp;
	int targetLevel;
	int targetXp;
	int xpRemaining;
	double effectiveXpPerHour;
	double estimatedHoursRemaining;
	int highestUnlockedFloor;
	Integer nextFloorUnlock;
	Integer nextFloorUnlockLevel;
	List<RewardGoal> rewardGoals;

	@Value
	@Builder
	public static class RewardGoal
	{
		String name;
		int marksCost;
		String ironmanNote;
		boolean affordable;
	}
}
