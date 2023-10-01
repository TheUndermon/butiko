package me.undermon.shop;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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
		CLIENT_NO_SPACE;

		public boolean isSuccess() {
			return this.equals(SOLD_SUCCESFULLY) || this.equals(BOUGHT_SUCCESFULLY);
		}
	}

	public ItemFrame getItemFrame();

	public TransactionResponse buy(Player client, Economy economy);

	public TransactionResponse sell(Player client, Economy economy);

	public double buyPrice();

	public double sellPrice();

	public void setBuyPrice(double price);

	public void setSellPrice(double price);

	public int amount();

	public void setAmount(int amount);

	public int stock();

	public boolean isAdmin();

	public OfflinePlayer owner();

	public ItemStack product();

	public void startParticles();

	public void stopParticles();

	public void remove();
}
