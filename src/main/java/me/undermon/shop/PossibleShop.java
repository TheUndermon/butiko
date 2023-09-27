package me.undermon.shop;

public final record PossibleShop(ManagingResult response, Shop shop) {

	public boolean isSuccess() {
		return response.isSuccess();
	}
}
