package me.undermon.shop;

import java.util.Objects;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import me.undermon.shop.results.ManagingResult;
import me.undermon.shop.results.TransactionResult;
import net.milkbowl.vault.economy.Economy;

public interface Shop {

	public TransactionResult buy(Player client, Economy economy);

	public TransactionResult sell(Player client, Economy economy);

	public double buyPrice();

	public double sellPrice();

	public void setBuyPrice(double price);

	public void setSellPrice(double price);

	public int amount();

	public ManagingResult setAmount(int amount);

	public int stock();

	public boolean isAdmin();

	public OfflinePlayer owner();

	public ItemStack product();

	public void startParticles();

	public void stopParticles();

	public void remove();

	public static boolean isShop(ItemFrame itemframe) {
		return ShopDataAccessor.isShop(itemframe);
	}

	public static ManagingResult createAt(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isAdmin) {
		Objects.requireNonNull(itemFrame);

		if (!ShopDataAccessor.isShop(itemFrame)) {
			ManagingResult result;
			
			if (isAdmin) {
				result = AdminShop.createAt(itemFrame, owner, amount, buyPrice, sellPrice);
			} else {
				result = NormalShop.createAt(itemFrame, owner, amount, buyPrice, sellPrice);
			}

			if (result.isSuccess()) {
				result.shop().startParticles();
			}
			
			return result;
		} else {
			return ManagingResult.alreadyExists(at(itemFrame).shop());
		}
	}

	public static ManagingResult removeAt(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		if (ShopDataAccessor.isShop(itemFrame)) {
			at(itemFrame).shop().stopParticles();
			ShopDataAccessor.clear(itemFrame);

			return ManagingResult.shopRemoved();
		} else {
			return ManagingResult.shopNotFound();
		}
	}

	public static ManagingResult at(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);
		
		if (ShopDataAccessor.isShop(itemFrame)) {
			Shop shop = (ShopDataAccessor.isAdmin(itemFrame)) ? new AdminShop(itemFrame) : new NormalShop(itemFrame);

			return ManagingResult.shopFound(shop);
		} else {

			return ManagingResult.shopNotFound();
		}
	}
}
