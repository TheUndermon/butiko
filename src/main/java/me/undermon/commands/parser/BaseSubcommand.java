package me.undermon.commands.parser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

public abstract class BaseSubcommand {
	private static final char VALUE_SEPARATOR = ' ';
	private static final DefaultParser PARSER = new DefaultParser();
	private String name;
	private Options options = new Options();
	private List<String> positionalOptions = new ArrayList<>();
	private Map<String, Function<String, List<String>>> autocompleters = new HashMap<>();

	protected BaseSubcommand(String name) {
		this.name = name;
	}

	protected String getName() {
		return this.name;
	}

	protected void addPositional(String name, Function<String, List<String>> autocompleter) {
		if (this.positionalOptions.contains(name)) {
			throw new IllegalArgumentException();
		}

		this.positionalOptions.add(name);
		this.autocompleters.put(name, autocompleter);
	}

	protected void addFlag(String name, boolean isRequired, Function<String, List<String>> autocompleter) {
		this.options.addOption(Option.builder(name).required(isRequired).valueSeparator(VALUE_SEPARATOR).hasArg(true).build());
		this.autocompleters.put(name, autocompleter);
	}

	protected void addSwitch(String name) {
		this.options.addOption(Option.builder(name).valueSeparator(VALUE_SEPARATOR).hasArg(false).build());
	}

	List<String> getCompletition(String[] arguments) {
		List<String> args = Arrays.asList(arguments);
		List<String> suggestions = new ArrayList<>();

		String previousArgument = (args.size() - 1 >= 1) ? args.get(args.size() - 2) : "";
		boolean isPreviousFlag = this.options.hasOption(previousArgument) && this.options.getOption(previousArgument).hasArg();
		String currentArgument = (args.size() - 1 >= 0) ? args.get(args.size() - 1) : "";

		if (isPreviousFlag) {

			return this.autocompleters.get(previousArgument.replaceFirst("-", "")).apply(currentArgument);
		} else {

			suggestions.addAll(getPositionalCompletitions(args));
		}

		if (hasInvalidFlags(args)) {
			return List.of();
		}

		suggestions.addAll(this.options.getOptions().stream().map(option -> "-" + option.getOpt()).toList());
		suggestions.removeAll(args);			

		return suggestions.stream().filter(t -> t.startsWith(currentArgument)).toList();
	}

	private List<String> getPositionalCompletitions(List<String> args) {
		String currentArgument = (args.size() - 1 >= 0) ? args.get(args.size() - 1) : "";

		if (!this.positionalOptions.isEmpty() && !args.isEmpty()) {
			try {
				CommandLine result = PARSER.parse(this.options, args.toArray(new String[args.size()]));

				int currentPositional = (int) result.getArgList().stream().filter(t -> !t.isBlank()).count();

				return this.autocompleters.get(this.positionalOptions.get(currentPositional)).apply(currentArgument);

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

	boolean execute(String[] args) {
		return false;
	}

	protected abstract boolean onCommand(ParsingResult parsingResult);

}
