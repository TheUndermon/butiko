package me.undermon.shop.admin;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.BaseShop;
import me.undermon.shop.ShopDataAccessor;
import me.undermon.shop.Utils;
import me.undermon.shop.exceptions.ShopInvalidStateException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;

public final class AdminShop extends BaseShop {

	private static final Sound SELL_SOUND = Sound.sound(Key.key("entity.item_frame.add_item"), Sound.Source.NEUTRAL, 1F, 1F);
	private static final Sound BUY_SOUND = Sound.sound(Key.key("entity.item_frame.remove_item"), Sound.Source.NEUTRAL, 1F, 1F);

	public AdminShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		super(itemFrame, shopDataAccessor, plugin);
	}

	@Override
	protected boolean isShopContainerValid() {
		return Utils.getBlockHolding(this.itemFrame).isSolid();
	}

	@Override
	public TransactionResponse buy(Player client, Economy economy) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		if (this.buyPrice() == 0) {
			return TransactionResponse.SELL_ONLY;
		}

		if (!economy.has(client, this.buyPrice())) {
			return TransactionResponse.CLIENT_NO_FUNDS;
		}

		EconomyResponse response = economy.withdrawPlayer(client, this.buyPrice());

		if (response.type == ResponseType.SUCCESS) {
			
			if (Utils.capacityOf(client.getInventory().getStorageContents(), this.product()) < this.amount()) {
				economy.depositPlayer(client, this.sellPrice());
				
				return TransactionResponse.CLIENT_NO_SPACE;
			} else {
				client.getInventory().addItem(this.product());
				this.itemFrame.getWorld().playSound(BUY_SOUND, this.itemFrame);
				return TransactionResponse.BOUGHT_SUCCESFULLY;
			}

		} else {

			return TransactionResponse.UNKNOWN_FAILURE;
		}
	}

	
	@Override
	public TransactionResponse sell(Player client, Economy economy) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		if (this.sellPrice() == 0) {
			return TransactionResponse.BUY_ONLY;
		}

		if (!client.getInventory().containsAtLeast(this.product(), this.amount())) {
			return TransactionResponse.CLIENT_NO_ITEM;
		}

		if (economy.depositPlayer(client, this.sellPrice()).type == ResponseType.SUCCESS) {
			client.getInventory().removeItem(this.product());
			this.itemFrame.getWorld().playSound(SELL_SOUND, this.itemFrame);

			return TransactionResponse.SOLD_SUCCESFULLY;
		} else {

			return TransactionResponse.UNKNOWN_FAILURE;
		}
	}
	
	@Override
	public int stock() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return Integer.MAX_VALUE;
	}
}
