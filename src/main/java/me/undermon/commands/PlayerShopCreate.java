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
import me.undermon.shop.CreationResult;
import me.undermon.shop.PlayerShop;
import me.undermon.shop.ShopRepository;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.bukkit.plugin.Plugin;

class PlayerShopCreate extends ShopCreate {
	private final Economy economy;
	private final Configuration configuration;
	private final Plugin plugin;

	protected PlayerShopCreate(Plugin plugin, ShopRepository shopRepository, Messages messages, Configuration configuration, Economy economy) {
		super("player", shopRepository, messages);
		this.plugin = plugin;
		this.configuration = configuration;
		this.economy = economy;
	}

	@Override
	CreationResult createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice) {
		return PlayerShop.create(plugin, itemFrame, player, amount, buyPrice, sellPrice);
	}

	@Override
	boolean debitFee(Player player) {
		return this.economy.withdrawPlayer(player, this.configuration.getCreateFee()).type == ResponseType.SUCCESS;
	}
	
}
