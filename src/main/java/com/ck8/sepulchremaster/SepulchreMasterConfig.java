package com.ck8.sepulchremaster;

import com.ck8.sepulchremaster.i18n.PluginLanguage;
import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(SepulchreMasterConfig.GROUP)
public interface SepulchreMasterConfig extends Config
{
	String GROUP = "sepulchremaster";

	@ConfigSection(
		name = "General",
		description = "Language, Ironman mode, and HUD settings",
		position = 0
	)
	String generalSection = "general";

	@ConfigSection(
		name = "Manual Tile Markers",
		description = "Visual settings for user-created manual markers (Shift + Right-Click)",
		position = 1
	)
	String tilesSection = "tiles";

	@ConfigSection(
		name = "Visual Highlights (True Tile)",
		description = "True-tile highlights for player, active moving bolts/swords, and coffins/stairs",
		position = 2
	)
	String hazardsSection = "hazards";

	@ConfigSection(
		name = "Stats & Goals",
		description = "Agility targets, PB notifications, and run history retention",
		position = 3
	)
	String statsSection = "stats";

	@ConfigItem(
		keyName = "language",
		name = "Language",
		description = "Display language for the Sepulchre Master side panel",
		section = generalSection,
		position = 0
	)
	default PluginLanguage language()
	{
		return PluginLanguage.EN;
	}

	@ConfigItem(
		keyName = "ironmanMode",
		name = "Ironman Mode",
		description = "Prioritize utility and progression over GE market prices in Loot & Gear",
		section = generalSection,
		position = 1
	)
	default boolean ironmanMode()
	{
		return false;
	}

