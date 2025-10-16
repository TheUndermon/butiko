/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.shop;

public record TransactionResult(TransactionStatus status, Shop shop) {

public enum TransactionStatus {
		SOLD_SUCCESFULLY,
		BOUGHT_SUCCESFULLY,
		BUY_ONLY,
		SELL_ONLY,
		SHOP_INSUFFICIENT_STOCK,
		SHOP_INSUFFICIENT_FUNDS,
		SHOP_INSUFFICIENT_SPACE,
		CLIENT_INSUFFICIENT_FUNDS,
		CLIENT_INSUFFICIENT_SPACE,
		CLIENT_INSUFFICIENT_ITEMS,
		INVALID_SHOP,
		UNKNOWN_FAILURE;
	}

	public boolean isSuccess() {
			return this.status == TransactionStatus.SOLD_SUCCESFULLY || this.status == TransactionStatus.BOUGHT_SUCCESFULLY;
	}
	
	public static TransactionResult soldSuccessfuly(Shop shop) {
			return new TransactionResult(TransactionStatus.SOLD_SUCCESFULLY, shop);
	}

	public static TransactionResult boughtSuccessfuly(Shop shop) {
			return new TransactionResult(TransactionStatus.BOUGHT_SUCCESFULLY, shop);
	}

	public static TransactionResult buyOnly(Shop shop) {
			return new TransactionResult(TransactionStatus.BUY_ONLY, shop);
	}
	
	public static TransactionResult sellOnly(Shop shop) {
			return new TransactionResult(TransactionStatus.SELL_ONLY, shop);
	}
	
	public static TransactionResult shopInsufficientFunds(Shop shop) {
			return new TransactionResult(TransactionStatus.SHOP_INSUFFICIENT_FUNDS, shop);
	}
	
	public static TransactionResult shopInsufficientStock(Shop shop) {
			return new TransactionResult(TransactionStatus.SHOP_INSUFFICIENT_STOCK, shop);
	}
	
	public static TransactionResult shopInsufficientSpace(Shop shop) {
			return new TransactionResult(TransactionStatus.SHOP_INSUFFICIENT_SPACE, shop);
	}
	
	public static TransactionResult clientInsufficientFunds(Shop shop) {
			return new TransactionResult(TransactionStatus.CLIENT_INSUFFICIENT_FUNDS, shop);
	}
	
	public static TransactionResult clientInsufficientItems(Shop shop) {
			return new TransactionResult(TransactionStatus.CLIENT_INSUFFICIENT_ITEMS, shop);
	}
	
	public static TransactionResult clientInsufficientSpace(Shop shop) {
			return new TransactionResult(TransactionStatus.CLIENT_INSUFFICIENT_SPACE, shop);
	}
	
	public static TransactionResult invalidShop(Shop shop) {
			return new TransactionResult(TransactionStatus.INVALID_SHOP, shop);
	}
	
	public static TransactionResult unknownFailure(Shop shop) {
			return new TransactionResult(TransactionStatus.UNKNOWN_FAILURE, shop);
	}
}
