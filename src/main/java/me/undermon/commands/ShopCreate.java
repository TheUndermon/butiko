package me.undermon.commands;

import java.util.List;
import java.util.Optional;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.komandilo.Inputs;
import me.undermon.komandilo.Command;
import me.undermon.shop.Shops;
import me.undermon.shop.Shops.ShopResponse;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.milkbowl.vault.economy.Economy;

final class ShopCreate extends Command {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private static final String ADMIN = "admin";

	private Messages messages;
	private Shops shops;
	private Economy economy;
	private Configuration configuration;

	protected ShopCreate(Messages messages, Shops shops, Economy economy, Configuration configuration) {
		super("create");

		this.messages = messages;
		this.shops = shops;
		this.economy = economy;
		this.configuration = configuration;

		this.addFlag(BUY);
		this.addFlag(SELL);
		this.addFlag(AMOUNT);
		this.addSwitch(ADMIN, sender -> sender.hasPermission("butiko.admin"));

	}

	@Override
	public boolean onCommand(CommandSender sender, Inputs inputs) {
		Player player = (Player) sender;
		Entity target = player.getTargetEntity(4);

		if (!(target instanceof ItemFrame)) {
			Component message = ShopHandler.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale()));
			sender.sendMessage(message);

			return true;
		}

		Optional<String> possibleBuyPrice = inputs.getFlag(BUY);
		Optional<String> possibleSellPrice = inputs.getFlag(SELL);

		if (possibleBuyPrice.isEmpty() && possibleSellPrice.isEmpty()) {
			Component message = ShopHandler.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_BUY_OR_SELL, player.locale()));
			sender.sendMessage(message);

			return true;
		}

		boolean isAdmin = sender.hasPermission(ShopHandler.ADMIN_SHOP_CREATE_PERMISSION) && inputs.getSwitch(ADMIN);

		int amount;
		double buyPrice;
		double sellPrice;

		try {
			amount = Integer.parseInt(inputs.getFlag(AMOUNT).orElse("1"));
		} catch (NullPointerException | NumberFormatException e) {
			Component message = Component.text("the amount is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);

			return true;
		}

		try {
			buyPrice = Double.parseDouble(possibleBuyPrice.orElse("0"));
		} catch (NullPointerException | NumberFormatException e) {
			Component message = Component.text("the buy price is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);

			return true;
		}

		try {
			sellPrice = Double.parseDouble(possibleSellPrice.orElse("0"));
		} catch (NullPointerException | NumberFormatException e) {
			Component message = Component.text("the sell price is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);

			return true;
		}

		ShopResponse result = shops.create((ItemFrame) target, player, amount, buyPrice, sellPrice, isAdmin);
		
		player.sendMessage(ShopHandler.MINI_MESSAGE.deserialize(this.messages.get(result, player.locale())));
		return true;
	}
}
