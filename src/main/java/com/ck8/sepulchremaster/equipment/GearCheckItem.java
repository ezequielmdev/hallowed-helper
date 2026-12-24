package com.ck8.sepulchremaster.equipment;

import java.util.Set;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class GearCheckItem
{
	String name;
	String group;
	Set<Integer> itemIds;
	String purpose;
	String ironmanPriority;
	boolean detected;
}
