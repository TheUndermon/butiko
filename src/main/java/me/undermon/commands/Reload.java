package me.undermon.commands;

import org.bukkit.command.CommandSender;

import me.undermon.Configuration;
import me.undermon.commands.parser.Arguments;
import me.undermon.commands.parser.ParsingResult;
import me.undermon.commands.parser.Subcommand;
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
		if (sender.hasPermission("butiko.reload")) {
			this.configuration.reload();
			this.messages.reload();

			
		} else {


		}

		return true;
	}
	
}
