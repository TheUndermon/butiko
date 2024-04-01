/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import org.bukkit.command.CommandSender;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.undrlib.commands.Command;
import me.undermon.undrlib.commands.Inputs;
import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.Economy;

public class ShopPrice extends Command {

	private static final String LABEL = "price";
	private final Messages messages;
	private final Configuration configuration;
	private final Economy economy;

	protected ShopPrice(Messages messages, Economy economy, Configuration configuration) {
		super(LABEL);
		this.messages = messages;
		this.economy = economy;
		this.configuration = configuration;
	}

	@Override
	protected void onCommand(CommandSender sender, Inputs arguments) {
		Component message;

		if (Permissions.PLAYER_SHOP_NO_FEE.has(sender)) {
			message = this.messages.exemptFromFee(Messages.localeOf(sender));
		} else {
			message = this.messages.shopFee(Messages.localeOf(sender), this.economy.format(this.configuration.getCreateFee()));
		}

		sender.sendMessage(message);
	}
	
}
