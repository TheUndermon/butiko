package me.undermon.commands;

import me.undermon.commands.parser.BaseCommand;
import me.undermon.text.Messages;

public class ButikoCommand extends BaseCommand {

	private Messages messages;

	public ButikoCommand(Messages messages) {
		this.messages = messages;

		this.setDefaultSubcommand(new ReloadSubcommand());
		this.addSubcommand(new CreateSubcommand());
	}
}
