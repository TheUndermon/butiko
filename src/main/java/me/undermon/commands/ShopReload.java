package me.undermon.commands;

import java.util.Locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.komandilo.Inputs;
import me.undermon.komandilo.Command;

final class ShopReload extends Command {

	private Configuration configuration;
	private Messages messages;

	protected ShopReload(Configuration configuration, Messages messages) {
		super("reload");
		this.configuration = configuration;
		this.messages = messages;
	}

	@Override
	protected void onCommand(CommandSender sender, Inputs arguments) {
		this.configuration.reload();
		this.messages.reload();

		if (sender instanceof Player player) {
			sender.sendMessage(this.messages.filesReloaded(player.locale()));
		} else {
			sender.sendMessage(this.messages.filesReloaded(Locale.getDefault()));
		}
	}
	
}
