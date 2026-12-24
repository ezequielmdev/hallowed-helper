package com.ck8.sepulchremaster.persistence;

import com.ck8.sepulchremaster.floor.FloorDetectionService;
import com.ck8.sepulchremaster.floor.SepulchreFloor;
import com.ck8.sepulchremaster.model.ManualTileMarker;
import com.ck8.sepulchremaster.model.SepulchreProfileData;
import com.ck8.sepulchremaster.model.TileCategory;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.util.Filepath;

/**
 * Local JSON persistence using RuneLite's sandboxed {@link Filepath} API exclusively.
 * Zero usage of java.io.File; uses injected Gson and atomic temp-file writes with .bak fallback.
 */
@Slf4j
@Singleton
public class SepulchreStorageService
{
	private final Gson gson;
	private Filepath storageDir;
	private volatile SepulchreProfileData activeProfile;

	@Inject
	public SepulchreStorageService(Gson baseGson)
	{
		this.gson = baseGson.newBuilder().setPrettyPrinting().create();
		this.activeProfile = SepulchreProfileData.createEmpty("offline_default", "Offline");
	}

	public synchronized void setStorageDir(Filepath storageDir)
	{
		this.storageDir = storageDir;
	}

	public synchronized SepulchreProfileData getActiveProfile()
	{
		if (activeProfile == null)
		{
			activeProfile = SepulchreProfileData.createEmpty("offline_default", "Offline");
		}
		return activeProfile;
	}

	public synchronized SepulchreProfileData loadProfile(String profileKey, String characterName)
	{
		String safeKey = sanitizeKey(profileKey);
		SepulchreProfileData loaded = null;

		if (storageDir != null)
		{
			Filepath primary = storageDir.joinSegment(safeKey + ".json");
			Filepath backup = storageDir.joinSegment(safeKey + ".json.bak");
			loaded = readProfileSafe(primary);
			if (loaded == null && backup.exists())
			{
				log.warn("Primary Sepulchre Master profile '{}' failed to load; recovering from backup.", safeKey);
				loaded = readProfileSafe(backup);
			}
		}

		if (loaded == null)
		{
			loaded = SepulchreProfileData.createEmpty(safeKey, characterName != null ? characterName : "Offline");
		}
		else
		{
			loaded.setProfileKey(safeKey);
			if (characterName != null && !characterName.isBlank())
			{
				loaded.setCharacterName(characterName);
			}
			ensureCollections(loaded);
		}

		this.activeProfile = loaded;
		return loaded;
	}

