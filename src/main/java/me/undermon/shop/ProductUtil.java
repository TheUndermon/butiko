package me.undermon.shop;

import org.bukkit.inventory.ItemStack;

class ProductUtil {
	
	private ProductUtil() {}

	public static boolean isValidAmount(ItemStack itemStack, int amount) {
		return !(amount < 1 || amount > itemStack.getMaxStackSize());
	}
}
