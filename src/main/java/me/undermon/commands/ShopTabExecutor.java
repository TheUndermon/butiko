package me.undermon.commands;

import java.util.Locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.komandilo.CommandTabExecutor;
import me.undermon.shop.ShopHandler;
import net.milkbowl.vault.economy.Economy;

public final class ShopTabExecutor extends CommandTabExecutor {
	private Messages messages;
	private Configuration configuration;
	private Economy economy;

	public ShopTabExecutor(ShopHandler shopHandler, Configuration configuration, Messages messages, Economy economy) {
		this.configuration = configuration;
		this.messages = messages;
		this.economy = economy;

		this.add(new ShopCreate(shopHandler, this.messages, this.economy, this.configuration), ShopTabExecutor::canViewCreateOrRemoveCommands);
		this.add(new ShopRemove(shopHandler, this.messages), ShopTabExecutor::canViewCreateOrRemoveCommands);
		this.add(new ShopReload(this.configuration, messages), Permissions.RELOAD_FILES::has);
		this.add(new ShopPrice(messages, economy, configuration), Permissions.VIEW_SHOP_PRICE::has);
	}

	private static boolean canViewCreateOrRemoveCommands(CommandSender sender) {
		return sender instanceof Player && (Permissions.CREATE_PLAYER_SHOP.has(sender) || Permissions.CREATE_SERVER_SHOP.has(sender));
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
