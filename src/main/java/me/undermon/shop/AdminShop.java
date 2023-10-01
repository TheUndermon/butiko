package me.undermon.shop;

import org.bukkit.entity.ItemFrame;
import org.bukkit.plugin.Plugin;

final class AdminShop extends BaseShop {

	AdminShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		super(itemFrame, shopDataAccessor, plugin);
	}
}
