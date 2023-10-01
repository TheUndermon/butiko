package me.undermon.shop;

import java.util.Objects;
import java.util.stream.Stream;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

final class NormalShop extends BaseShop {

	NormalShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		super(itemFrame, shopDataAccessor, plugin);
	}

	/**
	 * Calculates the total amount of {@link ItemStack} that given {@link Player} can hold.
	 * 
	 * @param player from which the inventory storage content will be used
	 * @param itemstack that will be counted for.
	 * @return amount in units, not stacks
	 */
	private static int capacityOf(Player player, ItemStack itemstack) {
		ItemStack[] storageContents = player.getInventory().getStorageContents();
		
		int emptySlots = (int) Stream.of(storageContents).filter(Objects::isNull).count();

		int productUnitsInInventory =	Stream.of(storageContents).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			mapToInt(ItemStack::getAmount).
			sum();

		
		int stacksUsed = (int) (Math.ceil(productUnitsInInventory / (double) itemstack.getMaxStackSize()));
		int stacksLeftOverCapacity = stacksUsed * itemstack.getMaxStackSize() - productUnitsInInventory;
		int emptySlotsCapacity = emptySlots * itemstack.getMaxStackSize();

		return emptySlotsCapacity + stacksLeftOverCapacity;
	}
}
