package me.undermon.commands.parser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
			return this.subcommands.get(currentArgument).getCompletition(sender, skipFirstElementOf(args));
		}

		if (this.defaultSubcommand != null) {
			List<String> completition = this.defaultSubcommand.getCompletition(sender, skipFirstElementOf(args));
			completition.addAll(this.subcommands.keySet());

			return completition.stream().filter(arg -> arg.startsWith(currentArgument)).toList();
		}

		if (args.length > 1) {
			return List.of();
		} else {
			return this.subcommands.keySet().stream().
				filter(arg -> this.subcommands.get(arg).isAvailable(sender)).
				filter(arg -> arg.toLowerCase().startsWith(currentArgument)).
				toList();
		}
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		String subcommand = (args.length > 0) ? args[0] : "";

		boolean isAvailableToSender = this.subcommands.get(subcommand).isAvailable(sender);

		if (this.subcommands.containsKey(subcommand) && isAvailableToSender) {
			return this.subcommands.get(subcommand).execute(sender, skipFirstElementOf(args));
		}

		if (this.defaultSubcommand != null && isAvailableToSender) {
			return this.defaultSubcommand.execute(sender, skipFirstElementOf(args));
		}

		return false;
	}

	private static String[] skipFirstElementOf(String[] args) {
		return Stream.of(args).skip(1).toArray(String[]::new);
	}
}
