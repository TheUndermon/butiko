package me.undermon.shop.results;

public enum ManagingResultType {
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

	ManagingResultType () {}

	ManagingResultType (boolean isSuccess) {
		this.isSuccess = isSuccess;
	}

	public boolean isSuccess() {
		return isSuccess;
	}

	protected String translationKey() {
		return this.key;
	}
}
