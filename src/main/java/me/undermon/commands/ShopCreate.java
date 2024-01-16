package me.undermon.commands;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;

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

	private enum SPAWN_RESULT {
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

	private final SPAWN_RESULT validate(Player player, ItemFrame itemFrame, double buyPrice, double sellPrice) {
		
		if (this.createPermission() != null && !player.hasPermission(this.createPermission())) {
			return SPAWN_RESULT.NO_PERMISSION;
		}

		if (this.hasShopAlreadyPresent(itemFrame)) {
		 	return SPAWN_RESULT.DUPLICATED;
		}

		if (!this.hasValidHoldingBlock(itemFrame)) {
			return SPAWN_RESULT.ILLEGAL_BLOCK;
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return SPAWN_RESULT.NO_PRODUCT;
		}

		if (buyPrice <= 0 && sellPrice <= 0) {
			return SPAWN_RESULT.NOT_BUYING_OR_SELLING;
		}

		if (buyPrice != 0 && buyPrice <= sellPrice) {
			return SPAWN_RESULT.BUY_LESS_THAN_SELL_PRICE;
		}

		if (this.feeExemptPermission() != null && !player.hasPermission(this.feeExemptPermission()) && !this.canAffordFee(player)) {
			return SPAWN_RESULT.CANNOT_AFFORD_FEE;
		}

		return SPAWN_RESULT.SUCCESS;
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
