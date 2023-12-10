package me.undermon.shop;

public class IllegalShopException extends RuntimeException {
	
	public IllegalShopException() {
		super();
	}

	public IllegalShopException(String message) {
		super(message);
	}
}
