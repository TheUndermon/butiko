package me.undermon.commands.parser;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Arguments {
	private Map<String, String> args;
	private Map<String,Boolean> flags;
	private List<String> leftover;

	public Arguments(Map<String, String> arguments, List<String> leftover, Map<String, Boolean> flags) {
		if (flags.values().contains(null)) {
			throw new IllegalArgumentException("switchs map cannot contain null values");			
		}

		this.args = arguments;
		this.flags = flags;
		this.leftover = leftover;
	}

	public Optional<String> get(String name) {
		Objects.requireNonNull(name, "parameter name is null");

		if (!this.args.containsKey(name)) {
			throw new IllegalArgumentException("unknown parameter: " + name);
		}
		
		return Optional.ofNullable(this.args.get(name));
	}

	public boolean getFlag(String name) {
		Objects.requireNonNull(name, "parameter name is null");

		if (!this.flags.containsKey(name)) {
			throw new IllegalArgumentException("unknown parameter: " + name);
		}
		
		return this.flags.get(name);
	}

	public List<String> getLeftover() {
		return List.of();
	}

	@Override
	public String toString() {
		return "Arguments [args=" + args + ", flags=" + flags + ", leftover=" + leftover + "]";
	}
}
