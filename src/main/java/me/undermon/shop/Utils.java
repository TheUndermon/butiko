package me.undermon.shop;

import java.util.Objects;
import java.util.stream.Stream;

import org.bukkit.block.Block;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;

public class Utils {
	
	private Utils() {}

	public static Block getBlockHolding(ItemFrame itemframe) {
		return itemframe.getWorld().getBlockAt(itemframe.getLocation()).getRelative(itemframe.getAttachedFace());
	}

	public static int capacityOf(ItemStack[] storage, ItemStack itemstack) {
		int emptySlots = (int) Stream.of(storage).filter(Objects::isNull).count();
	
		int total =	Stream.of(storage).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			mapToInt(ItemStack::getAmount).
			sum();
	
		int stacksUsed = (int) Stream.of(storage).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			count();
		
		int leftoverCapacity = stacksUsed * itemstack.getMaxStackSize() - total;
		int emptySlotsCapacity = emptySlots * itemstack.getMaxStackSize();
	
		return emptySlotsCapacity + leftoverCapacity;
	}
}
