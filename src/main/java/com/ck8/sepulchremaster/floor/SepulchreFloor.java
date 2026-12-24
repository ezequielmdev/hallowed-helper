package com.ck8.sepulchremaster.floor;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SepulchreFloor
{
	LOBBY(0, 52, "Lobby", 0, "/com/ck8/sepulchremaster/maps/floor1_map.png"),
	FLOOR_1(1, 52, "Floor 1 — Entry Crypts", 120, "/com/ck8/sepulchremaster/maps/floor1_map.png"),
	FLOOR_2(2, 62, "Floor 2 — Sunken Chambers", 120, "/com/ck8/sepulchremaster/maps/floor2_map.png"),
	FLOOR_3(3, 72, "Floor 3 — Dark Galleries", 120, "/com/ck8/sepulchremaster/maps/floor3_map.png"),
	FLOOR_4(4, 82, "Floor 4 — Shadow Halls", 120, "/com/ck8/sepulchremaster/maps/floor4_map.png"),
	FLOOR_5(5, 92, "Floor 5 — Grand Vault", 120, "/com/ck8/sepulchremaster/maps/floor5_map.png");

	private final int number;
	private final int agilityLevelRequired;
	private final String displayName;
	private final int baseTimerSeconds;
	private final String staticMapResource;

	public boolean isActiveCourse()
	{
		return number >= 1 && number <= 5;
	}

	public static SepulchreFloor fromNumber(int number)
	{
		for (SepulchreFloor f : values())
		{
			if (f.number == number)
			{
				return f;
			}
		}
		return LOBBY;
	}
}
