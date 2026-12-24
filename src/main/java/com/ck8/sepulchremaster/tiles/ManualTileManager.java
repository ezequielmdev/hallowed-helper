package com.ck8.sepulchremaster.tiles;

import com.ck8.sepulchremaster.SepulchreMasterConfig;
import com.ck8.sepulchremaster.model.ManualTileMarker;
import com.ck8.sepulchremaster.model.SepulchreProfileData;
import com.ck8.sepulchremaster.model.TileCategory;
import com.ck8.sepulchremaster.persistence.SepulchreStorageService;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.coords.WorldPoint;

/**
 * Manages 100% user-created static manual tile markers for Hallowed Sepulchre floors.
 * Strictly isolated from RuneLite's Ground Markers plugin (never modifies other plugin configs).
 * Never alters marker colors dynamically based on trap cycles or predicts safe tiles.
 */
@Singleton
public class ManualTileManager
{
	private final SepulchreStorageService storageService;
	private final SepulchreMasterConfig config;

	@Inject
	public ManualTileManager(SepulchreStorageService storageService, SepulchreMasterConfig config)
	{
		this.storageService = storageService;
		this.config = config;
	}

	public synchronized List<ManualTileMarker> getAllMarkers()
	{
		SepulchreProfileData profile = storageService.getActiveProfile();
		return new ArrayList<>(profile.getManualTiles());
	}

	public synchronized List<ManualTileMarker> getMarkersForFloor(int floorNumber)
	{
		return storageService.getActiveProfile().getManualTiles().stream()
			.filter(m -> m.getFloorNumber() == floorNumber)
			.collect(Collectors.toList());
	}

	public synchronized List<ManualTileMarker> getVisibleMarkersForRegion(int regionId)
	{
		if (!config.showManualTiles())
		{
			return List.of();
		}
		return storageService.getActiveProfile().getManualTiles().stream()
			.filter(ManualTileMarker::isVisible)
			.filter(m -> m.getRegionId() == regionId)
			.filter(this::isCategoryEnabled)
			.collect(Collectors.toList());
	}

	public synchronized List<ManualTileMarker> getVisibleMarkersForFloor(int floorNumber)
	{
		if (!config.showManualTiles())
		{
			return List.of();
		}
		return storageService.getActiveProfile().getManualTiles().stream()
			.filter(ManualTileMarker::isVisible)
			.filter(m -> m.getFloorNumber() == floorNumber)
			.filter(this::isCategoryEnabled)
			.collect(Collectors.toList());
	}

	public synchronized ManualTileMarker addMarker(
		int floorNumber,
		WorldPoint templatePoint,
		String label,
		String note,
		TileCategory category,
		Color color)
	{
		if (templatePoint == null)
		{
			return null;
		}
		int clampedFloor = Math.max(1, Math.min(5, floorNumber));
		ManualTileMarker marker = ManualTileMarker.builder()
			.id(UUID.randomUUID().toString())
			.floorNumber(clampedFloor)
			.regionId(templatePoint.getRegionID())
			.regionX(templatePoint.getRegionX())
			.regionY(templatePoint.getRegionY())
			.plane(templatePoint.getPlane())
			.label(label != null && !label.isBlank() ? label.trim() : "F" + clampedFloor + " Tile")
			.note(note != null ? note.trim() : "")
			.category(category != null ? category : TileCategory.SAFE_REFERENCE)
			.colorHex(ManualTileMarker.toHex(color != null ? color : config.defaultTileColor()))
			.visible(true)
			.build();

		storageService.getActiveProfile().getManualTiles().add(marker);
		storageService.saveActiveProfile();
		return marker;
	}

	public synchronized boolean removeMarker(String markerId)
	{
		boolean removed = storageService.getActiveProfile().getManualTiles()
			.removeIf(m -> m.getId().equals(markerId));
		if (removed)
		{
			storageService.saveActiveProfile();
		}
		return removed;
	}

	public synchronized boolean hasMarkerAt(WorldPoint templatePoint)
	{
		if (templatePoint == null)
		{
			return false;
		}
		return storageService.getActiveProfile().getManualTiles().stream().anyMatch(m ->
			m.getRegionId() == templatePoint.getRegionID()
				&& m.getRegionX() == templatePoint.getRegionX()
				&& m.getRegionY() == templatePoint.getRegionY()
				&& m.getPlane() == templatePoint.getPlane());
	}

	public synchronized boolean removeMarkerAt(WorldPoint templatePoint)
	{
		if (templatePoint == null)
		{
			return false;
		}
		boolean removed = storageService.getActiveProfile().getManualTiles().removeIf(m ->
			m.getRegionId() == templatePoint.getRegionID()
				&& m.getRegionX() == templatePoint.getRegionX()
				&& m.getRegionY() == templatePoint.getRegionY()
				&& m.getPlane() == templatePoint.getPlane());
		if (removed)
		{
			storageService.saveActiveProfile();
		}
		return removed;
	}

	public synchronized boolean toggleMarkerVisibility(String markerId)
	{
		for (ManualTileMarker m : storageService.getActiveProfile().getManualTiles())
		{
			if (m.getId().equals(markerId))
			{
				m.setVisible(!m.isVisible());
				storageService.saveActiveProfile();
				return true;
			}
		}
		return false;
	}

	public synchronized void updateMarker(String markerId, String label, String note, TileCategory category, Color color)
	{
		for (ManualTileMarker m : storageService.getActiveProfile().getManualTiles())
		{
			if (m.getId().equals(markerId))
			{
				if (label != null && !label.isBlank())
				{
					m.setLabel(label.trim());
				}
				if (note != null)
				{
					m.setNote(note.trim());
				}
				if (category != null)
				{
					m.setCategory(category);
				}
				if (color != null)
				{
					m.setColorHex(ManualTileMarker.toHex(color));
				}
				storageService.saveActiveProfile();
				return;
			}
		}
	}

	public synchronized void clearFloor(int floorNumber)
	{
		storageService.getActiveProfile().getManualTiles()
			.removeIf(m -> m.getFloorNumber() == floorNumber);
		storageService.saveActiveProfile();
	}

	public synchronized void restoreDefaults()
	{
		storageService.getActiveProfile().getManualTiles().clear();
		storageService.saveActiveProfile();
	}

	public synchronized int mergeImportedMarkers(List<ManualTileMarker> imported)
	{
		if (imported == null || imported.isEmpty())
		{
			return 0;
		}
		List<ManualTileMarker> existing = storageService.getActiveProfile().getManualTiles();
		int added = 0;
		for (ManualTileMarker candidate : imported)
		{
			boolean duplicate = existing.stream().anyMatch(e ->
				e.getRegionId() == candidate.getRegionId()
					&& e.getRegionX() == candidate.getRegionX()
					&& e.getRegionY() == candidate.getRegionY()
					&& e.getPlane() == candidate.getPlane());
			if (!duplicate)
			{
				if (candidate.getId() == null || candidate.getId().isBlank())
				{
					candidate.setId(UUID.randomUUID().toString());
				}
				existing.add(candidate);
				added++;
			}
		}
		if (added > 0)
		{
			storageService.saveActiveProfile();
		}
		return added;
	}

	private boolean isCategoryEnabled(ManualTileMarker marker)
	{
		TileCategory cat = marker.getCategory() != null ? marker.getCategory() : TileCategory.SAFE_REFERENCE;
		switch (cat)
		{
			case SAFE_REFERENCE:
				return config.categorySafeSpot();
			case COFFIN:
				return config.categoryCoffin();
			case CUSTOM_NOTE:
			default:
				return config.categoryNote();
		}
	}
}
