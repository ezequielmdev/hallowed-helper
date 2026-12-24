package com.ck8.sepulchremaster.tiles;

import com.ck8.sepulchremaster.SepulchreMasterConfig;
import com.ck8.sepulchremaster.floor.FloorDetectionService;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Renders strictly compliant visual highlights inside the Hallowed Sepulchre:
 * - Player True Tile + Click Destination Tile
 * - Active moving Crossbow Bolts (9672-9674) and Knight Swords (9669-9671)
 *   queried directly from live worldView.npcs() and filtered to valid floor tiles
 *   (eliminates ghost/void boxes outside corridors).
 * - Optional visible Coffins, Grand Hallowed Coffin, and Stairs.
 */
@Singleton
public class MovingObstacleOverlay extends Overlay
{
	public static final Set<Integer> ARROW_NPC_IDS = Set.of(9672, 9673, 9674);
	public static final Set<Integer> SWORD_NPC_IDS = Set.of(9669, 9670, 9671);
	private static final int MAX_HAZARD_RENDER_DISTANCE = 24;

	private final Client client;
	private final SepulchreMasterConfig config;
	private final FloorDetectionService floorDetectionService;
	private final Set<GameObject> visibleObjectives = Collections.newSetFromMap(new ConcurrentHashMap<>());

	@Inject
	public MovingObstacleOverlay(
		Client client,
		SepulchreMasterConfig config,
		FloorDetectionService floorDetectionService)
	{
		this.client = client;
		this.config = config;
		this.floorDetectionService = floorDetectionService;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	public static boolean isArrowNpc(int npcId)
	{
		return ARROW_NPC_IDS.contains(npcId);
	}

	public static boolean isSwordNpc(int npcId)
	{
		return SWORD_NPC_IDS.contains(npcId);
	}

	public static boolean isObjectiveName(String name)
	{
		if (name == null || name.isBlank())
		{
			return false;
		}
		String lower = name.trim().toLowerCase();
		return lower.equals("coffin")
			|| lower.equals("grand hallowed coffin")
			|| lower.equals("stairs")
			|| lower.equals("magical obelisk");
	}

	public void onGameObjectSpawned(GameObject obj)
	{
		if (obj == null || !floorDetectionService.isInSepulchreArea())
		{
			return;
		}
		ObjectComposition def = client.getObjectDefinition(obj.getId());
		if (def != null && isObjectiveName(def.getName()))
		{
			visibleObjectives.add(obj);
		}
	}

	public void onGameObjectDespawned(GameObject obj)
	{
		if (obj != null)
		{
			visibleObjectives.remove(obj);
		}
	}

	public void clear()
	{
		visibleObjectives.clear();
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!floorDetectionService.isInSepulchreArea())
		{
			return null;
		}

		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return null;
		}

		Player player = client.getLocalPlayer();
		WorldPoint playerWp = player != null ? player.getWorldLocation() : null;
		int fillAlpha = (int) Math.round((Math.max(0, Math.min(100, config.hazardFillOpacity())) / 100.0) * 255.0);
		BasicStroke hazardStroke = new BasicStroke(Math.max(1, Math.min(4, config.hazardBorderWidth())));

		// 1. Player True Tile
		if (config.highlightPlayerTrueTile() && playerWp != null && playerWp.getPlane() == worldView.getPlane())
		{
			LocalPoint plp = LocalPoint.fromWorld(worldView, playerWp);
			if (plp != null)
			{
				Polygon poly = Perspective.getCanvasTilePoly(client, plp);
				if (poly != null)
				{
					Color border = config.playerTrueTileColor();
					Color fill = new Color(border.getRed(), border.getGreen(), border.getBlue(), 0);
					OverlayUtil.renderPolygon(graphics, poly, border, fill, new BasicStroke(2.0f));
				}
			}
		}

		// 1b. Click Destination Tile
		if (config.highlightDestinationTile())
		{
			LocalPoint dest = client.getLocalDestinationLocation();
			if (dest != null)
			{
				Polygon destPoly = Perspective.getCanvasTilePoly(client, dest);
				if (destPoly != null)
				{
					Color destBorder = new Color(220, 220, 220, 150);
					Color destFill = new Color(255, 255, 255, 18);
					OverlayUtil.renderPolygon(graphics, destPoly, destBorder, destFill, new BasicStroke(1.2f));
				}
			}
		}

