package me.undermon.commands.parser;

public record ParsingResult(ParsingResultType type, String parameter) {
	enum ParsingResultType {
		SUCCESS,
		PARAMETER_MISSING_ARGUMENT,
		PARAMETER_NOT_KNOWN,
		REQUIRED_PARAMETER_MISSING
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
		return new ParsingResult(ParsingResultType.PARAMETER_NOT_KNOWN, parameter);
	}

	static ParsingResult missingRequired(String parameter) {
		return new ParsingResult(ParsingResultType.REQUIRED_PARAMETER_MISSING, parameter);
	}
}
