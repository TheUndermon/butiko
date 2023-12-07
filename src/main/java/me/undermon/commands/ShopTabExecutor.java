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

	public ShopTabExecutor(ShopHandler shopHandler, Configuration configuration, Messages messages, Economy economy, boolean townyIsPresent) {
		this.configuration = configuration;
		this.messages = messages;
		this.economy = economy;

		this.add(new ShopCreate(shopHandler, this.messages, this.economy, this.configuration, townyIsPresent), Player.class::isInstance);
		this.add(new ShopRemove(shopHandler, this.messages), Player.class::isInstance);
		this.add(new ShopReload(this.configuration, messages), Permissions.RELOAD_FILES::has);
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
