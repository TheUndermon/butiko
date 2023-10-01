package me.undermon.shop;

import java.util.Objects;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import net.milkbowl.vault.economy.Economy;

abstract class BaseShop implements Shop {
	private final ItemFrame itemFrame;
	private final ShopDataAccessor accessor;
	private final Plugin plugin;

	BaseShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		this.itemFrame = Objects.requireNonNull(itemFrame);
		this.accessor = shopDataAccessor;
		this.plugin = plugin;
	}

	private void validShopOrThrow() {
		if (!this.accessor.isShop(itemFrame)) {
			throw new IllegalStateException();
		}
	}

	@Override
	public ItemFrame getItemFrame() {
		return this.itemFrame;
	}

	@Override
	public TransactionResponse buy(Player client, Economy economy) {
		this.validShopOrThrow();

		return TransactionResponse.NO_STOCK;
	}

	@Override
	public TransactionResponse sell(Player client, Economy economy) {
		this.validShopOrThrow();

		return TransactionResponse.NO_STOCK;
	}

	@Override
	public double buyPrice() {
		this.validShopOrThrow();

		return this.accessor.buyPrice(itemFrame);
	}

	@Override
	public double sellPrice() {
		this.validShopOrThrow();

		return this.accessor.sellPrice(itemFrame);
	}

	@Override
	public void setBuyPrice(double price) {
		this.validShopOrThrow();

		this.accessor.setBuyPrice(price, itemFrame);
	}

	@Override
	public void setSellPrice(double price) {
		this.validShopOrThrow();

		this.accessor.setSellPrice(price, itemFrame);
	}

	@Override
	public int amount() {
		this.validShopOrThrow();

		return this.accessor.amount(itemFrame);
	}

	@Override
	public void setAmount(int amount) {
		this.validShopOrThrow();

		this.accessor.setAmount(amount, itemFrame);
	}

	@Override
	public int stock() {
		this.validShopOrThrow();

		return Integer.MAX_VALUE;
	}

	@Override
	public boolean isAdmin() {
		this.validShopOrThrow();

		return this.accessor.isAdmin(this.itemFrame);
	}

	@Override
	public OfflinePlayer owner() {
		this.validShopOrThrow();

		return this.accessor.owner(itemFrame);
	}

	@Override
	public ItemStack product() {
		this.validShopOrThrow();

		return this.itemFrame.getItem().asQuantity(this.accessor.amount(itemFrame));
	}

	@Override
	public void startParticles() {
		this.validShopOrThrow();

		int id = ShopParticle.start(itemFrame, this.plugin);
		this.accessor.setParticleId(id, itemFrame);
	}

	@Override
	public void stopParticles() {
		this.validShopOrThrow();

		ShopParticle.stop(this.accessor.particleId(itemFrame));
	}

	@Override
	public String toString() {
		return "shop[admin=%s, owner=%s, product=%s, amount=%s, buy=%s, sell=%s]".formatted(
			this.accessor.isAdmin(itemFrame),
			this.accessor.owner(itemFrame),
			this.product(),
			this.accessor.amount(itemFrame),
			this.accessor.buyPrice(itemFrame),
			this.accessor.sellPrice(itemFrame));
	}
}
