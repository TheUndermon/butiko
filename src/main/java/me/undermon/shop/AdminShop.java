package me.undermon.shop;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import net.milkbowl.vault.economy.Economy;

final class AdminShop extends Shop {

	protected AdminShop(ItemFrame itemFrame) {
		super(itemFrame);
	}

	@Override
	protected void afterBuy(Player client, Economy economy) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'afterBuy'");
	}


	@Override
	protected void afterSell(Player client, Economy economy) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'afterSell'");
	}

	@Override
	public int stock() {
		return Integer.MAX_VALUE;
	}
}
