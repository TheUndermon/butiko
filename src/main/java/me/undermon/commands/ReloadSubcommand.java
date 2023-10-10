package me.undermon.commands;

import java.util.List;

import me.undermon.commands.parser.Subcommand;

public class ReloadSubcommand extends Subcommand {

	protected ReloadSubcommand() {
		super("reload");

		this.addPositional("config",t -> List.of(), Integer::parseInt);
	}

	@Override
	public boolean onCommand() {
		System.out.println("RELOAD");
		return true;
	}
	
}
