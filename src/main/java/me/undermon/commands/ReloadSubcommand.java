package me.undermon.commands;

import me.undermon.commands.parser.BaseSubcommand;
import me.undermon.commands.parser.ParsingResult;

public class ReloadSubcommand extends BaseSubcommand {

	protected ReloadSubcommand() {
		super("reload");

	}

	@Override
	protected boolean onCommand(ParsingResult parsingResult) {
		return false;
	}
	
}
