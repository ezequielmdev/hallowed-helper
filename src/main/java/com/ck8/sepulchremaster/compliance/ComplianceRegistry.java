package com.ck8.sepulchremaster.compliance;

import java.util.Collections;
import java.util.List;

/**
 * Authoritative in-code compliance registry documenting every Sepulchre Master feature
 * against Jagex Third-Party Client Guidelines and RuneLite Plugin Hub Review policies.
 */
public final class ComplianceRegistry
{
	private static final List<ComplianceAuditEntry> ENTRIES = List.of(
		new ComplianceAuditEntry(
			"Static Educational Floor Guides (Floors 1-5)",
			ComplianceStatus.ALLOWED,
			true,
			"Purely educational text and static reference maps inside the sidebar panel; no real-time in-world guidance.",
			"Jagex Third-Party Client Guidelines; RuneLite Plugin Hub Review"
		),
		new ComplianceAuditEntry(
			"Static Route Library (XP & Coffin Variants)",
			ComplianceStatus.ALLOWED,
			true,
			"Static side-panel diagrams and tips; no dynamic pathfinding or live next-tile solver.",
			"Jagex Third-Party Client Guidelines"
		),
		new ComplianceAuditEntry(
			"Manual User-Created Tile Markers (Instanced Coords)",
			ComplianceStatus.ALLOWED,
			true,
			"Only renders static tiles explicitly placed by the user via WorldPoint.fromLocalInstance; never modifies Ground Markers config.",
			"RuneLite Rejected Features (No cross-plugin config modification)"
		),
		new ComplianceAuditEntry(
			"Predefined In-World Route Tile Packs",
			ComplianceStatus.REQUIRES_REVIEW,
			false,
			"Intentionally omitted from in-world overlays pending explicit reviewer approval; kept exclusively as static panel maps.",
			"RuneLite Plugin Hub Review"
		),
		new ComplianceAuditEntry(
			"Active Moving Obstacle True-Tile Highlight (Bolts 9672-9674 & Swords 9669-9671)",
			ComplianceStatus.ALLOWED,
			true,
			"Fixed official Sepulchre NPC IDs only; draws true-tile box of already-spawned moving bolts/swords without predicting future activations.",
			"Jagex Third-Party Client Guidelines; RuneLite Rejected Features (Fixed ID sets permitted)"
		),
		new ComplianceAuditEntry(
			"Trap Activation Prediction / Cycle Timers / Safe-Tile Solver",
			ComplianceStatus.PROHIBITED,
			false,
			"Strictly banned by Jagex and RuneLite (commit baca903). Not implemented even as a disabled option.",
			"RuneLite Rejected Features (Sepulchre trap prediction removal)"
		),
		new ComplianceAuditEntry(
			"Retrospective Mistake Analyzer & Session Heatmap",
			ComplianceStatus.ALLOWED,
			true,
			"Records only observable player events (HP drops, teleports, resets) and displays post-run retrospective analysis in the sidebar.",
			"Jagex Third-Party Client Guidelines"
		),
		new ComplianceAuditEntry(
			"Performance Tracker, Run History & Progression Planner",
			ComplianceStatus.ALLOWED,
			true,
			"Tracks local Agility XP, lap/floor timings, PBs, and level 52-99 goals without interacting with gameplay.",
			"RuneLite Plugin Hub Review"
		),
		new ComplianceAuditEntry(
			"Loot & Collection Tracker with Ironman Mode",
			ComplianceStatus.ALLOWED,
			true,
			"Tracks Hallowed Marks, coffins, Ring of Endurance, and Strange Old Lockpick using standard inventory/loot events.",
			"RuneLite Plugin Hub Review"
		),
		new ComplianceAuditEntry(
			"Equipment & Inventory Checklist Helper",
			ComplianceStatus.ALLOWED,
			true,
			"Read-only detection of Hallowed tools in worn equipment/inventory; zero automation or menu swapping.",
			"Jagex Third-Party Client Guidelines"
		),
		new ComplianceAuditEntry(
			"100% Offline Operation (No External Network IO)",
			ComplianceStatus.ALLOWED,
			true,
			"Zero HTTP requests; OSRS Wiki opens in user browser via LinkBrowser.browse only.",
			"RuneLite Plugin Hub Review"
		),
		new ComplianceAuditEntry(
			"Local Persistence via RuneLite Filepath API",
			ComplianceStatus.ALLOWED,
			true,
			"Uses net.runelite.client.util.Filepath exclusively; no java.io.File, no reflection, no subprocesses.",
			"RuneLite Forbidden Java APIs"
		)
	);

	private ComplianceRegistry()
	{
	}

	public static List<ComplianceAuditEntry> getEntries()
	{
		return Collections.unmodifiableList(ENTRIES);
	}

	public static boolean hasProhibitedImplemented()
	{
		return ENTRIES.stream().anyMatch(e -> e.getStatus() == ComplianceStatus.PROHIBITED && e.isImplemented());
	}
}
