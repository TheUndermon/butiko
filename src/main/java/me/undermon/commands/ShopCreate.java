package me.undermon.commands;

import java.util.Optional;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.Messages.Message;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
import me.undermon.shop.ShopHandler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.milkbowl.vault.economy.Economy;

final class ShopCreate extends Command {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private static final String ADMIN = "admin";

	private Messages messages;
	private Economy economy;
	private Configuration configuration;
	private ShopHandler shopHandler;

	protected ShopCreate(ShopHandler shopHandler, Messages messages, Economy economy, Configuration configuration) {
		super("create");
		this.shopHandler = shopHandler;

		this.messages = messages;
		this.economy = economy;
		this.configuration = configuration;

		this.addFlag(BUY);
		this.addFlag(SELL);
		this.addFlag(AMOUNT);
		this.addSwitch(ADMIN, sender -> sender.hasPermission("butiko.admin"));

	}

	@Override
	public void onCommand(CommandSender sender, Inputs inputs) {
		Player player = (Player) sender;
		ItemFrame itemFrame;

		try {
			itemFrame = (ItemFrame) player.getTargetEntity(4);
		} catch (ClassCastException e) {
			Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale()));
			sender.sendMessage(message);
			
			return;
		}

		Optional<String> possibleBuyPrice = inputs.getFlag(BUY);
		Optional<String> possibleSellPrice = inputs.getFlag(SELL);

		if (possibleBuyPrice.isEmpty() && possibleSellPrice.isEmpty()) {
			Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_BUY_OR_SELL, player.locale()));
			sender.sendMessage(message);
		}

		boolean isAdmin = sender.hasPermission(ShopTabExecutor.ADMIN_SHOP_CREATE_PERMISSION) && inputs.getSwitch(ADMIN);

		int amount;
		double buyPrice;
		double sellPrice;

		try {
			amount = Integer.parseInt(inputs.getFlag(AMOUNT).orElse("1"));
		} catch (NullPointerException | NumberFormatException e) {
			Component message = Component.text("the amount is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);

			return;
		}

		try {
			buyPrice = Double.parseDouble(possibleBuyPrice.orElse("0"));
		} catch (NullPointerException | NumberFormatException e) {
			Component message = Component.text("the buy price is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);
			
			return;
		}

		try {
			sellPrice = Double.parseDouble(possibleSellPrice.orElse("0"));
		} catch (NullPointerException | NumberFormatException e) {
			Component message = Component.text("the sell price is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);
			
			return;
		}

		if (!ShopCreate.isValidPrice(buyPrice, sellPrice)) {
			Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_INVALID_PRICE, player.locale()));
			sender.sendMessage(message);

			return;
		}

		if (isAdmin) {
			this.shopHandler.createServerShop(itemFrame, player, amount, buyPrice, sellPrice);
		} else {
			this.shopHandler.createPlayerShop(itemFrame, player, amount, buyPrice, sellPrice);
		}

		
		player.sendMessage(ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_SHOP_CREATED, player.locale())));
	}

	static boolean isValidPrice(double buy, double sell) {
		boolean hasAtLeastOnePrice = Math.max(0, buy) + Math.max(0, sell) > 0;
		boolean hasNoNegativePrice = !(buy < 0 && sell < 0);
		boolean noInfiniteMoney = buy == 0 || buy > sell;

		return hasNoNegativePrice && hasAtLeastOnePrice && noInfiniteMoney;
	}
}
