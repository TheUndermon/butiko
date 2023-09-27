package me.undermon.shop;

import java.util.Locale;
import java.util.ResourceBundle;

import net.kyori.adventure.text.Component;

public enum TransactionResult {
	BOUGHT_SUCCESFULLY(true),
	SOLD_SUCCESFULLY(true),
	BUY_ONLY,
	SELL_ONLY,
	NO_STOCK,
	SHOP_NO_FUNDS,
	SHOP_NO_SPACE,
	CLIENT_NO_FUNDS,
	CLIENT_NO_SPACE;

	private boolean isSuccess = false;
	private String key = "transaction.%s".formatted(this.toString().toLowerCase());

	TransactionResult () {}

	TransactionResult (boolean isSuccess) {
		this.isSuccess = isSuccess;
	}

	public boolean isSuccess() {
		return isSuccess;
	}

	public Component message(Locale locale) {
		String translatedMessage = ResourceBundle.getBundle("butiko", locale).getString(key);

		return Component.text(translatedMessage);
	}
}
