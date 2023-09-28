package me.undermon.shop;

import org.bukkit.inventory.ItemStack;

class ShopUtil {
	
	private ShopUtil() {}

	public static boolean isValidAmount(ItemStack itemStack, int amount) {
		return !(amount < 1 || amount > itemStack.getMaxStackSize());
	}

	public static String print(Shop shop) {
		return "shop[admin=%s, owner=%s, product=%s, amount=%s, buy=%s, sell=%s]".
			formatted(shop.isAdmin(), shop.owner(),shop.product(), shop.amount(), shop.buyPrice(), shop.sellPrice());
	}
}