	@ConfigItem(
		keyName = "compactPanel",
		name = "Compact Panel Layout",
		description = "Use tighter spacing in the sidebar panel",
		section = generalSection,
		position = 2
	)
	default boolean compactPanel()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showHudStats",
		name = "Show Session HUD Overlay",
		description = "Show a compact session & floor split vs PB overlay inside the Sepulchre",
		section = generalSection,
		position = 3
	)
	default boolean showHudStats()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoFollowFloor",
		name = "Auto-Follow Current Floor",
		description = "Automatically switch Guide & Tiles tabs to match the Sepulchre floor you are currently on (F1-F5)",
		section = generalSection,
		position = 4
	)
	default boolean autoFollowFloor()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideSidePanel",
		name = "Hide Side Panel",
		description = "Hide the Hallowed Helper icon from the RuneLite sidebar while keeping all overlays active",
		section = generalSection,
		position = 5
	)
	default boolean hideSidePanel()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showManualTiles",
		name = "Render Manual Tile Markers",
		description = "Render your own manually created static tile markers in Sepulchre instances",
		section = tilesSection,
		position = 0
	)
	default boolean showManualTiles()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showMinimapTiles",
		name = "Show Tiles on Minimap",
		description = "Draw your static Sepulchre tile markers on the minimap",
		section = tilesSection,
		position = 1
	)
	default boolean showMinimapTiles()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "defaultTileColor",
		name = "Default Marker Color",
		description = "Default border color for newly created manual tile markers",
		section = tilesSection,
		position = 1
	)
	default Color defaultTileColor()
	{
		return new Color(255, 173, 0, 230);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "tileFillOpacity",
		name = "Marker Fill Opacity (%)",
		description = "Fill opacity percentage for manual tile markers",
		section = tilesSection,
		position = 2
	)
	default int tileFillOpacity()
	{
		return 0;
	}

	@Range(min = 15, max = 100)
	@ConfigItem(
		keyName = "tileBorderOpacity",
		name = "Marker Border Opacity (%)",
		description = "Border outline opacity percentage for manual tile markers",
		section = tilesSection,
		position = 3
	)
	default int tileBorderOpacity()
	{
		return 45;
	}

	@ConfigItem(
		keyName = "showTileLabels",
		name = "Show Marker Labels",
		description = "Draw your custom label text over manual tile markers",
		section = tilesSection,
		position = 4
	)
	default boolean showTileLabels()
	{
		return true;
	}

	@ConfigItem(
		keyName = "categorySafeSpot",
		name = "Show Safe Reference Category",
		description = "Toggle display of your manual Safe Reference markers",
		section = tilesSection,
		position = 5
	)
	default boolean categorySafeSpot()
	{
		return true;
	}

	@ConfigItem(
		keyName = "categoryCoffin",
		name = "Show Coffin Category",
		description = "Toggle display of your manual Coffin markers",
		section = tilesSection,
		position = 6
	)
	default boolean categoryCoffin()
	{
		return true;
	}

	@ConfigItem(
		keyName = "categoryNote",
		name = "Show Custom Note Category",
		description = "Toggle display of your manual Note markers",
		section = tilesSection,
		position = 7
	)
	default boolean categoryNote()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightPlayerTrueTile",
		name = "Highlight Player True Tile",
		description = "Draw your character's server-side true tile while inside the Sepulchre",
		section = hazardsSection,
		position = 0
	)
	default boolean highlightPlayerTrueTile()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "playerTrueTileColor",
		name = "Player True Tile Color",
		description = "Outline color for your character's true tile",
		section = hazardsSection,
		position = 1
	)
	default Color playerTrueTileColor()
	{
		return new Color(255, 255, 255, 220);
	}

	@ConfigItem(
		keyName = "highlightDestinationTile",
		name = "Highlight Click Destination Tile",
		description = "Draw a subtle box on the tile you clicked to walk/run to inside the Sepulchre",
		section = hazardsSection,
		position = 2
	)
	default boolean highlightDestinationTile()
	{
		return true;
	}

	@ConfigItem(
		keyName = "smoothObstacleMovement",
		name = "Smooth Obstacle Movement (60 FPS)",
		description = "Interpolate Bolt & Sword highlight boxes smoothly as they move instead of snapping per tick",
		section = hazardsSection,
		position = 3
	)
	default boolean smoothObstacleMovement()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightArrows",
		name = "Highlight Crossbow Bolts",
		description = "Draw highlight boxes under active moving Sepulchre bolts (NPC IDs 9672-9674; no prediction)",
		section = hazardsSection,
		position = 4
	)
	default boolean highlightArrows()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "arrowColor",
		name = "Crossbow Bolt Color",
		description = "True-tile outline color for active moving bolts",
		section = hazardsSection,
		position = 3
	)
	default Color arrowColor()
	{
		return new Color(255, 0, 0, 235);
	}

	@ConfigItem(
		keyName = "highlightSwords",
		name = "Highlight Knight Swords (True Tile)",
		description = "Draw true-tile boxes under active moving Knight Swords (NPC IDs 9669-9671; no prediction)",
		section = hazardsSection,
		position = 4
	)
	default boolean highlightSwords()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "swordColor",
		name = "Knight Sword Color",
		description = "True-tile outline color for active moving Knight Swords",
		section = hazardsSection,
		position = 5
	)
	default Color swordColor()
	{
		return new Color(255, 60, 60, 235);
	}

	@ConfigItem(
		keyName = "highlightCoffinsAndStairs",
		name = "Highlight Coffins & Stairs",
		description = "Highlight visible Coffins, Grand Hallowed Coffin, and Stairs in the current floor",
		section = hazardsSection,
		position = 6
	)
	default boolean highlightCoffinsAndStairs()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "objectiveColor",
		name = "Coffins & Stairs Color",
		description = "Outline color for visible Coffins and Stairs",
		section = hazardsSection,
		position = 7
	)
	default Color objectiveColor()
	{
		return new Color(70, 220, 120, 210);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "hazardFillOpacity",
		name = "Highlight Fill Opacity (%)",
		description = "Fill opacity percentage for true-tile and object highlights",
		section = hazardsSection,
		position = 8
	)
	default int hazardFillOpacity()
	{
		return 30;
	}

	@Range(min = 1, max = 4)
	@ConfigItem(
		keyName = "hazardBorderWidth",
		name = "Highlight Border Width",
		description = "Outline stroke thickness for true-tile highlights",
		section = hazardsSection,
		position = 9
	)
	default int hazardBorderWidth()
	{
		return 3;
	}

	@Range(min = 52, max = 99)
	@ConfigItem(
		keyName = "targetAgilityLevel",
		name = "Target Agility Level",
		description = "Goal Agility level used for XP remaining and ETA estimates",
		section = statsSection,
		position = 0
	)
	default int targetAgilityLevel()
	{
		return 99;
	}

	@ConfigItem(
		keyName = "notifyPersonalBest",
		name = "Personal Best Notifications",
		description = "Send a chat message when you beat a floor or full-run personal best",
		section = statsSection,
		position = 1
	)
	default boolean notifyPersonalBest()
	{
		return true;
	}

	@Range(min = 25, max = 500)
	@ConfigItem(
		keyName = "maxRunHistory",
		name = "Max Saved Runs",
		description = "Maximum number of completed/abandoned runs kept in local history",
		section = statsSection,
		position = 2
	)
	default int maxRunHistory()
	{
		return 200;
	}
}
