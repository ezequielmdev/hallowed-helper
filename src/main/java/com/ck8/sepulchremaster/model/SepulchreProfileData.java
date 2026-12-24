package com.ck8.sepulchremaster.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SepulchreProfileData
{
	public static final int SCHEMA_VERSION = 1;

	@Builder.Default
	private int schemaVersion = SCHEMA_VERSION;
	private String profileKey;
	private String characterName;
	private long lastUpdatedMs;

	@Builder.Default
	private List<ManualTileMarker> manualTiles = new ArrayList<>();
	@Builder.Default
	private List<RunRecord> runHistory = new ArrayList<>();
	@Builder.Default
	private Map<Integer, Long> floorPersonalBestsMs = new HashMap<>();
	private long fullRunPersonalBestMs;

	private int totalMarks;
	private int totalTokens;
	private int totalCoffins;
	private int totalGrandCoffins;
	@Builder.Default
	private Map<String, Integer> uniqueCounts = new HashMap<>();
	@Builder.Default
	private List<LootRecord> lootHistory = new ArrayList<>();

	public static SepulchreProfileData createEmpty(String profileKey, String characterName)
	{
		return SepulchreProfileData.builder()
			.schemaVersion(SCHEMA_VERSION)
			.profileKey(profileKey)
			.characterName(characterName)
			.lastUpdatedMs(System.currentTimeMillis())
			.build();
	}
}
