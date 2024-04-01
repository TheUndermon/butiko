/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.shop.PlayerShop;
import me.undermon.shop.ShopHandler;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;

class PlayerShopCreate extends ShopCreate {

	private ShopHandler shopHandler;
	private Economy economy;
	private Configuration configuration;

	protected PlayerShopCreate(ShopHandler shopHandler, Messages messages, Configuration configuration, Economy economy) {
		super("player", messages);
		this.shopHandler = shopHandler;
		this.configuration = configuration;
		this.economy = economy;
	}

	@Override
	String createPermission() {
		return Permissions.CREATE_PLAYER_SHOP.getNode();
	}

	@Override
	String feeExemptPermission() {
		return Permissions.PLAYER_SHOP_NO_FEE.getNode();
	}

	@Override
	void createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice) {
		this.shopHandler.createPlayerShop(itemFrame, player, amount, buyPrice, sellPrice);
	}

	@Override
	boolean hasValidHoldingBlock(ItemFrame itemFrame) {
		return PlayerShop.isHolderBlockValid(itemFrame);
	}

	@Override
	boolean canAffordFee(Player player) {
		EconomyResponse withdrawFromPlayer = this.economy.withdrawPlayer(player, this.configuration.getCreateFee());

		return withdrawFromPlayer.type == ResponseType.SUCCESS;
	}

	@Override
	boolean hasShopAlreadyPresent(ItemFrame itemFrame) {
		return this.shopHandler.getShop(itemFrame).isPresent();
	}
	
}
