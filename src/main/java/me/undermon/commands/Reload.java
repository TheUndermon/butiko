package me.undermon.commands;

import org.bukkit.command.CommandSender;

import me.undermon.Configuration;
import me.undermon.komandilo.Arguments;
import me.undermon.komandilo.ParsingResult;
import me.undermon.komandilo.Subcommand;
import me.undermon.text.Messages;

final class Reload extends Subcommand {

	private Configuration configuration;
	private Messages messages;

	protected Reload(Configuration configuration, Messages messages) {
		super("reload");
		this.configuration = configuration;
		this.messages = messages;
	}

	@Override
	protected boolean onCommand(CommandSender sender, Arguments arguments, ParsingResult parsingResult) {
		this.configuration.reload();
		this.messages.reload();

		return true;
	}
	
}
