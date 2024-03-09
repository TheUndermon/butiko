package me.undermon.commands;

import org.bukkit.command.CommandSender;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.undrlib.commands.Command;
import me.undermon.undrlib.commands.Inputs;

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

		sender.sendMessage(this.messages.filesReloaded(Messages.localeOf(sender)));
	}
	
}
