package com.ck8.sepulchremaster.guide;

import com.ck8.sepulchremaster.floor.SepulchreFloor;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FloorGuideData
{
	SepulchreFloor floor;
	int levelRequirement;
	String summary;
	List<String> phaseWalkthrough;
	List<String> layoutVariants;
	List<String> obstacles;
	List<String> coffinLocations;
	List<String> educationalStrategies;
	List<String> recommendedGear;
	List<String> commonMistakes;
}
