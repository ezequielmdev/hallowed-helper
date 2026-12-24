package com.ck8.sepulchremaster.equipment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ItemID;

/**
 * Read-only equipment and inventory checklist helper for Hallowed Sepulchre.
 * Detects Hallowed tools and coffin supplies using official RuneLite ItemContainer APIs.
 * Never automates equipping, buying, or using items.
 */
@Singleton
public class EquipmentHelperService
{
	private static final List<GearCheckItem> CATALOG = List.of(
		GearCheckItem.builder()
			.name("Hallowed Ring")
			.group("HALLOWED_TOOL")
			.itemIds(Set.of(ItemID.HALLOWED_RING))
			.purpose("Prevents damage when failing obstacles and avoids losing time to stun.")
			.ironmanPriority("High — Buy first (250 Marks) while learning Floors 3-5.")
			.build(),
		GearCheckItem.builder()
			.name("Hallowed Grapple")
			.group("HALLOWED_TOOL")
			.itemIds(Set.of(ItemID.HALLOWED_GRAPPLE))
			.purpose("Eliminates failures on Grapple Pillar coffin obstacles.")
			.ironmanPriority("High — Buy second (100 Marks) if looting coffins.")
			.build(),
		GearCheckItem.builder()
			.name("Hallowed Focus")
			.group("HALLOWED_TOOL")
			.itemIds(Set.of(ItemID.HALLOWED_FOCUS))
			.purpose("Eliminates failures on Magical Portal coffin obstacles.")
			.ironmanPriority("Medium — Useful for Floor 3-5 portal coffins (100 Marks).")
			.build(),
		GearCheckItem.builder()
			.name("Hallowed Symbol")
			.group("HALLOWED_TOOL")
			.itemIds(Set.of(ItemID.HALLOWED_SYMBOL))
			.purpose("Speeds up Brazier coffin obstacles and protects against poison.")
			.ironmanPriority("High — Great utility for coffin runs (100 Marks).")
			.build(),
		GearCheckItem.builder()
			.name("Hallowed Hammer")
			.group("HALLOWED_TOOL")
			.itemIds(Set.of(ItemID.HALLOWED_HAMMER))
			.purpose("Equippable hammer that saves an inventory slot and speeds up bridges.")
			.ironmanPriority("Medium — Saves inventory space on coffin runs (100 Marks).")
			.build(),
		GearCheckItem.builder()
			.name("Strange Old Lockpick")
			.group("HALLOWED_TOOL")
			.itemIds(Set.of(ItemID.STRANGE_OLD_LOCKPICK, ItemID.STRANGE_OLD_LOCKPICK_FULL))
			.purpose("Significantly speeds up coffin opening and prevents failed lockpick attempts.")
			.ironmanPriority("Very High — Huge time saver for Floor 4-5 coffin runs.")
			.build(),
		GearCheckItem.builder()
			.name("Hammer / Nails / Planks")
			.group("COFFIN_SUPPLY")
			.itemIds(Set.of(ItemID.HAMMER, ItemID.HALLOWED_HAMMER, ItemID.PLANK, ItemID.OAK_PLANK, ItemID.TEAK_PLANK, ItemID.MAHOGANY_PLANK))
			.purpose("Required to repair Broken Bridges (56 Construction, 2 planks + 5 nails).")
			.ironmanPriority("Essential only if looting Bridge coffins.")
			.build(),
		GearCheckItem.builder()
			.name("Vampyre Dust")
			.group("COFFIN_SUPPLY")
			.itemIds(Set.of(ItemID.VAMPYRE_DUST))
			.purpose("Required to light Unlit Braziers (54 Prayer, 2 dust per brazier).")
			.ironmanPriority("Essential for Brazier coffins (easy to gather in Darkmeyer).")
			.build(),
		GearCheckItem.builder()
			.name("Crossbow & Grapple")
			.group("COFFIN_SUPPLY")
			.itemIds(Set.of(ItemID.MITH_GRAPPLE_9419, ItemID.HALLOWED_GRAPPLE, ItemID.RUNE_CROSSBOW, ItemID.ADAMANT_CROSSBOW, ItemID.DRAGON_CROSSBOW, ItemID.ARMADYL_CROSSBOW))
			.purpose("Required to cross Grapple Pillars (62 Ranged).")
			.ironmanPriority("Needed only for Grapple coffins.")
			.build(),
		GearCheckItem.builder()
			.name("Stamina / Energy Restoration")
			.group("RECOMMENDED")
			.itemIds(Set.of(ItemID.STAMINA_POTION4, ItemID.STAMINA_POTION3, ItemID.STAMINA_POTION2, ItemID.STAMINA_POTION1, ItemID.RING_OF_ENDURANCE))
			.purpose("Maintains continuous run energy through Floors 3-5.")
			.ironmanPriority("Ring of Endurance is endgame BiS; Stamina/Energy pots until then.")
			.build()
	);

	public List<GearCheckItem> evaluate(Client client)
	{
		Set<Integer> ownedIds = collectWornAndInventoryIds(client);
		return evaluateAgainstIds(ownedIds);
	}

	public List<GearCheckItem> evaluateAgainstIds(Set<Integer> ownedIds)
	{
		List<GearCheckItem> result = new ArrayList<>(CATALOG.size());
		for (GearCheckItem template : CATALOG)
		{
			boolean found = ownedIds != null && template.getItemIds().stream().anyMatch(ownedIds::contains);
			result.add(GearCheckItem.builder()
				.name(template.getName())
				.group(template.getGroup())
				.itemIds(template.getItemIds())
				.purpose(template.getPurpose())
				.ironmanPriority(template.getIronmanPriority())
				.detected(found)
				.build());
		}
		return result;
	}

	private Set<Integer> collectWornAndInventoryIds(Client client)
	{
		Set<Integer> ids = new HashSet<>();
		if (client == null)
		{
			return ids;
		}
		addContainerItems(client.getItemContainer(InventoryID.EQUIPMENT), ids);
		addContainerItems(client.getItemContainer(InventoryID.INVENTORY), ids);
		return ids;
	}

	private void addContainerItems(ItemContainer container, Set<Integer> out)
	{
		if (container == null)
		{
			return;
		}
		for (Item item : container.getItems())
		{
			if (item != null && item.getId() > 0 && item.getQuantity() > 0)
			{
				out.add(item.getId());
			}
		}
	}
}
