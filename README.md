# Hallowed Helper — RuneLite Plugin

**Developer:** CK8  
**Internal Name:** `hallowed-helper`  
**License:** BSD 2-Clause ([LICENSE](LICENSE))  
**Target Platform:** RuneLite Plugin Hub (Java 11, 100% Offline)

**Hallowed Helper** is a 100% rule-compliant, offline educational, organizational, and retrospective analytics assistant for the **Hallowed Sepulchre** in Old School RuneScape.

---

## Features (Clean 5-Tab Sidebar Interface + 7 Languages)

Modeled on the dark-card design and 7-flag language switcher of *Ironman Helper*:

1. **Guide** — Complete educational guides for **Floors 1–5** (Levels 52, 62, 72, 82, 92) with static reference maps, visual timing legend, phase-by-phase walkthroughs, layout variants, obstacles, coffin locations, strategies, common mistakes, and active route summary. Supports **Auto-Follow Floor** (`F1 → F5`).
2. **Tiles** — 100% manual static tile marker manager using instanced coordinates (`WorldPoint.fromLocalInstance` / `toLocalInstance`). Supports **`Shift + Right-Click`** marking/unmarking directly on the floor, custom labels/notes/colors/opacity, 2-color quick palette, and RuneLite Ground Markers JSON import/paste/export via `Filepath.Chooser`. Never modifies Ground Markers.
3. **Stats** — Live session XP/hr, session XP, session timer, completion rate, run PBs, per-floor PBs, recent trend chart (10 / 25 / 50 / 100 runs), run history, post-run **Smart Educational Feedback**, and **Retrospective Mistake Heatmap**.
4. **Loot** — Tracks Hallowed Marks, Hallowed Tokens, coffins, Grand Coffins, Ring of Endurance, Strange Old Lockpick, **Ring of Endurance cumulative drop probability (1/200)**, **shop runs remaining estimator**, **Ironman Mode** utility prioritization, and read-only **Equipment & Inventory Helper**.
5. **Progress** — Personalized Agility progression planner (Levels 52–99) with XP remaining, dynamic ETA, floor unlock milestones, Hallowed Mark reward roadmap, and live Compliance Summary.

### In-Game Visual Overlays (100% Compliant)
- **Manual Static Tile Markers**: Subtle dashed outlines with configurable border/fill opacity (0% fill by default).
- **Active Moving Obstacles (60 FPS Smooth or True Tile)**: Highlights already-spawned Crossbow Bolts (`9672–9674`) and Knight Swords (`9669–9671`) on visible floor tiles only. Zero trap prediction.
- **Player True Tile & Click Destination Tile**: Clean white true-tile box + subtle gray click destination box inside the Sepulchre.
- **Minimal Session HUD**: Displays current floor, run timer, floor split vs PB (`-0:03` / `+0:04`), and XP/hr.

### Supported Languages (7)
English (`EN`), Español (`ES`), Português BR (`PT_BR`), Deutsch (`DE`), Français (`FR`), Nederlands (`NL`), and 日本語 (`JA`).

---

## Local Development & Testing (Account CK8)

```bash
./gradlew test build
```

Launch RuneLite Developer Mode for manual testing with **CK8**:
```bat
scripts\launch-ck8.bat
```
Authenticate manually via RuneLite's official Jagex Launcher / Auth panel. No credentials or tokens are ever stored.
