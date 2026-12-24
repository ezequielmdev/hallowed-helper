package com.ck8.sepulchremaster.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LootRecord
{
	private long timestampMs;
	private int itemId;
	private String itemName;
	private int quantity;
	private long estimatedUnitGeValue;
	private String ironmanUtilityNote;

	public long getTotalEstimatedGeValue()
	{
		return (long) quantity * Math.max(0L, estimatedUnitGeValue);
	}
}
