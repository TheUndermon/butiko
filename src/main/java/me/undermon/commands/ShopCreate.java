package me.undermon.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import com.palmergames.bukkit.towny.utils.ShopPlotUtil;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
import me.undermon.shop.ShopHandler;
import me.undermon.shop.exceptions.EmptyItemFrameException;
import me.undermon.shop.exceptions.IllegalAmountException;
import me.undermon.shop.exceptions.IllegalPriceException;
import me.undermon.shop.exceptions.IllegalStorageException;
import net.kyori.adventure.text.Component;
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

	class MalformedPriceException extends RuntimeException {}

	class NotLookingAtItemFrameException extends RuntimeException {}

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
		this.addSwitch(ADMIN, Permissions.CREATE_SERVER_SHOP::has);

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
			buyPrice = this.parsePrice(inputs.getFlag(BUY).orElse("0"));
			sellPrice = this.parsePrice(inputs.getFlag(SELL).orElse("0"));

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

			message = this.messages.shopCreated(player.locale());
	
		} catch (NotLookingAtItemFrameException e) {
			message = this.messages.notLookingAtItemFrame(player.locale());

		} catch (EmptyItemFrameException e) {
			message = this.messages.emptyItemFrame(player.locale());

		} catch (CannotAffordShopException e) {
			message = this.messages.cannotAffordFee(player.locale(), this.economy.format(this.configuration.getCreateFee()));

		} catch (IllegalLocationException e) {
			message = this.messages.townyNotShopPlot(player.locale());

		} catch (IllegalStorageException e) {
			message = this.messages.invalidShopContainer(player.locale());

		} catch (MalformedAmountException | IllegalAmountException e) {
			message = this.messages.invalidAmount(player.locale());

		} catch (NotBuyingOrSellingException e) {
			message = this.messages.mustBuyOrSell(player.locale());

		} catch (MalformedPriceException | IllegalPriceException e) {
			message = this.messages.invalidPrice(player.locale());

		} catch (InfiniteMoneyGenerationException e) {
			message = this.messages.buyPriceMustBeHigherThanSellPrice(player.locale());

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
			EconomyResponse withdrawFromPlayer = this.economy.withdrawPlayer(player, this.configuration.getCreateFee());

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
			throw new InfiniteMoneyGenerationException();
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

	private double parsePrice(String price) {
		try {
			return Double.parseDouble(price.replace(",", "."));
		} catch (NumberFormatException e) {
			throw new MalformedPriceException();
		}
	}

}
