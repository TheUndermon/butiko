package me.undermon.commands;

import java.util.Locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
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
		Locale locale = (sender instanceof Player player) ? player.locale() : Locale.getDefault(); 
		Component message;

		if (Permissions.PLAYER_SHOP_NO_FEE.has(sender)) {
			message = this.messages.exemptFromFee(locale);
		} else {
			message = this.messages.shopFee(locale, this.economy.format(this.configuration.getCreateFee()));
		}

		sender.sendMessage(message);
	}
	
}
