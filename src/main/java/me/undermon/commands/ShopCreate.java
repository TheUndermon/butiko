/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.undrlib.commands.Command;
import me.undermon.undrlib.commands.Inputs;

abstract class ShopCreate extends Command {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private Messages messages;

	protected ShopCreate(String name, Messages messages) {
		super(name);
		this.messages = messages;

		this.addFlag(BUY);
		this.addFlag(SELL);
		this.addFlag(AMOUNT);
	}

	private enum VALIDATION {
		NOT_BUYING_OR_SELLING,
		BUY_LESS_THAN_SELL_PRICE,
		CANNOT_AFFORD_FEE,
		DUPLICATED,
		NO_PRODUCT,
		ILLEGAL_BLOCK,
		NO_PERMISSION,
		SUCCESS
	}

	abstract String createPermission();

	abstract String feeExemptPermission();

	abstract boolean hasValidHoldingBlock(ItemFrame block);

	abstract boolean canAffordFee(Player player);

	abstract boolean hasShopAlreadyPresent(ItemFrame itemFrame);

	abstract void createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice);

	private final VALIDATION validate(Player player, ItemFrame itemFrame, double buyPrice, double sellPrice) {
		
		if (this.createPermission() != null && !player.hasPermission(this.createPermission())) {
			return VALIDATION.NO_PERMISSION;
		}

		if (this.hasShopAlreadyPresent(itemFrame)) {
		 	return VALIDATION.DUPLICATED;
		}

		if (!this.hasValidHoldingBlock(itemFrame)) {
			return VALIDATION.ILLEGAL_BLOCK;
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return VALIDATION.NO_PRODUCT;
		}

		if (buyPrice <= 0 && sellPrice <= 0) {
			return VALIDATION.NOT_BUYING_OR_SELLING;
		}

		if (buyPrice != 0 && buyPrice <= sellPrice) {
			return VALIDATION.BUY_LESS_THAN_SELL_PRICE;
		}

		if (this.feeExemptPermission() != null && !player.hasPermission(this.feeExemptPermission()) && !this.canAffordFee(player)) {
			return VALIDATION.CANNOT_AFFORD_FEE;
		}

		return VALIDATION.SUCCESS;
	}

	@Override
	protected final void onCommand(CommandSender sender, Inputs inputs) {
		Player player = (Player) sender;
		ItemFrame itemFrame = this.getItemFrameBeingLookedAt(player);
		int amount = this.parseAmount(inputs.getFlag(AMOUNT).orElse("0"));
		double buyPrice = this.parsePrice(inputs.getFlag(BUY).orElse("0"));
		double sellPrice = this.parsePrice(inputs.getFlag(SELL).orElse("0"));

		if (itemFrame == null) {
			player.sendMessage(this.messages.notLookingAtItemFrame(player.locale()));

			return;
		}

		switch (this.validate(player, itemFrame, buyPrice, sellPrice)) {
			case SUCCESS:

				this.createShop(
						player,
						itemFrame,
						(amount <= 0 || amount > itemFrame.getItem().getMaxStackSize()) ? itemFrame.getItem().getMaxStackSize() : amount,
						(buyPrice < 0) ? 0 : buyPrice,
						(sellPrice < 0) ? 0 : sellPrice
				);

				player.sendMessage(this.messages.shopCreated(player.locale()));
				break;

			case BUY_LESS_THAN_SELL_PRICE:
				player.sendMessage(this.messages.buyPriceMustBeHigherThanSellPrice(player.locale()));
				break;

			case CANNOT_AFFORD_FEE:
				player.sendMessage(this.messages.cannotAffordFee(player.locale()));
				break;

			case DUPLICATED:
				player.sendMessage(this.messages.duplicatedShop(player.locale()));
				break;

			case ILLEGAL_BLOCK:
				player.sendMessage(this.messages.containerNotAllowed(player.locale()));
				break;

			case NOT_BUYING_OR_SELLING:
				player.sendMessage(this.messages.mustBuyOrSell(player.locale()));
				break;

			case NO_PERMISSION:
				player.sendMessage(this.messages.notAllowed(player.locale()));
				break;

			case NO_PRODUCT:
				player.sendMessage(this.messages.emptyItemFrame(player.locale()));
				break;
		}
		
	}

	private ItemFrame getItemFrameBeingLookedAt(Player player) {
		Entity targetEntity = player.getTargetEntity(4);

		if (targetEntity != null && targetEntity instanceof ItemFrame itemFrame) {
			return itemFrame;
		} else {
			return null;
		}
	}

	private int parseAmount(String amount) {
		try {
			return Integer.parseInt(amount);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private double parsePrice(String price) {
		try {
			return Double.parseDouble(price.replace(",", "."));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

}
