package me.undermon.shop.results;

import java.util.List;

import net.kyori.adventure.text.Component;

public record TransactionResult(TransactionResultType type, List<Component> args) {

	public boolean isSuccess() {
		return type.isSuccess();
	}

	public String translationKey() {
		return this.type.translationKey();
	}

	public static TransactionResult boughtSuccesfully(Component... args) {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of(args));
	}

	public static TransactionResult soldSuccesfully(Component... args) {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of(args));
	}

	public static TransactionResult buyOnly() {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of());
	}

	public static TransactionResult sellOnly() {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of());
	}

	public static TransactionResult noStock() {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of());
	}

	public static TransactionResult shopNoFunds() {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of());
	}

	public static TransactionResult shopNoSpace() {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of());
	}

	public static TransactionResult clientNoFunds() {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of());
	}

	public static TransactionResult clientNoSpace() {
		return new TransactionResult(TransactionResultType.BOUGHT_SUCCESFULLY, List.of());
	}
}
