package me.undermon.shop;

import java.util.Objects;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import me.undermon.shop.results.ManagingResult;
import me.undermon.shop.results.TransactionResult;
import net.milkbowl.vault.economy.Economy;

final class AdminShop implements Shop {
	private ItemFrame itemFrame;
	private ShopDataAccessor data;

	public AdminShop(ItemFrame itemFrame) {
		this.itemFrame = Objects.requireNonNull(itemFrame);
		this.data = new ShopDataAccessor(itemFrame);
	}

	private void validShopOrThrow() {
		if (!ShopDataAccessor.isShop(itemFrame)) {
			throw new IllegalStateException();
		}
	}

	@Override
	public TransactionResult buy(Player client, Economy economy) {
		this.validShopOrThrow();

		return TransactionResult.noStock();
	}

	@Override
	public TransactionResult sell(Player client, Economy economy) {
		this.validShopOrThrow();

		return TransactionResult.noStock();
	}

	@Override
	public double buyPrice() {
		this.validShopOrThrow();

		return this.data.buyPrice();
	}

	@Override
	public double sellPrice() {
		this.validShopOrThrow();

		return this.data.sellPrice();
	}

	@Override
	public void setBuyPrice(double price) {
		this.validShopOrThrow();

		this.data.setBuyPrice(price);
	}

	@Override
	public void setSellPrice(double price) {
		this.validShopOrThrow();

		this.data.setSellPrice(price);
	}

	@Override
	public int amount() {
		this.validShopOrThrow();

		return this.data.amount();
	}

	@Override
	public ManagingResult setAmount(int amount) {
		this.validShopOrThrow();

		this.data.setAmount(amount);

		return ManagingResult.valueUpdated();
	}

	@Override
	public int stock() {
		this.validShopOrThrow();

		return Integer.MAX_VALUE;
	}

	@Override
	public boolean isAdmin() {
		this.validShopOrThrow();

		return this.isAdmin();
	}

	@Override
	public OfflinePlayer owner() {
		this.validShopOrThrow();

		return this.data.owner();
	}

	@Override
	public ItemStack product() {
		this.validShopOrThrow();

		return this.itemFrame.getItem().asQuantity(this.data.amount());
	}

	@Override
	public void remove() {
		this.validShopOrThrow();

		this.stopParticles();
		ShopDataAccessor.clear(itemFrame);
	}

	public void startParticles() {
		this.validShopOrThrow();

		int id = ShopParticle.start(this.itemFrame);
		this.data.setParticleId(id);
	}

	public void stopParticles() {
		this.validShopOrThrow();

		ShopParticle.stop(this.data.particleId());
	}

	public static ManagingResult createAt(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		if (ShopDataAccessor.isShop(itemFrame)) {
			return ManagingResult.alreadyExists(null);
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return ManagingResult.emptyItemFrame();
		}

		if (!ProductUtil.isValidAmount(itemFrame.getItem(), amount)) {
			return ManagingResult.invalidAmount();
		}

		if (buyPrice < 0 || sellPrice < 0) {
			return ManagingResult.negativePrice();
		}

		if (buyPrice == 0 && sellPrice == 0) {
			return ManagingResult.mustSellOrBuy();
		}

		if (sellPrice > buyPrice) {
			return ManagingResult.buyPriceTooLow();
		}

		ShopDataAccessor.write(itemFrame, owner, amount, buyPrice, sellPrice, true);

		return ManagingResult.shopCreated(new AdminShop(itemFrame));
	}
}
