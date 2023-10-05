package me.undermon.shop;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.ShopCreator.ShopCreationResponse;
import me.undermon.shop.admin.AdminShop;
import me.undermon.shop.admin.AdminShopCreator;
import me.undermon.shop.exceptions.ShopInvalidItemframeException;
import me.undermon.shop.exceptions.ShopInvalidPersistenceException;
import me.undermon.shop.normal.NormalShop;
import me.undermon.shop.normal.NormalShopCreator;

public class Shops {
	private final Plugin plugin;
	private final ShopDataAccessor shopDataAccessor;

	public enum ShopResponse {
		SHOP_CREATED,
		SHOP_REMOVED,
		ALREADY_A_SHOP,
		NOT_A_SHOP,
		EMPTY_ITEMFRAME,
		INVALID_AMOUNT,
		INVALID_PRICE,
		INVALID_BLOCK;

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
			};
		}
	}

	public Shops(Plugin plugin) {
		this.plugin = plugin;
		this.shopDataAccessor = new ShopDataAccessor(plugin);
	}

	public boolean isShop(ItemFrame itemframe) {
		return this.shopDataAccessor.hasShopData(itemframe);
	}

	public ShopResponse create(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isAdmin) {
		Objects.requireNonNull(itemFrame);

		if (!this.shopDataAccessor.hasShopData(itemFrame)) {
			ShopResponse result;
			
			if (isAdmin) {
				result = ShopResponse.from(new AdminShopCreator(this.shopDataAccessor).
					create(itemFrame, owner, amount, buyPrice, sellPrice));
			} else {
				result = ShopResponse.from(new NormalShopCreator(this.shopDataAccessor).
					create(itemFrame, owner, amount, buyPrice, sellPrice));
			}

			this.getAt(itemFrame).ifPresent(this::initialize);

			return result;
		} else {
			return ShopResponse.ALREADY_A_SHOP;
		}
	}

	public ShopResponse removeAt(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		if (this.shopDataAccessor.hasAnyShopData(itemFrame)) {
			this.getAt(itemFrame).ifPresent(this::deinitialize);

			this.shopDataAccessor.clear(itemFrame);

			return ShopResponse.SHOP_REMOVED;
		} else {
			return ShopResponse.NOT_A_SHOP;
		}
	}

	public Optional<Shop> getAt(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		if (this.shopDataAccessor.hasShopData(itemFrame)) {
			Shop shop;

			if (this.shopDataAccessor.isAdmin(itemFrame).get()) {
				shop = new AdminShop(itemFrame, this.shopDataAccessor, this.plugin);
			} else {
				shop =  new NormalShop(itemFrame, this.shopDataAccessor, this.plugin);
			}

			return Optional.of(shop);
		} else {

			return Optional.empty();
		}
	}

	public void initialize(Shop shop) {
		BaseShop baseShop = (BaseShop) shop;

		try {
			baseShop.startParticles();
		} catch (ShopInvalidItemframeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void deinitialize(Shop shop) {
		BaseShop baseShop = (BaseShop) shop;

		try {
			baseShop.stopParticles();
		} catch (ShopInvalidPersistenceException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