		// 2. Live Active Moving Bolts & Knight Swords (never stale, filtered to real floor tiles)
		if (config.highlightArrows() || config.highlightSwords())
		{
			Color arrowBorder = config.arrowColor();
			Color arrowFill = new Color(arrowBorder.getRed(), arrowBorder.getGreen(), arrowBorder.getBlue(), fillAlpha);
			Color swordBorder = config.swordColor();
			Color swordFill = new Color(swordBorder.getRed(), swordBorder.getGreen(), swordBorder.getBlue(), fillAlpha);

			for (NPC npc : worldView.npcs())
			{
				if (npc == null || npc.isDead())
				{
					continue;
				}
				int id = npc.getId();
				boolean arrow = config.highlightArrows() && isArrowNpc(id);
				boolean sword = config.highlightSwords() && isSwordNpc(id);
				if (!arrow && !sword)
				{
					continue;
				}
				WorldPoint wp = npc.getWorldLocation();
				if (wp == null || wp.getPlane() != worldView.getPlane())
				{
					continue;
				}
				if (playerWp != null && wp.distanceTo(playerWp) > MAX_HAZARD_RENDER_DISTANCE)
				{
					continue;
				}
				renderValidatedNpcTrueTile(
					graphics,
					worldView,
					npc,
					wp,
					arrow ? arrowBorder : swordBorder,
					arrow ? arrowFill : swordFill,
					hazardStroke
				);
			}
		}

		// 3. Optional Visible Coffins & Stairs
		if (config.highlightCoffinsAndStairs() && !visibleObjectives.isEmpty())
		{
			Color border = config.objectiveColor();
			Color fill = new Color(border.getRed(), border.getGreen(), border.getBlue(), Math.max(10, fillAlpha / 2));
			for (GameObject obj : visibleObjectives)
			{
				if (obj.getPlane() != worldView.getPlane())
				{
					continue;
				}
				Shape hull = obj.getConvexHull();
				if (hull != null)
				{
					OverlayUtil.renderPolygon(graphics, hull, border, fill, new BasicStroke(1.5f));
				}
			}
		}

		return null;
	}

	private void renderValidatedNpcTrueTile(
		Graphics2D graphics,
		WorldView worldView,
		NPC npc,
		WorldPoint wp,
		Color border,
		Color fill,
		BasicStroke stroke)
	{
		LocalPoint worldLp = LocalPoint.fromWorld(worldView, wp);
		if (worldLp == null)
		{
			return;
		}
		// Skip NPCs parked in black void outside actual corridor floor tiles
		if (!hasVisibleFloorTile(worldView, worldLp))
		{
			return;
		}

		int size = 1;
		NPCComposition comp = npc.getTransformedComposition();
		if (comp != null && comp.getSize() > 0)
		{
			size = comp.getSize();
		}

		LocalPoint center;
		if (config.smoothObstacleMovement() && npc.getLocalLocation() != null)
		{
			// Smooth 60 FPS interpolated position (already centered by RuneLite)
			center = npc.getLocalLocation();
		}
		else
		{
			// Discrete server tick True Tile
			center = size > 1
				? new LocalPoint(
					worldLp.getX() + (size - 1) * Perspective.LOCAL_TILE_SIZE / 2,
					worldLp.getY() + (size - 1) * Perspective.LOCAL_TILE_SIZE / 2,
					worldView
				)
				: worldLp;
		}

		Polygon poly = Perspective.getCanvasTileAreaPoly(client, center, size);
		if (poly != null)
		{
			OverlayUtil.renderPolygon(graphics, poly, border, fill, stroke);
		}
	}

	private boolean hasVisibleFloorTile(WorldView worldView, LocalPoint lp)
	{
		Scene scene = worldView.getScene();
		if (scene == null)
		{
			return false;
		}
		int plane = worldView.getPlane();
		int sx = lp.getSceneX();
		int sy = lp.getSceneY();
		if (plane < 0 || plane >= Constants.MAX_Z || sx < 0 || sx >= Constants.SCENE_SIZE || sy < 0 || sy >= Constants.SCENE_SIZE)
		{
			return false;
		}
		Tile[][][] tiles = scene.getTiles();
		if (tiles == null || tiles[plane] == null || tiles[plane][sx] == null)
		{
			return false;
		}
		Tile tile = tiles[plane][sx][sy];
		return tile != null && (tile.getSceneTilePaint() != null || tile.getSceneTileModel() != null);
	}
}
