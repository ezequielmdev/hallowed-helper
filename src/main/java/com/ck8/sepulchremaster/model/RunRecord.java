package com.ck8.sepulchremaster.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunRecord
{
	@Builder.Default
	private String id = UUID.randomUUID().toString();
	private long startedAtMs;
	private long endedAtMs;
	private boolean completed;
	private boolean abandoned;
	private int highestFloorReached;
	private long totalDurationMs;
	private int xpGained;
	private int marksGained;
	private int coffinsLooted;
	@Builder.Default
	private List<FloorSplit> floorSplits = new ArrayList<>();
	@Builder.Default
	private List<MistakeEvent> mistakes = new ArrayList<>();
}
