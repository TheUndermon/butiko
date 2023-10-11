package me.undermon.commands.parser;

public record ParsingResult(ParsingResultType type, String parameter) {
	enum ParsingResultType {
		SUCCESS,
		PARAMETER_MISSING_ARGUMENT,
		UNKNOWN_PARAMETER,
		MISSING_REQUIRED_PARAMETER
	}

	public boolean isSuccess() {
		return this.type() == ParsingResultType.SUCCESS;
	}

	static ParsingResult success(String parameter) {
		return new ParsingResult(ParsingResultType.SUCCESS, parameter);
	}

	static ParsingResult missingArgument(String parameter) {
		return new ParsingResult(ParsingResultType.PARAMETER_MISSING_ARGUMENT, parameter);
	}

	static ParsingResult unknownParameter(String parameter) {
		return new ParsingResult(ParsingResultType.UNKNOWN_PARAMETER, parameter);
	}

	static ParsingResult missingRequired(String parameter) {
		return new ParsingResult(ParsingResultType.MISSING_REQUIRED_PARAMETER, parameter);
	}
}
