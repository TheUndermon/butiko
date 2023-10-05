package me.undermon.shop;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;

public abstract class ShopCreator {
	private final ShopDataAccessor data;

	public enum ShopCreationResponse {
		SUCCESS,
		ALREADY_A_SHOP,
		EMPTY_ITEMFRAME,
		INVALID_AMOUNT,
		INVALID_PRICE,
		INVALID_BLOCK;

		public boolean isSuccess() {
			return this.equals(SUCCESS);
		}
	}

	protected ShopCreator(ShopDataAccessor shopDataAccessor) {
		this.data = shopDataAccessor;
	}

	protected abstract boolean isValidBlock(Block block);
	protected abstract boolean isValidAmount(ItemStack product, int amount);
	protected abstract boolean isValidPrice(double buy, double sell);
	protected abstract boolean isAdmin();

	public ShopCreationResponse create(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		if (this.data.hasShopData(itemFrame)) {
			return ShopCreationResponse.ALREADY_A_SHOP;
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return ShopCreationResponse.EMPTY_ITEMFRAME;
		}

		if (!isValidAmount(itemFrame.getItem(), amount)) {
			return ShopCreationResponse.INVALID_AMOUNT;
		}

		if (!isValidPrice(buyPrice, sellPrice)) {
			return ShopCreationResponse.INVALID_PRICE;
		}

		if (!isValidBlock(Utils.getBlockHolding(itemFrame))) {
			return ShopCreationResponse.INVALID_BLOCK;
		}

		this.data.write(itemFrame, owner, amount, buyPrice, sellPrice, isAdmin());

		return ShopCreationResponse.SUCCESS;
	}
}
