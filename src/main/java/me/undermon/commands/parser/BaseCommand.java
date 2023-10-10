package me.undermon.commands.parser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

public abstract class BaseCommand implements TabExecutor {
	private Map<String, BaseSubcommand> subcommands = new HashMap<>();
	private BaseSubcommand defaultSubcommand;

	protected void addSubcommand(BaseSubcommand subcommand) {
		String subcommandName = subcommand.getName();

		if (this.subcommands.containsKey(subcommandName)) {
			throw new IllegalArgumentException("Duplicated subcommand name: " + subcommandName);
		}

		this.subcommands.put(subcommandName, subcommand);
	}

	protected void setDefaultSubcommand(BaseSubcommand subcommand) {
		this.defaultSubcommand = subcommand;
	}

	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
		String currentArgument = args[0];

		if (this.subcommands.containsKey(currentArgument) && args.length > 1) {
			return this.subcommands.get(currentArgument).getCompletition(skipFirstElement(args));
		}

		if (this.defaultSubcommand != null) {
			List<String> completition = this.defaultSubcommand.getCompletition(skipFirstElement(args));
			completition.addAll(this.subcommands.keySet());

			return completition.stream().filter(arg -> arg.startsWith(currentArgument)).toList();
		}

		if (args.length > 1) {
			return List.of();
		} else {
			return this.subcommands.keySet().stream().
				filter(arg -> arg.toLowerCase().startsWith(currentArgument)).
				toList();
		}
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		String subcommand = (args.length > 0) ? args[0] : "";

		if (this.subcommands.containsKey(subcommand)) {
			return this.subcommands.get(subcommand).execute(skipFirstElement(args));
		}

		if (this.defaultSubcommand != null) {
			return this.defaultSubcommand.execute(skipFirstElement(args));
		}

		return false;
	}

	private static List<String> skipFirstElement(String[] args) {
		return Stream.of(args).skip(1).collect(Collectors.toList());
	}
}
