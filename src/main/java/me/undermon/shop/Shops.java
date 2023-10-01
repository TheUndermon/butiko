package me.undermon.shop;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.ShopCreator.ShopCreationResponse;

public class Shops {
	private final Plugin plugin;
	private final ShopDataAccessor shopDataAccessor;
	private final OwnerDataAccessor ownerDataAccessor;

	public enum ShopResponse {
		SHOP_CREATED,
		SHOP_REMOVED,
		ALREADY_A_SHOP,
		NOT_A_SHOP,
		EMPTY_ITEMFRAME,
		INVALID_AMOUNT,
		INVALID_PRICE,
		INVALID_BLOCK, NO_PERMISSION, NO_SHOPS_AVAILABLE;

		public boolean isSuccess() {
			return this.equals(SHOP_CREATED) || this.equals(SHOP_REMOVED);
		}

		public static ShopResponse from(ShopCreationResponse response) {
			return switch (response) {
				case SUCCESS -> SHOP_CREATED;
				case ALREADY_A_SHOP -> ALREADY_A_SHOP;
				case EMPTY_ITEMFRAME -> EMPTY_ITEMFRAME;
				case INVALID_AMOUNT -> INVALID_AMOUNT;
				case INVALID_PRICE -> INVALID_PRICE;
				case INVALID_BLOCK -> INVALID_BLOCK;
				case NO_PERMISSION -> NO_PERMISSION;
				case NO_SHOPS_AVAILABLE -> NO_SHOPS_AVAILABLE;
			};
		}
	}

	public Shops(Plugin plugin) {
		this.plugin = plugin;
		this.shopDataAccessor = new ShopDataAccessor(plugin);
		this.ownerDataAccessor = new OwnerDataAccessor(plugin);
	}

	public boolean isShop(ItemFrame itemframe) {
		return this.shopDataAccessor.isAdmin(itemframe);
	}

	public ShopResponse create(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isAdmin) {
		Objects.requireNonNull(itemFrame);

		if (!this.shopDataAccessor.isShop(itemFrame)) {
			ShopResponse result;
			
			if (isAdmin) {
				result = ShopResponse.from(new AdminShopCreator(this.shopDataAccessor, this.ownerDataAccessor).
					create(itemFrame, owner, amount, buyPrice, sellPrice));
			} else {
				result = ShopResponse.from(new NormalShopCreator(this.shopDataAccessor, this.ownerDataAccessor).
					create(itemFrame, owner, amount, buyPrice, sellPrice));
			}

			this.getAt(itemFrame).ifPresent(Shop::startParticles);

			return result;
		} else {
			return ShopResponse.ALREADY_A_SHOP;
		}
	}

	public ShopResponse removeAt(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		if (this.shopDataAccessor.isShop(itemFrame)) {
			this.getAt(itemFrame).ifPresent(Shop::stopParticles);
			this.shopDataAccessor.clear(itemFrame);

			return ShopResponse.SHOP_REMOVED;
		} else {
			return ShopResponse.NOT_A_SHOP;
		}
	}

	public Optional<Shop> getAt(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		if (this.shopDataAccessor.isShop(itemFrame)) {
			Shop shop;

			if (this.shopDataAccessor.isAdmin(itemFrame)) {
				shop = new AdminShop(itemFrame, this.shopDataAccessor, this.plugin);
			} else {
				shop =  new NormalShop(itemFrame, this.shopDataAccessor, this.plugin);
			}

			return Optional.of(shop);
		} else {

			return Optional.empty();
		}
	}
}
