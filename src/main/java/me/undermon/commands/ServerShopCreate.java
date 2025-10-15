/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.shop.ServerShop;
import me.undermon.shop.ShopRepository;

class ServerShopCreate extends ShopCreate {

	private ShopRepository shopRepository;

	protected ServerShopCreate(ShopRepository shopRepository, Messages messages) {
		super("server", messages);
		this.shopRepository = shopRepository;
	}

	@Override
	String createPermission() {
		return Permissions.CREATE_SERVER_SHOP.getNode();
	}

	@Override
	String feeExemptPermission() {
		return null;
	}

	@Override
	void createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice) {
		this.shopRepository.createServerShop(itemFrame, amount, buyPrice, sellPrice);
	}

	@Override
	boolean hasValidHoldingBlock(ItemFrame itemFrame) {
		return ServerShop.isHolderBlockValid(itemFrame);
	}

	@Override
	boolean canAffordFee(Player player) {
		return true;
	}

	@Override
	boolean hasShopAlreadyPresent(ItemFrame itemFrame) {
		return this.shopRepository.getShop(itemFrame).isPresent();
	}
}