	public synchronized void saveActiveProfile()
	{
		if (activeProfile == null || storageDir == null)
		{
			return;
		}
		String safeKey = sanitizeKey(activeProfile.getProfileKey());
		try
		{
			storageDir.createDirectories();
			Filepath target = storageDir.joinSegment(safeKey + ".json");
			Filepath backup = storageDir.joinSegment(safeKey + ".json.bak");
			Filepath temp = storageDir.joinSegment(safeKey + ".json.tmp");

			activeProfile.setLastUpdatedMs(System.currentTimeMillis());
			String json = gson.toJson(activeProfile);

			if (target.exists())
			{
				target.copyTo(backup, StandardCopyOption.REPLACE_EXISTING);
			}
			temp.write(json);
			try
			{
				temp.moveTo(target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			}
			catch (AtomicMoveNotSupportedException ex)
			{
				temp.moveTo(target, StandardCopyOption.REPLACE_EXISTING);
			}
		}
		catch (IOException ex)
		{
			log.error("Failed to save Sepulchre Master profile '{}'", safeKey, ex);
		}
	}

	public synchronized void exportTiles(List<ManualTileMarker> markers, Filepath destination) throws IOException
	{
		if (destination == null)
		{
			return;
		}
		if (!destination.isRoot())
		{
			destination.getParent().createDirectories();
		}
		destination.write(gson.toJson(markers != null ? markers : List.of()));
	}

	public synchronized List<ManualTileMarker> importTiles(Filepath source, FloorDetectionService floorDetector) throws IOException
	{
		if (source == null || !source.exists())
		{
			throw new IOException("Selected tile file does not exist.");
		}
		StringBuilder sb = new StringBuilder();
		try (BufferedReader reader = source.openBufferedReader())
		{
			String line;
			while ((line = reader.readLine()) != null)
			{
				sb.append(line).append('\n');
			}
		}
		return parseTilesFromJson(sb.toString(), floorDetector);
	}

	/**
	 * Parses both Sepulchre Master native JSON and standard RuneLite Ground Markers JSON
	 * ([{"regionId":...,"regionX":...,"regionY":...,"z":...,"color":"#AARRGGBB","label":"..."}]).
	 */
	public List<ManualTileMarker> parseTilesFromJson(String json, FloorDetectionService floorDetector) throws IOException
	{
		if (json == null || json.isBlank())
		{
			return new ArrayList<>();
		}
		try
		{
			JsonElement root = gson.fromJson(json.trim(), JsonElement.class);
			if (root == null || !root.isJsonArray())
			{
				throw new IOException("Tile JSON must be an array.");
			}
			JsonArray array = root.getAsJsonArray();
			List<ManualTileMarker> result = new ArrayList<>(array.size());
			for (JsonElement el : array)
			{
				if (!el.isJsonObject())
				{
					continue;
				}
				JsonObject obj = el.getAsJsonObject();
				if (!obj.has("regionId") || !obj.has("regionX") || !obj.has("regionY"))
				{
					continue;
				}
				int regionId = obj.get("regionId").getAsInt();
				int regionX = obj.get("regionX").getAsInt();
				int regionY = obj.get("regionY").getAsInt();
				int plane = obj.has("plane") ? obj.get("plane").getAsInt()
					: (obj.has("z") ? obj.get("z").getAsInt() : 0);

				int floorNum = obj.has("floorNumber") ? obj.get("floorNumber").getAsInt() : 0;
				if ((floorNum < 1 || floorNum > 5) && floorDetector != null)
				{
					SepulchreFloor detected = floorDetector.detectFloorFromRegion(regionId, plane);
					floorNum = detected.isActiveCourse() ? detected.getNumber() : 0;
				}
				if (floorNum < 1 || floorNum > 5)
				{
					continue;
				}

				String colorHex = "#FFAD00";
				if (obj.has("colorHex") && !obj.get("colorHex").isJsonNull())
				{
					colorHex = normalizeHexColor(obj.get("colorHex").getAsString());
				}
				else if (obj.has("color") && !obj.get("color").isJsonNull())
				{
					colorHex = normalizeHexColor(obj.get("color").getAsString());
				}

				String label = obj.has("label") && !obj.get("label").isJsonNull()
					? obj.get("label").getAsString()
					: "";
				String note = obj.has("note") && !obj.get("note").isJsonNull()
					? obj.get("note").getAsString()
					: "";
				boolean visible = !obj.has("visible") || obj.get("visible").getAsBoolean();

				TileCategory category = TileCategory.SAFE_REFERENCE;
				if (obj.has("category") && !obj.get("category").isJsonNull())
				{
					try
					{
						category = TileCategory.valueOf(obj.get("category").getAsString());
					}
					catch (IllegalArgumentException ignored)
					{
						category = TileCategory.SAFE_REFERENCE;
					}
				}

				String id = obj.has("id") && !obj.get("id").isJsonNull()
					? obj.get("id").getAsString()
					: UUID.randomUUID().toString();

				result.add(ManualTileMarker.builder()
					.id(id)
					.floorNumber(floorNum)
					.regionId(regionId)
					.regionX(regionX)
					.regionY(regionY)
					.plane(plane)
					.label(label)
					.note(note)
					.category(category)
					.colorHex(colorHex)
					.visible(visible)
					.build());
			}
			return result;
		}
		catch (JsonParseException | IllegalStateException | NumberFormatException ex)
		{
			throw new IOException("Invalid JSON in tile marker import.", ex);
		}
	}

	public static String normalizeHexColor(String raw)
	{
		if (raw == null || raw.isBlank())
		{
			return "#FFAD00";
		}
		String hex = raw.trim();
		if (hex.startsWith("#") && hex.length() == 9)
		{
			return "#" + hex.substring(3).toUpperCase(Locale.ROOT);
		}
		if (hex.startsWith("#") && hex.length() == 7)
		{
			return hex.toUpperCase(Locale.ROOT);
		}
		return "#FFAD00";
	}

	public static String sanitizeKey(String raw)
	{
		if (raw == null || raw.isBlank())
		{
			return "offline_default";
		}
		String cleaned = raw.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_");
		return cleaned.isEmpty() ? "offline_default" : cleaned;
	}

	private SepulchreProfileData readProfileSafe(Filepath file)
	{
		if (file == null || !file.exists())
		{
			return null;
		}
		try (BufferedReader reader = file.openBufferedReader())
		{
			return gson.fromJson(reader, SepulchreProfileData.class);
		}
		catch (IOException | JsonParseException ex)
		{
			log.warn("Unable to read Sepulchre Master profile {}: {}", file, ex.getMessage());
			return null;
		}
	}

	private void ensureCollections(SepulchreProfileData data)
	{
		if (data.getManualTiles() == null)
		{
			data.setManualTiles(new ArrayList<>());
		}
		if (data.getRunHistory() == null)
		{
			data.setRunHistory(new ArrayList<>());
		}
		if (data.getFloorPersonalBestsMs() == null)
		{
			data.setFloorPersonalBestsMs(new java.util.HashMap<>());
		}
		if (data.getUniqueCounts() == null)
		{
			data.setUniqueCounts(new java.util.HashMap<>());
		}
		if (data.getLootHistory() == null)
		{
			data.setLootHistory(new ArrayList<>());
		}
	}
}
