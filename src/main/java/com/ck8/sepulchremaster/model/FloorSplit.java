package com.ck8.sepulchremaster.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FloorSplit
{
	private int floorNumber;
	private long durationMs;
	private int mistakesCount;
	private int xpGained;
}
