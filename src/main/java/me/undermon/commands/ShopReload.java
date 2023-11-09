package me.undermon.commands;

import java.util.Locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.komandilo.Inputs;
import me.undermon.komandilo.Command;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;

final class ShopReload extends Command {

	private Configuration configuration;
	private Messages messages;

	protected ShopReload(Configuration configuration, Messages messages) {
		super("reload");
		this.configuration = configuration;
		this.messages = messages;
	}

	@Override
	protected boolean onCommand(CommandSender sender, Inputs arguments) {
		this.configuration.reload();
		this.messages.reload();

		if (sender instanceof Player player) {
			sender.sendMessage(ShopHandler.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_RELOADED, player.locale())));
		} else {
			sender.sendMessage(ShopHandler.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_RELOADED, Locale.getDefault())));
		}

		return true;
	}
	
}
