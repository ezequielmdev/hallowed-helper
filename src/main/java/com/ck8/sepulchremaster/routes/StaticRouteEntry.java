package com.ck8.sepulchremaster.routes;

import java.util.List;
import lombok.Builder;
import lombok.Value;

/**
 * Static educational route entry displayed strictly inside the sidebar panel.
 * Never acts as a dynamic in-game path solver.
 */
@Value
@Builder
public class StaticRouteEntry
{
	String id;
	int floorNumber;
	String variantName;
	RouteFocus focus;
	SkillTier tier;
	int estimatedTileDistance;
	String requirements;
	List<String> numberedWaypoints;
	String obstacleExplanation;
	String beginnerTip;
	String intermediateTip;
	String advancedTip;
}
