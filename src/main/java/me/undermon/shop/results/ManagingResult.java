package me.undermon.shop.results;

import java.util.List;

import me.undermon.shop.Shop;
import net.kyori.adventure.text.Component;

public record ManagingResult(ManagingResultType type, Shop shop, List<Component> args) {

	public boolean isSuccess() {
		return type.isSuccess();
	}

	public String translationKey() {
		return this.type.translationKey();
	}

	public static ManagingResult shopCreated(Shop shop) {
		return new ManagingResult(ManagingResultType.SHOP_CREATED, shop, List.of());
	}

	public static ManagingResult shopFound(Shop shop) {
		return new ManagingResult(ManagingResultType.SHOP_FOUND, shop, List.of());
	}

	public static ManagingResult shopRemoved() {
		return new ManagingResult(ManagingResultType.SHOP_REMOVED, null, List.of());
	}

	// TODO
	public static ManagingResult valueUpdated() {
		return new ManagingResult(ManagingResultType.VALUE_UPDATED, null, List.of());
	}

	public static ManagingResult shopNotFound() {
		return new ManagingResult(ManagingResultType.SHOP_NOT_FOUND, null, List.of());
	}

	public static ManagingResult alreadyExists(Shop shop) {
		return new ManagingResult(ManagingResultType.ALREADY_EXISTS, shop, List.of());
	}

	public static ManagingResult emptyItemFrame() {
		return new ManagingResult(ManagingResultType.EMPTY_ITEMFRAME, null, List.of());
	}

	public static ManagingResult invalidAmount() {
		return new ManagingResult(ManagingResultType.INVALID_AMOUNT, null, List.of());
	}

	public static ManagingResult negativePrice() {
		return new ManagingResult(ManagingResultType.NEGATIVE_PRICE, null, List.of());
	}

	public static ManagingResult invalidContainer() {
		return new ManagingResult(ManagingResultType.INVALID_CONTAINER, null, List.of());
	}

	public static ManagingResult mustSellOrBuy() {
		return new ManagingResult(ManagingResultType.MUST_SELL_OR_BUY, null, List.of());
	}

	public static ManagingResult buyPriceTooLow() {
		return new ManagingResult(ManagingResultType.BUY_PRICE_TOO_LOW, null, List.of());
	}
}
