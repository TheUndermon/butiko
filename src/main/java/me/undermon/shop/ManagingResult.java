package me.undermon.shop;

import java.util.Locale;
import java.util.ResourceBundle;

import net.kyori.adventure.text.Component;

public enum ManagingResult {
	SHOP_CREATED(true),
	SHOP_FOUND(true),
	SHOP_REMOVED(true),
	VALUE_UPDATED(true),
	SHOP_NOT_FOUND,
	ALREADY_EXISTS,
	EMPTY_ITEMFRAME,
	INVALID_AMOUNT,
	NEGATIVE_PRICE,
	INVALID_CONTAINER,
	MUST_SELL_OR_BUY,
	BUY_PRICE_TOO_LOW;
	
	private boolean isSuccess = false;
	private String key = "managing.%s".formatted(this.toString().toLowerCase());

	ManagingResult () {}

	ManagingResult (boolean isSuccess) {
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
