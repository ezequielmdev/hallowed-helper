package com.ck8.sepulchremaster.floor;

import java.util.Set;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;

/**
 * Detects which Hallowed Sepulchre floor (or Lobby) the player currently occupies
 * using instanced template coordinates via {@link WorldPoint#fromLocalInstance}.
 */
@Singleton
public class FloorDetectionService
{
	public static final int LOBBY_REGION = 9565;

	private static final Set<Integer> FLOOR_1_REGIONS = Set.of(8797, 9053, 9054, 9309);
	private static final Set<Integer> FLOOR_2_REGIONS = Set.of(9821, 10077, 10076);
	private static final Set<Integer> FLOOR_3_REGIONS = Set.of(9563, 9819, 9562, 9818);
	private static final Set<Integer> FLOOR_4_REGIONS = Set.of(10074, 10075, 9817, 9561);
	private static final Set<Integer> FLOOR_5_REGIONS = Set.of(9052, 9051, 8796, 8795, 9050);

	@Getter
	private SepulchreFloor currentFloor = SepulchreFloor.LOBBY;

	@Getter
	private boolean inSepulchreArea = false;

	@Getter
	private int lastRegionId = -1;

	/**
	 * Resolves the template WorldPoint for the player (works in both instanced and non-instanced areas).
	 */
	public WorldPoint resolveTemplateWorldPoint(Client client)
	{
		if (client == null)
		{
			return null;
		}
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}
		LocalPoint lp = player.getLocalLocation();
		if (lp == null)
		{
			return player.getWorldLocation();
		}
		if (client.isInInstancedRegion())
		{
			return WorldPoint.fromLocalInstance(client, lp);
		}
		return player.getWorldLocation();
	}

	/**
	 * Updates floor state from the live RuneLite client.
	 *
	 * @return true if the detected floor changed since the previous check
	 */
	public boolean updateFromClient(Client client)
	{
		WorldPoint wp = resolveTemplateWorldPoint(client);
		if (wp == null)
		{
			return setState(SepulchreFloor.LOBBY, false, -1);
		}
		int regionId = wp.getRegionID();
		int plane = wp.getPlane();
		SepulchreFloor detected = detectFloorFromRegion(regionId, plane);
		boolean inside = regionId == LOBBY_REGION || detected.isActiveCourse();
		return setState(detected, inside, regionId);
	}

	/**
	 * Pure deterministic mapping from template region ID + plane to SepulchreFloor.
	 */
	public SepulchreFloor detectFloorFromRegion(int regionId, int plane)
	{
		if (regionId == LOBBY_REGION)
		{
			return SepulchreFloor.LOBBY;
		}
		if (regionId == 9052 && plane == 2)
		{
			return SepulchreFloor.FLOOR_1;
		}
		if (FLOOR_1_REGIONS.contains(regionId))
		{
			return SepulchreFloor.FLOOR_1;
		}
		if (FLOOR_2_REGIONS.contains(regionId))
		{
			return SepulchreFloor.FLOOR_2;
		}
		if (FLOOR_3_REGIONS.contains(regionId))
		{
			return SepulchreFloor.FLOOR_3;
		}
		if (FLOOR_4_REGIONS.contains(regionId))
		{
			return SepulchreFloor.FLOOR_4;
		}
		if (FLOOR_5_REGIONS.contains(regionId))
		{
			return SepulchreFloor.FLOOR_5;
		}
		// Fallback for edge template chunks inside Sepulchre instance planes
		if (regionId >= 8794 && regionId <= 10078 && (regionId & 0xFF) >= 90 && (regionId & 0xFF) <= 100)
		{
			if (plane == 0)
			{
				return SepulchreFloor.FLOOR_5;
			}
			if (plane == 1)
			{
				return SepulchreFloor.FLOOR_3;
			}
		}
		return SepulchreFloor.LOBBY;
	}

	public boolean isSepulchreRegion(int regionId)
	{
		return regionId == LOBBY_REGION
			|| FLOOR_1_REGIONS.contains(regionId)
			|| FLOOR_2_REGIONS.contains(regionId)
			|| FLOOR_3_REGIONS.contains(regionId)
			|| FLOOR_4_REGIONS.contains(regionId)
			|| FLOOR_5_REGIONS.contains(regionId);
	}

	public void reset()
	{
		currentFloor = SepulchreFloor.LOBBY;
		inSepulchreArea = false;
		lastRegionId = -1;
	}

	private boolean setState(SepulchreFloor floor, boolean inside, int regionId)
	{
		boolean changed = this.currentFloor != floor || this.inSepulchreArea != inside;
		this.currentFloor = floor;
		this.inSepulchreArea = inside;
		this.lastRegionId = regionId;
		return changed;
	}
}
