package me.undermon.shop;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import net.kyori.adventure.text.Component;

public record TransactionResult(TransactionResultType type, List<Component> args) {

	public boolean isSuccess() {
		return type.isSuccess();
	}

	public Component message(Locale locale) {
		String translatedMessage = ResourceBundle.getBundle("butiko", locale).getString(type.translationKey());

		return Component.text(MessageFormat.format(translatedMessage, args));
	}

	protected static final class Builder {
		private TransactionResultType withType;
		private List<Component> withArgs = new ArrayList<>();
		
		public Builder(TransactionResultType type) {
			this.withType = type;
		}

		public static Builder boughtSuccesfully() {
			return new Builder(TransactionResultType.BOUGHT_SUCCESFULLY);
		}

		public static Builder soldSuccesfully() {
			return new Builder(TransactionResultType.SOLD_SUCCESFULLY);
		}
	
		public static Builder buyOnly() {
			return new Builder(TransactionResultType.BUY_ONLY);
		}

		public static Builder sellOnly() {
			return new Builder(TransactionResultType.SELL_ONLY);
		}

		public static Builder noStock() {
			return new Builder(TransactionResultType.NO_STOCK);
		}

		public static Builder shopNoFunds() {
			return new Builder(TransactionResultType.SHOP_NO_FUNDS);
		}

		public static Builder shopNoSpace() {
			return new Builder(TransactionResultType.SHOP_NO_SPACE);
		}

		public static Builder clientNoFunds() {
			return new Builder(TransactionResultType.CLIENT_NO_FUNDS);
		}

		public static Builder clientNoSpace() {
			return new Builder(TransactionResultType.CLIENT_NO_SPACE);
		}

		public Builder addArg(Component arg) {
			this.withArgs.add(arg);

			return this;
		}

		public TransactionResult build() {
			return new TransactionResult(this.withType, this.withArgs);
		}
	}
}
