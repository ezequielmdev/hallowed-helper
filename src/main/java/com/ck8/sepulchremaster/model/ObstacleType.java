package com.ck8.sepulchremaster.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ObstacleType
{
	WIZARD_STATUE("Wizard Statue Flame"),
	CROSSBOW_BOLT("Crossbowman Bolt"),
	KNIGHT_SWORD("Knight Sword"),
	TELEPORTER_TILE("Teleporter Tile"),
	LIGHTNING_BOLT("Lightning Trap"),
	COFFIN_SKILL_CHECK("Coffin Obstacle"),
	INDETERMINATE("Indeterminate");

	private final String displayName;
}
