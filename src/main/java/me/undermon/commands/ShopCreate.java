package me.undermon.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.Messages.Message;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
import me.undermon.shop.ShopHandler;
import me.undermon.shop.exceptions.EmptyItemFrameException;
import me.undermon.shop.exceptions.IllegalAmountException;
import me.undermon.shop.exceptions.IllegalStorageException;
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

	class MalformedAmountException extends RuntimeException {}

	class MalformedSellPriceException extends RuntimeException {}

	class NotLookingAtItemFrameException extends RuntimeException {}

	class MalformedBuyPriceException extends RuntimeException {}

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
		int amount;
		double buyPrice;
		double sellPrice;

		try {
			itemFrame = this.getItemFrameBeingLookedAt(player);
			amount = this.parseAmount(inputs);
			buyPrice = this.parseBuyPrice(inputs);
			sellPrice = this.parseSellPrice(inputs);
			
			if (buyPrice == 0 && sellPrice == 0) {
				Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_BUY_OR_SELL, player.locale()));
				sender.sendMessage(message);

				return;
			}

			if (buyPrice < 0 || sellPrice < 0) {
				Component message = Component.text("prices must be positive").color(NamedTextColor.YELLOW);
				sender.sendMessage(message);

				return;
			}

			if (buyPrice != 0 && buyPrice < sellPrice) {
				Component message = Component.text("buy price must be higher than the sell price").color(NamedTextColor.YELLOW);
				sender.sendMessage(message);

				return;
			}

			if (amount == 0) {
				amount = itemFrame.getItem().getMaxStackSize();
			}

			this.shopHandler.getShop(itemFrame).ifPresent(shop -> this.shopHandler.remove(shop));

			if (inputs.getSwitch(ADMIN) && sender.hasPermission(Permissions.CREATE_SERVER_SHOP.getNode())) {
				this.shopHandler.createServerShop(itemFrame, player, amount, buyPrice, sellPrice);
			} else {
				this.shopHandler.createPlayerShop(itemFrame, player, amount, buyPrice, sellPrice);
			}

			player.sendMessage(ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_SHOP_CREATED, player.locale())));
	
		} catch (NotLookingAtItemFrameException e) {
			Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale()));
			sender.sendMessage(message);

		} catch (MalformedAmountException e) {
			Component message = Component.text("the amount is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);

		} catch (MalformedBuyPriceException e) {
			Component message = Component.text("the buy price is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);

		} catch (MalformedSellPriceException e) {
			Component message = Component.text("the sell price is not a number").color(NamedTextColor.YELLOW);
			sender.sendMessage(message);

		} catch (IllegalStorageException e) {
			Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_INVALID_CONTAINER, player.locale()));
			sender.sendMessage(message);

		} catch (EmptyItemFrameException e) {
			Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_EMPTY_ITEMFRAME, player.locale()));
			sender.sendMessage(message);

		} catch (IllegalAmountException e) {
			Component message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_INVALID_AMOUNT, player.locale()));
			sender.sendMessage(message);

		}

	}

	private ItemFrame getItemFrameBeingLookedAt(Player player) {
		Entity targetEntity = player.getTargetEntity(4);

		if (targetEntity != null && targetEntity instanceof ItemFrame itemFrame) {
			return itemFrame;
		} else {
			throw new NotLookingAtItemFrameException();
		}
	}

	private int parseAmount(Inputs inputs) {
		try {
			return Integer.parseInt(inputs.getFlag(AMOUNT).orElse("0"));
		} catch (NumberFormatException e) {
			throw new MalformedAmountException();
		}
	}

	private double parseBuyPrice(Inputs inputs) {
		try {
			return parsePrice(inputs.getFlag(BUY).orElse("0"));
		} catch (NumberFormatException e) {
			throw new MalformedBuyPriceException();
		}
	}

	private double parseSellPrice(Inputs inputs) {
		try {
			return parsePrice(inputs.getFlag(SELL).orElse("0"));
		} catch (NumberFormatException e) {
			throw new MalformedSellPriceException();
		}
	}

	private double parsePrice(String price) {
		return Double.parseDouble(price.replace(",", "."));
	}

}
