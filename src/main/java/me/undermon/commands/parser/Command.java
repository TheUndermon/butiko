package me.undermon.commands.parser;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Stream;

import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

public abstract class Command implements TabExecutor {
	private static final String SUBCOMMAND_CANNOT_BE_NULL = "subcommand cannot be null";
	private Map<String, Subcommand> subcommands = new HashMap<>();
	private Subcommand defaultSubcommand;
	private BiPredicate<CommandSender, String> onFailure = (sender, arg) -> false;
	private Map<String, Function<CommandSender, Boolean>> subcommandAvailability = new HashMap<>();
	private static final Function<CommandSender, Boolean> DEFAULT_AVAILABILITY = sender -> true;


	protected void addSubcommand(Subcommand subcommand, Function<CommandSender, Boolean> availability) {
		Objects.requireNonNull(subcommand, SUBCOMMAND_CANNOT_BE_NULL);

		String subcommandName = subcommand.getName();

		if (this.subcommands.containsKey(subcommandName)) {
			throw new IllegalArgumentException("Duplicated subcommand name: " + subcommandName);
		}

		this.subcommands.put(subcommandName, subcommand);
		this.subcommandAvailability.put(subcommandName, availability);
	}

	public void addSubcommand(Subcommand subcommand)  {
		this.addSubcommand(subcommand, DEFAULT_AVAILABILITY);
	}

	protected void setDefaultSubcommand(Subcommand subcommand, Function<CommandSender, Boolean> availability) {
		this.defaultSubcommand = Objects.requireNonNull(subcommand, SUBCOMMAND_CANNOT_BE_NULL);
		this.subcommandAvailability.put(subcommand.getName(), availability);
	}

	public void setDefaultSubcommand(Subcommand subcommand) {
		this.setDefaultSubcommand(subcommand, DEFAULT_AVAILABILITY);
	}

	protected void onFailure(BiPredicate<CommandSender, String> onFailure) {
		this.onFailure = Objects.requireNonNull(onFailure, "lambda cannot be null");
	}

	@Override
	public List<String> onTabComplete(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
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
				filter(arg -> this.subcommandAvailability.get(arg).apply(sender)).
				filter(arg -> arg.toLowerCase().startsWith(currentArgument)).
				toList();
		}
	}

	@Override
	public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
		String subcommand = (args.length > 0) ? args[0] : "";

		boolean isSubcommandAvailable = this.subcommandAvailability.getOrDefault(subcommand, DEFAULT_AVAILABILITY).apply(sender);

		if (this.subcommands.containsKey(subcommand) && isSubcommandAvailable) {
			return this.subcommands.get(subcommand).execute(sender, skipFirstElementOf(args));
		}

		if (this.defaultSubcommand != null && this.subcommandAvailability.get(this.defaultSubcommand.getName()).apply(sender)) {
			return this.defaultSubcommand.execute(sender, skipFirstElementOf(args));
		}

		return this.onFailure.test(sender, subcommand);
	}

	private static String[] skipFirstElementOf(String[] args) {
		return Stream.of(args).skip(1).toArray(String[]::new);
	}
}
