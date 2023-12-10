package me.undermon.commands;

import org.bukkit.Material;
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

	class DuplicatedShopException extends RuntimeException {}

	class EmptyItemFrameException extends RuntimeException {}

	class IllegalAmountException extends RuntimeException {}

	class IllegalPriceException extends RuntimeException {}

	class IllegalStorageException extends RuntimeException {}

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
			itemFrame = this.getItemFrameBeingLookedAtOrThrow(player);

			this.hasValidContainerOrThrow(itemFrame, isServerShop);
			this.itemFrameHasItemOrThrow(itemFrame);

			amount = this.parseAmountOrThrow(inputs);

			if (amount <= 0 || amount > itemFrame.getItem().getMaxStackSize()) {
				amount = itemFrame.getItem().getMaxStackSize();
			}

			buyPrice = this.parsePriceOrThrow(inputs.getFlag(BUY).orElse("0"));
			sellPrice = this.parsePriceOrThrow(inputs.getFlag(SELL).orElse("0"));

			this.validPricesOrThrow(buyPrice, sellPrice);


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
			/*
			 * Server shops only requires a solid holding block, this would give the wrong
			 * information to the caller, but due to the low chance of creating a server shop 
			 * on a floting itemframe, this a problem that can be ignored for the sack of simplicity
			 */
			message = this.messages.containerNotAllowed(player.locale());

		} catch (MalformedAmountException | IllegalAmountException e) {
			message = this.messages.amountNotNumber(player.locale());

		} catch (NotBuyingOrSellingException e) {
			message = this.messages.mustBuyOrSell(player.locale());

		} catch (MalformedPriceException | IllegalPriceException e) {
			message = this.messages.priceNotAllowed(player.locale());

		} catch (InfiniteMoneyGenerationException e) {
			message = this.messages.buyPriceMustBeHigherThanSellPrice(player.locale());

		}
		
		sender.sendMessage(message);
	}

	private void itemFrameHasItemOrThrow(ItemFrame itemFrame) {
		if (itemFrame.getItem().getType() == Material.AIR) {
			throw new EmptyItemFrameException();
		}
	}

	private void hasValidContainerOrThrow(ItemFrame itemFrame, boolean isServerShop) {
		if (isServerShop && !this.shopHandler.hasValidContainerServerShop(itemFrame)) {
			throw new IllegalStorageException();
		}

		if (!isServerShop && !this.shopHandler.hasValidContainerPlayerShop(itemFrame)) {
			throw new IllegalStorageException();
		}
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

		if (buyPrice < 0 || sellPrice < 0) {
			throw new IllegalPriceException();
		}

		if (buyPrice != 0 && buyPrice <= sellPrice) {
			throw new InfiniteMoneyGenerationException();
		}
	}

	private ItemFrame getItemFrameBeingLookedAtOrThrow(Player player) {
		Entity targetEntity = player.getTargetEntity(4);

		if (targetEntity != null && targetEntity instanceof ItemFrame itemFrame) {
			return itemFrame;
		} else {
			throw new NotLookingAtItemFrameException();
		}
	}

	private int parseAmountOrThrow(Inputs inputs) {
		try {
			return Integer.parseInt(inputs.getFlag(AMOUNT).orElse("0"));
		} catch (NumberFormatException e) {
			throw new MalformedAmountException();
		}
	}

	private double parsePriceOrThrow(String price) {
		try {
			return Double.parseDouble(price.replace(",", "."));
		} catch (NumberFormatException e) {
			throw new MalformedPriceException();
		}
	}

}
