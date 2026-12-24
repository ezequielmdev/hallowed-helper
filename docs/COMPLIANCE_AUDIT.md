# Compliance Audit — Hallowed Helper (`hallowed-helper`)

This audit classifies every feature of **Hallowed Helper** against:
- [Jagex Third-Party Client Guidelines](https://secure.runescape.com/m=news/third-party-client-guidelines?oldschool=1)
- [RuneLite Rejected or Rolled Back Features](https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features)
- [RuneLite Plugin Hub Review](https://github.com/runelite/runelite/wiki/Plugin-Hub-Review)

## Feature Classification Matrix

| Feature | Classification | Implemented | Rationale & Reference |
| :--- | :--- | :---: | :--- |
| Floor Guides (Floors 1–5) + Static Maps + Visual Legend | **ALLOWED** | Yes | Purely educational text and static images in the sidebar panel. No live in-world guidance. |
| Manual User-Created Tile Markers (`Shift + Right-Click` & JSON Import/Export) | **ALLOWED** | Yes | Strictly static user-placed markers using `WorldPoint.fromLocalInstance` / `toLocalInstance`. Never alters Ground Markers config. |
| Active Moving Obstacle Highlight (Bolts `9672–9674` & Swords `9669–9671`) | **ALLOWED** | Yes | Fixed official Sepulchre NPC IDs only; highlights already-spawned moving bolts/swords on real floor tiles without predicting future activations. |
| Player True Tile & Click Destination Tile | **ALLOWED** | Yes | Standard RuneLite client coordinates (`getWorldLocation` / `getLocalDestinationLocation`). |
| Predefined In-World Route Tile Packs | **REQUIRES REVIEW** | **No (Omitted)** | Not bundled in plugin JAR; users import/create their own local tiles. |
| Trap Activation Prediction / Cycle Timers / Safe-Tile Solver / Dynamic Safe-Danger Colors | **PROHIBITED** | **No (Removed)** | Banned by Jagex & RuneLite (`plugin-hub/commit/baca903`). Not present even as a disabled setting. |
| Retrospective Mistake Analyzer & Heatmap | **ALLOWED** | Yes | Observes only player-visible events (chat messages, HP drops) and renders post-run retrospective analysis in the sidebar. |
| Performance Tracker, Floor Split vs PB, Loot & Ring of Endurance Calculator | **ALLOWED** | Yes | Local XP, split timings, PBs, drop math, and loot tracking. |
| Equipment & Inventory Helper | **ALLOWED** | Yes | Read-only `ItemContainer` check for Hallowed tools and coffin supplies. Zero automation. |
| 100% Offline Operation (Zero Network IO) | **ALLOWED** | Yes | Zero HTTP calls; OSRS Wiki opens in user browser via `LinkBrowser.browse` only. |
| Local Persistence (`Filepath`) | **ALLOWED** | Yes | Uses `net.runelite.client.util.Filepath` exclusively under `getPluginDirectory()` (`hallowed-helper`). |
