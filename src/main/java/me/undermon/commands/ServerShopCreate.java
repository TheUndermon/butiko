/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.shop.CreationResult;
import me.undermon.shop.ServerShop;
import me.undermon.shop.ShopRepository;
import org.bukkit.plugin.Plugin;

class ServerShopCreate extends ShopCreate {

	private final Plugin plugin;

	protected ServerShopCreate(Plugin plugin, ShopRepository shopRepository, Messages messages) {
		super("server", shopRepository, messages);
		this.plugin = plugin;
	}

	@Override
	CreationResult createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice) {
		return ServerShop.create(this.plugin, itemFrame, amount, buyPrice, sellPrice);
	}

	@Override
	boolean debitFee(Player player) {
		return true;
	}

}
