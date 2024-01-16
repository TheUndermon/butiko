package me.undermon.commands;

import org.bukkit.Material;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

abstract class ShopSpawner {

	public enum SPAWN_RESULT {
		NOT_BUYING_OR_SELLING,
		BUY_LESS_THAN_SELL_PRICE,
		CANNOT_AFFORD_FEE,
		DUPLICATED,
		NO_PRODUCT,
		ILLEGAL_BLOCK,
		NO_PERMISSION,
		SUCCESS
	}

	abstract String createPermission();

	abstract String feeExemptPermission();

	abstract boolean hasValidHoldingBlock(ItemFrame block);

	abstract boolean canAffordFee(Player player);

	abstract boolean hasShopAlreadyPresent(ItemFrame itemFrame);

	abstract void createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice);

	public final SPAWN_RESULT spawn(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice) {
		
		if (this.createPermission() != null && !player.hasPermission(this.createPermission())) {
			return SPAWN_RESULT.NO_PERMISSION;
		}

		if (this.hasShopAlreadyPresent(itemFrame)) {
		 	return SPAWN_RESULT.DUPLICATED;
		}

		if (!this.hasValidHoldingBlock(itemFrame)) {
			return SPAWN_RESULT.ILLEGAL_BLOCK;
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return SPAWN_RESULT.NO_PRODUCT;
		}

		if (buyPrice <= 0 && sellPrice <= 0) {
			return SPAWN_RESULT.NOT_BUYING_OR_SELLING;
		}

		if (buyPrice != 0 && buyPrice <= sellPrice) {
			return SPAWN_RESULT.BUY_LESS_THAN_SELL_PRICE;
		}
		
		if (amount <= 0 || amount > itemFrame.getItem().getMaxStackSize()) {
			amount = itemFrame.getItem().getMaxStackSize();
		}

		if (this.feeExemptPermission() != null && !player.hasPermission(this.feeExemptPermission()) && !this.canAffordFee(player)) {
			return SPAWN_RESULT.CANNOT_AFFORD_FEE;
		}

		this.createShop(
			player,
			itemFrame,
			(amount <= 0 || amount > itemFrame.getItem().getMaxStackSize()) ? itemFrame.getItem().getMaxStackSize() : amount,
			(buyPrice < 0) ? 0 : buyPrice,
			(sellPrice < 0) ? 0 : sellPrice
		);

		return SPAWN_RESULT.SUCCESS;
	}

}
