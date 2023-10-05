package me.undermon.text;

import java.util.Locale;
import java.util.ResourceBundle;

import me.undermon.shop.Shop.TransactionResponse;
import me.undermon.shop.Shops.ShopResponse;

public class Messages {
	private static final String BASE_NAME = "messages";

	public enum Message {
		SHOP_CREATED,
		SHOP_REMOVED,
		SHOP_NOT_FOUND,
		ALREADY_EXISTS,
		EMPTY_ITEMFRAME,
		INVALID_AMOUNT,
		INVALID_PRICE,
		INVALID_CONTAINER,
		BOUGHT_SUCCESFULLY,
		SOLD_SUCCESFULLY,
		BUY_ONLY,
		SELL_ONLY,
		NO_STOCK,
		SHOP_NO_FUNDS,
		SHOP_NO_SPACE,
		CLIENT_NO_FUNDS,
		CLIENT_NO_SPACE,
		CLIENT_NO_ITEM,
		MUST_LOOK_AT_ITEMFRAME,
		NO_PERMISSION,
		NO_SHOPS_AVAILABLE,
		UNKNOWN_FAILURE,
		INVALID_SHOP
	}

	private Messages() {}

	public static String get(Message entry, Locale locale) {
		return ResourceBundle.getBundle(BASE_NAME, locale).getString(entry.toString().toLowerCase());
	}

	public static String get(TransactionResponse response, Locale locale) {
		Message entry = switch (response) {
			case SOLD_SUCCESFULLY -> Message.SOLD_SUCCESFULLY;
			case BOUGHT_SUCCESFULLY -> Message.BOUGHT_SUCCESFULLY;
			case BUY_ONLY -> Message.BUY_ONLY;
			case SELL_ONLY -> Message.SELL_ONLY;
			case CLIENT_NO_FUNDS -> Message.CLIENT_NO_FUNDS;
			case CLIENT_NO_SPACE -> Message.CLIENT_NO_SPACE;
			case NO_STOCK -> Message.NO_STOCK;
			case SHOP_NO_FUNDS -> Message.SHOP_NO_FUNDS;
			case SHOP_NO_SPACE -> Message.SHOP_NO_SPACE;
			case CLIENT_NO_ITEM -> Message.CLIENT_NO_ITEM;
			case UNKNOWN_FAILURE -> Message.UNKNOWN_FAILURE;
		};
		
		return Messages.get(entry, locale);
	}

	public static String get(ShopResponse response, Locale locale) {
		Message entry = switch (response) {
			case SHOP_CREATED -> Message.SHOP_CREATED;
			case ALREADY_A_SHOP -> Message.ALREADY_EXISTS;
			case EMPTY_ITEMFRAME -> Message.EMPTY_ITEMFRAME;
			case INVALID_AMOUNT -> Message.INVALID_AMOUNT;
			case INVALID_BLOCK -> Message.INVALID_CONTAINER;
			case INVALID_PRICE -> Message.INVALID_PRICE;
			case NOT_A_SHOP -> Message.SHOP_NOT_FOUND;
			case SHOP_REMOVED -> Message.SHOP_REMOVED;
		};
		
		return Messages.get(entry, locale);
	}
}
