package me.undermon.shop;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import me.undermon.shop.exceptions.ShopInvalidStateException;
import net.milkbowl.vault.economy.Economy;

public interface Shop {

	public enum TransactionResponse {
		SOLD_SUCCESFULLY,
		BOUGHT_SUCCESFULLY,
		BUY_ONLY,
		SELL_ONLY,
		NO_STOCK,
		SHOP_NO_FUNDS,
		SHOP_NO_SPACE,
		CLIENT_NO_FUNDS,
		CLIENT_NO_SPACE,
		CLIENT_NO_ITEM,
		UNKNOWN_FAILURE;

		public boolean isSuccess() {
			return this.equals(SOLD_SUCCESFULLY) || this.equals(BOUGHT_SUCCESFULLY);
		}
	}

	public ItemFrame getItemFrame() throws ShopInvalidStateException;

	public TransactionResponse buy(Player client, Economy economy) throws ShopInvalidStateException;

	public TransactionResponse sell(Player client, Economy economy) throws ShopInvalidStateException;

	public double buyPrice() throws ShopInvalidStateException;

	public double sellPrice() throws ShopInvalidStateException;

	public void setBuyPrice(double price) throws ShopInvalidStateException;

	public void setSellPrice(double price) throws ShopInvalidStateException;

	public int amount() throws ShopInvalidStateException;

	public void setAmount(int amount) throws ShopInvalidStateException;

	public int stock() throws ShopInvalidStateException;

	public boolean isAdmin() throws ShopInvalidStateException;

	public OfflinePlayer owner() throws ShopInvalidStateException;

	public ItemStack product() throws ShopInvalidStateException;
}
