package me.undermon.shop.results;

public enum TransactionResultType {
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

	TransactionResultType () {}

	TransactionResultType (boolean isSuccess) {
		this.isSuccess = isSuccess;
	}

	public boolean isSuccess() {
		return isSuccess;
	}

	protected String translationKey() {
		return this.key;
	}
}
