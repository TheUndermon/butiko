package me.undermon.shop;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

class AdminShopCreator extends NormalShopCreator {

	AdminShopCreator(ShopDataAccessor shopDataAccessor, OwnerDataAccessor ownerDataAccessor) {
		super(shopDataAccessor, ownerDataAccessor);
	}

	@Override
	public boolean isValidBlock(Block block) {
		return  true;
	}

	@Override
	public boolean isAdmin() {
		return true;
	}

	@Override
	boolean hasShopsAvailable(Player player, OwnerDataAccessor ownerData) {
		return true;
	}

	@Override
	boolean isOwnerAllowed(Player player) {
		return player.hasPermission("butiko.admin.create");
	}

	@Override
	boolean incrementShopCount() {
		return false;
	}
}
