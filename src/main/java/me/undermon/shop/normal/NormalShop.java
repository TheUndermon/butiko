package me.undermon.shop.normal;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.BaseShop;
import me.undermon.shop.Shop;
import me.undermon.shop.ShopDataAccessor;
import me.undermon.shop.Shop.TransactionResponse;
import me.undermon.shop.exceptions.ShopInvalidStateException;
import net.milkbowl.vault.economy.Economy;

public final class NormalShop extends BaseShop {

	public NormalShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		super(itemFrame, shopDataAccessor, plugin);
	}

	@Override
	public TransactionResponse buy(Player client, Economy economy) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return TransactionResponse.NO_STOCK;
	}

	@Override
	public TransactionResponse sell(Player client, Economy economy) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return TransactionResponse.NO_STOCK;
	}

	@Override
	public int stock() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return 0;
	}

	@Override
	protected boolean isShopContainerValid() {
		return true;
	}
}
