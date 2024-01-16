package me.undermon.commands;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.shop.ServerShop;
import me.undermon.shop.ShopHandler;

class ServerShopSpawner extends ShopSpawner {

	private ShopHandler shopHandler;

	protected ServerShopSpawner(ShopHandler shopHandler) {
		this.shopHandler = shopHandler;
	}

	@Override
	String createPermission() {
		return Permissions.CREATE_SERVER_SHOP.getNode();
	}

	@Override
	String feeExemptPermission() {
		return null;
	}

	@Override
	void createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice) {
		this.shopHandler.createServerShop(itemFrame, amount, buyPrice, sellPrice);
	}

	@Override
	boolean hasValidHoldingBlock(ItemFrame itemFrame) {
		return ServerShop.isHolderBlockValid(itemFrame);
	}

	@Override
	boolean canAffordFee(Player player) {
		return true;
	}

	@Override
	boolean hasShopAlreadyPresent(ItemFrame itemFrame) {
		return this.shopHandler.getShop(itemFrame).isPresent();
	}
}
