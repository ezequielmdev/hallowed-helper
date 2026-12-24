# Technical Architecture — Hallowed Helper (`hallowed-helper`)

## Modular Package Layout (`com.ck8.sepulchremaster`)

| Package | Responsibility |
| :--- | :--- |
| `com.ck8.sepulchremaster` | `SepulchreMasterPlugin` (`name = "Hallowed Helper"`, `internalName = "hallowed-helper"`), `SepulchreMasterConfig`. |
| `com.ck8.sepulchremaster.compliance` | `ComplianceRegistry`, `ComplianceAuditEntry`, `ComplianceStatus`. |
| `com.ck8.sepulchremaster.i18n` | `PluginLanguage` (7 languages) and centralized `LocalizationService`. |
| `com.ck8.sepulchremaster.floor` | `SepulchreFloor` enum and instanced-safe `FloorDetectionService`. |
| `com.ck8.sepulchremaster.model` | Serializable data models (`ManualTileMarker`, `RunRecord`, `MistakeEvent`, `LootRecord`, `SepulchreProfileData`). |
| `com.ck8.sepulchremaster.persistence` | `SepulchreStorageService` using RuneLite `Filepath`, atomic writes, `.bak` recovery, and Ground Markers JSON parser. |
| `com.ck8.sepulchremaster.tiles` | `ManualTileManager`, `ManualTileOverlay` (instanced dashed tiles), and `MovingObstacleOverlay` (Player True Tile, Destination Tile, 60 FPS Bolts/Swords). |
| `com.ck8.sepulchremaster.guide` | `FloorGuideRepository` for Floors 1–5 (EN + PT-BR) with phase-by-phase walkthroughs and static maps. |
| `com.ck8.sepulchremaster.routes` | `RouteLibraryService` (clean active route summary per floor). |
| `com.ck8.sepulchremaster.session` | `SessionTrackerService` tracking splits, floor PBs, XP/hr, and retrospective mistakes. |
| `com.ck8.sepulchremaster.analysis` | `PerformanceAnalysisService` computing 10/25/50/100 trends and post-run Smart Feedback. |
| `com.ck8.sepulchremaster.heatmap` | `HeatmapService` generating retrospective floor mistake heatmaps. |
| `com.ck8.sepulchremaster.loot` | `LootTrackerService` with Ring of Endurance drop probability, shop runs estimator, and Ironman utility notes. |
| `com.ck8.sepulchremaster.equipment` | Read-only `EquipmentHelperService` inspecting worn & inventory items. |
| `com.ck8.sepulchremaster.progression` | `ProgressionService` calculating 52–99 Agility goals and ETAs. |
| `com.ck8.sepulchremaster.ui` | Clean 5-tab `SepulchreMasterPanel` (with Auto-Follow Floor & scroll preservation), `ScrollableSidebarPanel`, `HeatmapCanvas`, `PerformanceChartCanvas`, `SepulchreSessionOverlay` (with floor split vs PB). |

## Plugin Hub Submission Files
- `runelite-plugin.properties` — `displayName=Hallowed Helper`, `author=CK8`.
- `icon.png` — 48×72 Plugin Hub icon.
- `LICENSE` — BSD 2-Clause license.
- `build.gradle` & `settings.gradle` (`rootProject.name = 'hallowed-helper'`).
