package me.undermon.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.commands.ShopSpawner.SPAWN_RESULT;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
import me.undermon.shop.ShopHandler;
import net.milkbowl.vault.economy.Economy;

final class ShopCreate extends Command {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private static final String SERVER = "server";

	private Messages messages;
	private final PlayerShopSpawner playerShopSpawner;
	private final ServerShopSpawner serverShopSpawner;

	protected ShopCreate(ShopHandler shopHandler, Messages messages, Economy economy, Configuration configuration) {
		super("create");

		this.messages = messages;

		this.playerShopSpawner = new PlayerShopSpawner(shopHandler, configuration, economy);
		this.serverShopSpawner = new ServerShopSpawner(shopHandler);

		this.addFlag(BUY);
		this.addFlag(SELL);
		this.addFlag(AMOUNT);
		this.addSwitch(SERVER, Permissions.CREATE_SERVER_SHOP::has);

	}

	@Override
	public void onCommand(CommandSender sender, Inputs inputs) {
		Player player = (Player) sender;
		ItemFrame itemFrame = this.getItemFrameBeingLookedAt(player);
		int amount = this.parseAmount(inputs.getFlag(AMOUNT).orElse("0"));
		double buyPrice = this.parsePrice(inputs.getFlag(BUY).orElse("0"));
		double sellPrice = this.parsePrice(inputs.getFlag(SELL).orElse("0"));
		boolean isServerShop = inputs.getSwitch(SERVER) && Permissions.CREATE_SERVER_SHOP.has(sender);

		if (itemFrame == null) {
			player.sendMessage(this.messages.notLookingAtItemFrame(player.locale()));

			return;
		}

		SPAWN_RESULT result;
	
		if (isServerShop) {
			result = this.serverShopSpawner.spawn(player, itemFrame, amount, buyPrice, sellPrice);
		} else {
			result = this.playerShopSpawner.spawn(player, itemFrame, amount, buyPrice, sellPrice);
		}

		switch (result) {
			case SUCCESS:
				player.sendMessage(this.messages.shopCreated(player.locale()));
				break;

			case BUY_LESS_THAN_SELL_PRICE:
				player.sendMessage(this.messages.buyPriceMustBeHigherThanSellPrice(player.locale()));
				break;

			case CANNOT_AFFORD_FEE:
				player.sendMessage(this.messages.cannotAffordFee(player.locale(), "0"));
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
