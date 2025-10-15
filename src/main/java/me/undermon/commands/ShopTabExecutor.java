/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import java.util.Locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.shop.ShopRepository;
import me.undermon.undrlib.commands.CommandTabExecutor;
import net.milkbowl.vault.economy.Economy;

public final class ShopTabExecutor extends CommandTabExecutor {
	private Messages messages;
	private Configuration configuration;

	public ShopTabExecutor(ShopRepository shopRepository, Configuration configuration, Messages messages, Economy economy) {
		this.configuration = configuration;
		this.messages = messages;

		this.setDefault(new PlayerShopCreate(shopRepository, messages, configuration, economy), Permissions.CREATE_PLAYER_SHOP::has);

		this.add(new ServerShopCreate(shopRepository, messages), Permissions.CREATE_SERVER_SHOP::has);
		
		this.add(new ShopEdit(shopRepository, messages), sender -> Permissions.CREATE_PLAYER_SHOP.has(sender) || Permissions.CREATE_SERVER_SHOP.has(sender));

		this.add(
			new ShopRemove(shopRepository, this.messages),
			sender -> Permissions.CREATE_PLAYER_SHOP.has(sender) || Permissions.CREATE_SERVER_SHOP.has(sender)
		);

		this.add(new ShopReload(this.configuration, messages), Permissions.RELOAD_FILES::has);
		this.add(new ShopPrice(messages, economy, configuration), Permissions.BUTIKO_COMMAND::has);
	}

	@Override
	protected void onFailure(CommandSender sender) {
		if (sender instanceof Player player) {
			sender.sendMessage(this.messages.shopCommandUsage(player.locale()));
		} else {
			sender.sendMessage(this.messages.shopCommandUsage(Locale.getDefault()));
		}
	}
}
