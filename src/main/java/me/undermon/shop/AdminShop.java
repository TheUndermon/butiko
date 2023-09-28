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

	public AdminShop(ItemFrame itemFrame) {
		this.itemFrame = Objects.requireNonNull(itemFrame);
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

		return ShopDataAccessor.buyPrice(itemFrame);
	}

	@Override
	public double sellPrice() {
		this.validShopOrThrow();

		return ShopDataAccessor.sellPrice(itemFrame);
	}

	@Override
	public void setBuyPrice(double price) {
		this.validShopOrThrow();

		ShopDataAccessor.setBuyPrice(price, itemFrame);
	}

	@Override
	public void setSellPrice(double price) {
		this.validShopOrThrow();

		ShopDataAccessor.setSellPrice(price, itemFrame);
	}

	@Override
	public int amount() {
		this.validShopOrThrow();

		return ShopDataAccessor.amount(itemFrame);
	}

	@Override
	public ManagingResult setAmount(int amount) {
		this.validShopOrThrow();

		ShopDataAccessor.setAmount(amount, itemFrame);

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

		return true;
	}

	@Override
	public OfflinePlayer owner() {
		this.validShopOrThrow();

		return ShopDataAccessor.owner(itemFrame);
	}

	@Override
	public ItemStack product() {
		this.validShopOrThrow();

		return this.itemFrame.getItem().asQuantity(ShopDataAccessor.amount(itemFrame));
	}

	@Override
	public void remove() {
		this.validShopOrThrow();

		this.stopParticles();
		ShopDataAccessor.clear(itemFrame);
	}

	@Override
	public void startParticles() {
		this.validShopOrThrow();

		int id = ShopParticle.start(this.itemFrame);
		ShopDataAccessor.setParticleId(id, itemFrame);
	}

	@Override
	public void stopParticles() {
		this.validShopOrThrow();

		ShopParticle.stop(ShopDataAccessor.particleId(itemFrame));
	}

	@Override
	public String toString() {
		return ShopUtil.print(this);
	}

	public static ManagingResult createAt(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		if (ShopDataAccessor.isShop(itemFrame)) {
			return ManagingResult.alreadyExists(null);
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return ManagingResult.emptyItemFrame();
		}

		if (!ShopUtil.isValidAmount(itemFrame.getItem(), amount)) {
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
