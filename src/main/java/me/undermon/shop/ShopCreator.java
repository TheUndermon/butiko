package me.undermon.shop;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

abstract class ShopCreator {
	private final ShopDataAccessor data;
	private OwnerDataAccessor ownerDataAccessor;

	public enum ShopCreationResponse {
		SUCCESS,
		ALREADY_A_SHOP,
		EMPTY_ITEMFRAME,
		INVALID_AMOUNT,
		INVALID_PRICE,
		INVALID_BLOCK,
		NO_PERMISSION,
		NO_SHOPS_AVAILABLE;

		public boolean isSuccess() {
			return this.equals(SUCCESS);
		}
	}

	ShopCreator(ShopDataAccessor shopDataAccessor, OwnerDataAccessor ownerDataAccessor) {
		this.data = shopDataAccessor;
		this.ownerDataAccessor = ownerDataAccessor;
	}

	abstract boolean isOwnerAllowed(Player owner);
	abstract boolean hasShopsAvailable(Player owner, OwnerDataAccessor ownerDataAccessor);
	abstract boolean isValidBlock(Block block);
	abstract boolean isValidAmount(ItemStack product, int amount);
	abstract boolean isValidPrice(double buy, double sell);
	abstract boolean isAdmin();
	abstract boolean incrementShopCount();

	public ShopCreationResponse create(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		if (this.data.isShop(itemFrame)) {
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

		if (!isValidBlock(getBlockHolding(itemFrame))) {
			return ShopCreationResponse.INVALID_BLOCK;
		}

		if (!isOwnerAllowed(owner.getPlayer())) {
			return ShopCreationResponse.NO_PERMISSION;
		}

		if (!hasShopsAvailable(owner.getPlayer(), this.ownerDataAccessor)) {
			return ShopCreationResponse.NO_SHOPS_AVAILABLE;
		}

		this.data.write(itemFrame, owner, amount, buyPrice, sellPrice, isAdmin());

		if (incrementShopCount()) {
			this.ownerDataAccessor.incrementShopCount(owner.getPlayer());
		}

		return ShopCreationResponse.SUCCESS;
	}

	protected static Block getBlockHolding(ItemFrame itemframe) {
		return itemframe.getWorld().getBlockAt(itemframe.getLocation()).getRelative(itemframe.getAttachedFace());
	}
}
