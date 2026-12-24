package com.ck8.sepulchremaster.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Retrospective record of an observable player setback (damage, teleport, or stall).
 * Never predicts future trap states.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MistakeEvent
{
	private long timestampMs;
	private int floorNumber;
	private int regionId;
	private int regionX;
	private int regionY;
	@Builder.Default
	private ObstacleType obstacleType = ObstacleType.INDETERMINATE;
	private long estimatedTimeLostMs;
	private String description;
}
