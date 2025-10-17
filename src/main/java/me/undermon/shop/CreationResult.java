/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.shop;

import java.util.Optional;

public record CreationResult(CreationStatus status, Optional<Shop> shop) {
	
	public enum CreationStatus {
		NOT_BUYING_OR_SELLING,
		BUY_LESS_THAN_SELL_PRICE,
		NO_PRODUCT,
		SUPPORT_BLOCK_NOT_ALLOWED,
		SUCCESS
	}
	
	public boolean isSuccess() {
			return this.status == CreationStatus.SUCCESS;
	}
	
	public static CreationResult success(Shop shop) {
		return new CreationResult(CreationStatus.SUCCESS, Optional.of(shop));
	}
	
	public static CreationResult buyLessThanSellPrice() {
		return new CreationResult(CreationStatus.BUY_LESS_THAN_SELL_PRICE, Optional.empty());
	}
	
	public static CreationResult noProduct() {
		return new CreationResult(CreationStatus.NO_PRODUCT, Optional.empty());
	}
	
	public static CreationResult supportBlockNotAllowed() {
		return new CreationResult(CreationStatus.SUPPORT_BLOCK_NOT_ALLOWED, Optional.empty());
	}
	
	public static CreationResult notBuyingOrSelling() {
		return new CreationResult(CreationStatus.NOT_BUYING_OR_SELLING, Optional.empty());
	}
}
