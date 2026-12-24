package com.ck8.sepulchremaster.model;

import java.awt.Color;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User-created manual static tile marker stored in template (instanced-safe) coordinates.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualTileMarker
{
	@Builder.Default
	private String id = UUID.randomUUID().toString();
	private int floorNumber;
	private int regionId;
	private int regionX;
	private int regionY;
	private int plane;
	private String label;
	private String note;
	@Builder.Default
	private TileCategory category = TileCategory.SAFE_REFERENCE;
	@Builder.Default
	private String colorHex = "#00C8FF";
	@Builder.Default
	private boolean visible = true;

	public Color resolveColor(Color fallback)
	{
		if (colorHex == null || colorHex.isEmpty())
		{
			return fallback;
		}
		try
		{
			String hex = colorHex.trim();
			if (hex.startsWith("#") && hex.length() == 9)
			{
				// RuneLite Ground Markers #AARRGGBB format -> extract #RRGGBB
				hex = "#" + hex.substring(3);
			}
			return Color.decode(hex);
		}
		catch (NumberFormatException ex)
		{
			return fallback;
		}
	}

	public static String toHex(Color color)
	{
		if (color == null)
		{
			return "#00C8FF";
		}
		return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
	}
}
