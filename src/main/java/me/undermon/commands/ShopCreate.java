package me.undermon.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import com.palmergames.bukkit.towny.utils.ShopPlotUtil;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.Messages.Message;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
import me.undermon.shop.ShopHandler;
import me.undermon.shop.exceptions.EmptyItemFrameException;
import me.undermon.shop.exceptions.IllegalAmountException;
import me.undermon.shop.exceptions.IllegalPriceException;
import me.undermon.shop.exceptions.IllegalStorageException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;

final class ShopCreate extends Command {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private static final String ADMIN = "admin";

	private Messages messages;
	private Economy economy;
	private Configuration configuration;
	private ShopHandler shopHandler;
	private boolean townyIsPresent;

	class MalformedAmountException extends RuntimeException {}

	class MalformedSellPriceException extends RuntimeException {}

	class NotLookingAtItemFrameException extends RuntimeException {}

	class MalformedBuyPriceException extends RuntimeException {}

	class NotBuyingOrSellingException extends RuntimeException {}
	
	class InfiniteMoneyGenerationException extends RuntimeException {}
	
	class CannotAffordShopException extends RuntimeException {}

	class IllegalLocationException extends RuntimeException {}

	protected ShopCreate(ShopHandler shopHandler, Messages messages, Economy economy, Configuration configuration, boolean townyIsPresent) {
		super("create");
		this.shopHandler = shopHandler;

		this.messages = messages;
		this.economy = economy;
		this.configuration = configuration;
		this.townyIsPresent = townyIsPresent;

		this.addFlag(BUY);
		this.addFlag(SELL);
		this.addFlag(AMOUNT);
		this.addSwitch(ADMIN, sender -> sender.hasPermission("butiko.admin"));

	}

	@Override
	public void onCommand(CommandSender sender, Inputs inputs) {
		boolean isServerShop = inputs.getSwitch(ADMIN) && Permissions.CREATE_SERVER_SHOP.has(sender);
		Player player = (Player) sender;
		ItemFrame itemFrame;
		int amount;
		double buyPrice;
		double sellPrice;

		Component message;

		try {
			itemFrame = this.getItemFrameBeingLookedAt(player);
			amount = this.parseAmount(inputs);
			buyPrice = this.parseBuyPrice(inputs);
			sellPrice = this.parseSellPrice(inputs);

			this.validPricesOrThrow(buyPrice, sellPrice);

			if (amount == 0) {
				amount = itemFrame.getItem().getMaxStackSize();
			}

			this.shopHandler.getShop(itemFrame).ifPresent(shop -> this.shopHandler.remove(shop));

			if (isServerShop) {
				this.shopHandler.createServerShop(itemFrame, player, amount, buyPrice, sellPrice);
			} else {
				this.createPlayerShop(player, itemFrame, amount, buyPrice, sellPrice);
			}

			message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_SHOP_CREATED, player.locale()));
	
		} catch (NotLookingAtItemFrameException e) {
			message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale()));

		} catch (MalformedAmountException e) {
			message = Component.text("the amount is not a number").color(NamedTextColor.YELLOW);

		} catch (MalformedBuyPriceException e) {
			 message = Component.text("the buy price is not a number").color(NamedTextColor.YELLOW);

		} catch (MalformedSellPriceException e) {
			message = Component.text("the sell price is not a number").color(NamedTextColor.YELLOW);

		} catch (IllegalStorageException e) {
			message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_INVALID_CONTAINER, player.locale()));

		} catch (EmptyItemFrameException e) {
			message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_EMPTY_ITEMFRAME, player.locale()));

		} catch (IllegalAmountException e) {
			message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_INVALID_AMOUNT, player.locale()));

		} catch (NotBuyingOrSellingException e) {
			message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_BUY_OR_SELL, player.locale()));
			
		} catch (IllegalPriceException e) {
			message = ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_INVALID_PRICE, player.locale()));
		
		} catch (InfiniteMoneyGenerationException e) {
			message = Component.text("buy price must be higher than the sell price").color(NamedTextColor.YELLOW);
		
		} catch (CannotAffordShopException e) {
			message = Component.text("you can't afford to create a shop").color(NamedTextColor.YELLOW);

		} catch (IllegalLocationException e) {
			message = Component.text("you can't create a shop here").color(NamedTextColor.YELLOW);
		}
		
		sender.sendMessage(message);
	}

	private void createPlayerShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice) {

		if (this.townyIsPresent && this.configuration.townyOnlyInShopPlots()) {
			if (!ShopPlotUtil.doesPlayerHaveAbilityToEditShopPlot(player, itemFrame.getLocation())) {
				throw new IllegalLocationException();
			}
		}

		if (!Permissions.NO_CREATION_FEE.has(player)) {
			EconomyResponse withdrawFromPlayer = this.economy.withdrawPlayer(player, this.configuration.getCreatePrice());

			if (withdrawFromPlayer.type != ResponseType.SUCCESS) {
				throw new CannotAffordShopException();
			}
		}

		this.shopHandler.createPlayerShop(itemFrame, player, amount, buyPrice, sellPrice);

	}

	private void validPricesOrThrow(double buyPrice, double sellPrice) {
		if (buyPrice == 0 && sellPrice == 0) {
			throw new NotBuyingOrSellingException();
		}

		if (buyPrice != 0 && buyPrice < sellPrice) {
			throw new IllegalAmountException();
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
