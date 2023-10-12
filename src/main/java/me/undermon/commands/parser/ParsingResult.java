package me.undermon.commands.parser;

import java.util.Optional;

public final record ParsingResult(ParsingResultType type, Optional<String> parameter) {
	public enum ParsingResultType {
		SUCCESS,
		PARAMETER_MISSING_ARGUMENT,
		UNKNOWN_PARAMETER
	}

	public boolean isSuccess() {
		return this.type() == ParsingResultType.SUCCESS;
	}

	static ParsingResult success(String parameter) {
		return new ParsingResult(ParsingResultType.SUCCESS, Optional.ofNullable(parameter));
	}

	static ParsingResult missingArgument(String parameter) {
		return new ParsingResult(ParsingResultType.PARAMETER_MISSING_ARGUMENT, Optional.ofNullable(parameter));
	}

	static ParsingResult unknownParameter(String parameter) {
		return new ParsingResult(ParsingResultType.UNKNOWN_PARAMETER, Optional.ofNullable(parameter));
	}
}
