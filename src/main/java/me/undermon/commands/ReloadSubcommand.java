package me.undermon.commands;

import java.util.List;

import me.undermon.commands.parser.BaseSubcommand;

public class ReloadSubcommand extends BaseSubcommand {

	protected ReloadSubcommand() {
		super("reload");

		this.addPositional("config",t -> List.of("something.yml"));
		this.addPositional("template",t -> List.of("something.template"));
		this.addPositional("executor",t -> List.of("some executor"));

	}

	@Override
	public boolean onCommand() {
		System.out.println("RELOAD");
		return true;
	}
	
}
