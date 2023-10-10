package me.undermon.commands.parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;

public abstract class BaseSubcommand {
	private static final char VALUE_SEPARATOR = ' ';
	private static final DefaultParser PARSER = new DefaultParser();
	private String name;
	private Options options = new Options();
	private List<String> positionalOptions = new ArrayList<>();
	private Map<String, Function<String, ?>> converters = new HashMap<>();
	private Map<String, Function<String, List<String>>> autocompleters = new HashMap<>();
	private Map<String, Parameter<?>> parameters = new HashMap<>();

	private record Parameter<T>(String name, UnaryOperator<String> autocompleter, Function<String, T> converter) {

	}

	protected BaseSubcommand(String name) {
		this.name = name;
	}

	protected String getName() {
		return this.name;
	}

	protected <T> void addPositional(String name, Function<String, List<String>> autocompleter, Function<String, T> converter) {
		if (this.positionalOptions.contains(name)) {
			throw new IllegalArgumentException();
		}

		this.positionalOptions.add(name);
		this.converters.put(name, converter);
		this.autocompleters.put(name, autocompleter);
	}

	protected void addFlag(String name, Function<String, List<String>> autocompleter) {
		this.options.addOption(Option.builder(name).valueSeparator(VALUE_SEPARATOR).hasArg(true).build());
		this.autocompleters.put(name, autocompleter);
	}

	protected void addSwitch(String name) {
		this.options.addOption(Option.builder(name).valueSeparator(VALUE_SEPARATOR).hasArg(false).build());
	}

	boolean execute(List<String> list) {
/* 		try {
			CommandLine result = PARSER.parse(options, args);

			result.getArgList();

		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} */



		return this.onCommand();
	}

	List<String> getCompletition(List<String> args) {
		String currentArgument = (args.size() - 1 >= 0) ? args.get(args.size() - 1) : "";
		String previousArgument = (args.size() - 1 >= 1) ? args.get(args.size() - 2) : "";
		
		if (this.positionalOptions.contains(previousArgument)) {

			return this.autocompleters.get(previousArgument).apply(currentArgument);
		} else if (this.options.hasOption(previousArgument) && this.options.getOption(previousArgument).hasArg()) {

			return this.autocompleters.get(previousArgument.replaceFirst("-", "")).apply(currentArgument);
		} else {
			List<String> suggestions = new ArrayList<>();
			suggestions.addAll(this.positionalOptions);
			suggestions.addAll(this.options.getOptions().stream().map(option -> "-" + option.getOpt()).toList());
			suggestions.removeAll(args);			

			return suggestions;	
		}
	}

	protected abstract boolean onCommand();
	
}
