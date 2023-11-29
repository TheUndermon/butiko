package me.undermon.shop;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;

final class ServerShop extends Shop {

	protected ServerShop(Plugin plugin, ItemFrame itemFrame, OfflinePlayer owner, ItemStack product, double buyPrice, double sellPrice) {
		super(plugin, itemFrame, owner, product, buyPrice, sellPrice, true);
	}

	@Override
	protected boolean hasValidHoldingBlock() {
		return ServerShop.isHolderBlockValid(this.itemFrame);
	}

	public static boolean isHolderBlockValid(ItemFrame itemFrame) {
		return Shop.getBlockHolding(itemFrame).isSolid();
	}

	@Override
	protected int onStock() {
		return Integer.MAX_VALUE;
	}

	@Override
	protected Transaction onBuy(Player client, Economy economy) {
		EconomyResponse response = economy.withdrawPlayer(client, this.buyPrice);

		if (response.type == ResponseType.SUCCESS) {
			
			if (Shop.capacityOf(client.getInventory().getStorageContents(), this.product) < this.product.getAmount()) {
				economy.depositPlayer(client, this.sellPrice());
				
				return Transaction.CLIENT_INSUFFICIENT_SPACE;
			} else {
				client.getInventory().addItem(this.product());
				return Transaction.BOUGHT_SUCCESFULLY;
			}

		} else {

			return Transaction.UNKNOWN_FAILURE;
		}
	}

	@Override
	protected Transaction onSell(Player client, Economy economy) {
		if (economy.depositPlayer(client, this.sellPrice).type == ResponseType.SUCCESS) {
			client.getInventory().removeItem(this.product);

			return Transaction.SOLD_SUCCESFULLY;
		} else {

			return Transaction.UNKNOWN_FAILURE;
		}
	}

}
