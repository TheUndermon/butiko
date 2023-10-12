package me.undermon.commands.parser;

import java.util.Optional;

public class Arguments {

	Arguments() {
		
	}
	
	public Optional<String> get(String name) {
		return Optional.empty();
	}

	public boolean getSwitch(String name) {
		return false;
	}
}
