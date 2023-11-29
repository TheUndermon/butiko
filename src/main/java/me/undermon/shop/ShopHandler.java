package me.undermon.shop;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.exceptions.EmptyItemFrameException;
import me.undermon.shop.exceptions.IllegalAmountException;
import me.undermon.shop.exceptions.IllegalPriceException;
import me.undermon.shop.exceptions.IllegalStorageException;

public final class ShopHandler {
	private final Plugin plugin;
	private final ShopDataAccessor shopDataAccessor;

	public ShopHandler(Plugin plugin) {
		this.plugin = plugin;
		this.shopDataAccessor = new ShopDataAccessor(plugin);
	}

	public void remove(Shop shop) {
		shop.stopParticles();
		this.shopDataAccessor.clear(shop.getItemFrame());
	}

	public Shop createPlayerShop(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		return this.createShop(itemFrame, owner, amount, buyPrice, sellPrice, false);
	}

	public Shop createServerShop(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		return this.createShop(itemFrame, owner, amount, buyPrice, sellPrice, true);
	}

	private Shop createShop(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isServerOwned) {
		Objects.requireNonNull(itemFrame);
		Objects.requireNonNull(owner);

		boolean hasItemInItemframe = itemFrame.isValid() && itemFrame.getItem().getType() != Material.AIR;
		boolean pricesArePositive = buyPrice > 0 || sellPrice > 0;
		boolean isValidAmount = amount >= 1 && amount <= itemFrame.getItem().getMaxStackSize();
		boolean hasValidHoldingBlock = (isServerOwned) ? ServerShop.isHolderBlockValid(itemFrame) : PlayerShop.isHolderBlockValid(itemFrame);

		if (!hasItemInItemframe) {
			throw new EmptyItemFrameException();
		} else if (!hasValidHoldingBlock) {
			throw new IllegalStorageException();
		} else if (!pricesArePositive) {
			throw new IllegalPriceException();
		} else if (!isValidAmount) {
			throw new IllegalAmountException();	
		} else {
			this.shopDataAccessor.write(itemFrame, owner, amount, buyPrice, sellPrice, isServerOwned);
			
			Shop shop = this.getShop(itemFrame).orElseThrow();

			shop.startParticles();

			return shop;
		}
	}

	public Optional<Shop> getShop(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);
	
		Shop shop = null;
	
		if (this.shopDataAccessor.hasShopData(itemFrame)) {
			OfflinePlayer owner = this.shopDataAccessor.owner(itemFrame).orElseThrow();
			ItemStack product = itemFrame.getItem().asQuantity(this.shopDataAccessor.amount(itemFrame).orElseThrow());
			double buyPrice = this.shopDataAccessor.buyPrice(itemFrame).orElseThrow();
			double sellPrice = this.shopDataAccessor.sellPrice(itemFrame).orElseThrow();
	
			if (Boolean.TRUE.equals(this.shopDataAccessor.isServerOwned(itemFrame).orElseThrow())) {
				shop = new ServerShop(this.plugin, itemFrame, owner, product, buyPrice, sellPrice);
			} else {
				shop =  new PlayerShop(this.plugin, itemFrame, owner, product, buyPrice, sellPrice);
			}
		}
	
		return Optional.ofNullable(shop);
	}
	
}
