package me.undermon.shop.admin;

import org.bukkit.block.Block;

import me.undermon.shop.ShopDataAccessor;
import me.undermon.shop.normal.NormalShopCreator;

public class AdminShopCreator extends NormalShopCreator {

	public AdminShopCreator(ShopDataAccessor shopDataAccessor) {
		super(shopDataAccessor);
	}

	@Override
	public boolean isValidBlock(Block block) {
		return block.isSolid();
	}

	@Override
	public boolean isAdmin() {
		return true;
	}
}
