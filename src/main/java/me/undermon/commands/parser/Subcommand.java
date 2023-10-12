package me.undermon.commands.parser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.MissingArgumentException;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.UnrecognizedOptionException;
import org.bukkit.command.CommandSender;

import me.undermon.commands.parser.ParsingResult.ParsingResultType;

public abstract class Subcommand {
	private static final char VALUE_SEPARATOR = ' ';
	private static final DefaultParser PARSER = new DefaultParser();
	private String name;
	private Options options = new Options();
	private List<String> positionalOptions = new ArrayList<>();
	private Map<String, BiFunction<CommandSender, String, List<String>>> autocompleters = new HashMap<>();
	private Map<String, Function<CommandSender, Boolean>> optionIsAvailable = new HashMap<>();

	protected Subcommand(String name) {
		this.name = name;
	}

	protected String getName() {
		return this.name;
	}

	protected void addPositional(String name, BiFunction<CommandSender, String, List<String>> autocompleter) {
		if (this.positionalOptions.contains(name)) {
			throw new IllegalArgumentException("Duplicated parameter name: " + name);
		}

		this.positionalOptions.add(name);
		this.autocompleters.put(name, autocompleter);
	}

	protected void addNamed(String name, BiFunction<CommandSender, String, List<String>> autocompleter,
		Function<CommandSender, Boolean> isParameterAvailable) {

		this.options.addOption(Option.builder(name).valueSeparator(VALUE_SEPARATOR).hasArg(true).build());
		this.autocompleters.put(name, autocompleter);
		this.optionIsAvailable.put(name, isParameterAvailable);
	}

	protected void addNamed(String name, BiFunction<CommandSender, String, List<String>> autocompleter) {
		this.addNamed(name, autocompleter, sender -> true);
	}

	protected void addFlag(String name, Function<CommandSender, Boolean> isSwitchAvailable) {
		this.options.addOption(Option.builder(name).valueSeparator(VALUE_SEPARATOR).hasArg(false).build());
		this.optionIsAvailable.put(name, isSwitchAvailable);
	}

	protected void addFlag(String name) {
		this.addFlag(name, sender -> true);
	}

	List<String> getCompletition(CommandSender sender, String[] arguments) {
		List<String> args = Arrays.asList(arguments);
		List<String> suggestions = new ArrayList<>();

		String previousArgument = (args.size() - 1 >= 1) ? args.get(args.size() - 2).replaceFirst("-", "") : "";
		boolean previousArgIsFlag = this.options.hasOption(previousArgument) && this.options.getOption(previousArgument).hasArg();
		String currentArgument = (args.size() - 1 >= 0) ? args.get(args.size() - 1) : "";

		if (previousArgIsFlag && this.optionIsAvailable.get(previousArgument).apply(sender)) {

			return this.autocompleters.get(previousArgument).apply(sender, currentArgument);
		} else {

			suggestions.addAll(getPositionalCompletitions(sender, args));
		}

		if (hasInvalidFlags(args)) {
			return new ArrayList<>();
		}

		suggestions.addAll(this.options.getOptions().stream().
			filter(option -> this.optionIsAvailable.get(option.getOpt()).apply(sender)).
			map(option -> "-" + option.getOpt()).
			toList());
		suggestions.removeAll(args);			

		suggestions.removeIf(arg -> !arg.startsWith(currentArgument));
		return suggestions;
	}

	private List<String> getPositionalCompletitions(CommandSender sender, List<String> args) {
		String currentArgument = (args.size() - 1 >= 0) ? args.get(args.size() - 1) : "";

		if (!this.positionalOptions.isEmpty() && !args.isEmpty()) {
			try {
				CommandLine result = PARSER.parse(this.options, args.toArray(new String[args.size()]));

				int currentPositional = (int) result.getArgList().stream().filter(t -> !t.isBlank()).count();

				return this.autocompleters.get(this.positionalOptions.get(currentPositional)).apply(sender, currentArgument);

			} catch (IndexOutOfBoundsException | ParseException e) {
				// Expected exceptions. Do nothing.
				return List.of();
			} catch (Exception e) {
				// Catch and print unexpected exceptions.
				e.printStackTrace();
				return List.of();
			}
		} else {
			return List.of();
		}
	}

	private boolean hasInvalidFlags(List<String> args) {
		List<String> argsWithoutLast = args.subList(0, (args.size() - 1 >= 1) ? args.size() - 1 : 0);

		for (String arg : argsWithoutLast) {
			if (arg.startsWith("-") && !this.options.hasOption(arg)) {
				return true;
			}
		}

		return false;
	}

	boolean execute(CommandSender sender, String[] args) {
		CommandLine parsed = null;
		
		Map<String, String> argsMap = new HashMap<>();
		Map<String, Boolean> switchsMap = new HashMap<>();

		this.options.getOptions().forEach(opt -> {
			if (opt.hasArg()) {
				argsMap.put(opt.getOpt(), null);
			} else {
				switchsMap.put(opt.getOpt(), false);
			}
		});

		this.positionalOptions.forEach(opt -> {
			argsMap.put(opt, null);
		});
		
		ParsingResultType type = ParsingResultType.SUCCESS;
		String option = null;

		try {
			parsed = PARSER.parse(options, args);
		} catch (UnrecognizedOptionException e) {
			type = ParsingResultType.UNKNOWN_PARAMETER;
			option = e.getOption();

		} catch (MissingArgumentException e) {
			type = ParsingResultType.PARAMETER_MISSING_ARGUMENT;
			option = e.getOption().getOpt();
		} catch (ParseException e) {
			// Print unexpected exceptions
			e.printStackTrace();
		}

		
		if (parsed != null) {
			for (Option opt : parsed.getOptions()) {
				if (opt.hasArg()) {
					argsMap.put(opt.getOpt(), opt.getValue());
				} else {
					switchsMap.put(opt.getOpt(), parsed.hasOption(opt));
				}
			}

			for (int i = 0; i < args.length; i++) {
				for (String opt : parsed.getArgList()) {
					
				}
			}
			
		}

		return this.onCommand(sender, new Arguments(argsMap, List.of(), switchsMap), new ParsingResult(type, Optional.ofNullable(option)));
	}

	protected abstract boolean onCommand(CommandSender sender, Arguments arguments, ParsingResult parsingResult);

}
