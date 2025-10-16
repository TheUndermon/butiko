/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.shop;

import java.util.Optional;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.bukkit.Server;

public final class ServerShop extends Shop {

	protected ServerShop(Plugin plugin, ItemFrame itemFrame, ItemStack product, double buyPrice, double sellPrice) {
		super(plugin, itemFrame, product, buyPrice, sellPrice);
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
	protected TransactionResult onBuy(Player client, Economy economy) {
		EconomyResponse withdrawFromClient = economy.withdrawPlayer(client, this.buyPrice);

		if (withdrawFromClient.type == ResponseType.SUCCESS) {			
			client.getInventory().addItem(this.product());

			return TransactionResult.boughtSuccessfuly(this);
		} else {
			return TransactionResult.unknownFailure(this);
		}
	}

	@Override
	protected TransactionResult onSell(Player client, Economy economy) {
		EconomyResponse depositToClient = economy.depositPlayer(client, this.sellPrice);

		if (depositToClient.type == ResponseType.SUCCESS) {
			client.getInventory().removeItem(this.product);

			return TransactionResult.soldSuccessfuly(this);
		} else {

			return TransactionResult.unknownFailure(this);
		}
	}

	@Override
	public boolean isOwner(Object object) {
		return (object instanceof Server);
	}

	@Override
	protected Object getOwner() {
		return null;
	}

	@Override
	public Optional<String> getOwnerName() {
		return Optional.empty(); 
	}

}
