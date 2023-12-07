package me.undermon.listeners;

import java.util.Locale;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction;
import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.shop.Shop;
import me.undermon.shop.Shop.Transaction;
import me.undermon.shop.ShopHandler;
import me.undermon.shop.exceptions.IllegalStorageException;
import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.Economy;

public final class PlayerTransacation implements Listener {
	private Configuration configuration;
	private Economy economy;
	private Messages messages;
	private ShopHandler shopHandler;

	public PlayerTransacation(ShopHandler shopHandler, Configuration configuration, Economy economy, Messages messages) {
		this.shopHandler = shopHandler;
		this.configuration = configuration;
		this.economy = economy;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onTransaction(PlayerItemFrameChangeEvent event) {
		Player client = event.getPlayer();

		if (!client.isSneaking()) {
			return;
		}

		this.shopHandler.getShop(event.getItemFrame()).ifPresent(shop -> {
			event.setCancelled(true);

			try {
				if (event.getAction() == ItemFrameChangeAction.REMOVE) {
					this.onLeftClick(shop, client, this.configuration.isButtonsReversed());
				} else {
					this.onRightClick(shop, client, this.configuration.isButtonsReversed());
				}
			} catch (IllegalStorageException e) {
				this.shopHandler.remove(shop);
			}
		});
	}

	private void onLeftClick(Shop shop, Player client, boolean isReversed) throws IllegalStorageException {
		if (!isReversed) {
			this.sell(shop, client);
		} else {
			this.buy(shop, client);
		}
	}

	private void onRightClick(Shop shop, Player client, boolean isReversed) throws IllegalStorageException {
		if (!isReversed) {
			this.buy(shop, client);
		} else {
			this.sell(shop, client);
		}
	}

	private void sell(Shop shop, OfflinePlayer client) throws IllegalStorageException {
		Player player = client.getPlayer();

		Transaction response = shop.sell(player, economy);

		player.sendActionBar(this.getMessageFor(response, shop, player.locale()));
	}

	private void buy(Shop shop, OfflinePlayer client) throws IllegalStorageException {
		Player player = client.getPlayer();

		Transaction response = shop.buy(player, economy);

		player.sendActionBar(this.getMessageFor(response, shop, player.locale()));
	}

	private Component getMessageFor(Transaction transaction, Shop shop, Locale locale) {
		return switch (transaction) {
			case BOUGHT_SUCCESFULLY -> this.messages.boughtSuccesfully(shop, locale);
			case SOLD_SUCCESFULLY -> this.messages.soldSuccesfully(shop, locale);
			case BUY_ONLY -> this.messages.shopOnlyBuys(locale);
			case SELL_ONLY -> this.messages.shopOnlySells(locale);
			case CLIENT_INSUFFICIENT_FUNDS -> this.messages.clientInsuffientFunds(locale);
			case CLIENT_INSUFFICIENT_ITEMS -> this.messages.clientInsuffientItems(locale);
			case CLIENT_INSUFFICIENT_SPACE -> this.messages.clientInsuffientSpace(locale);
			case SHOP_INSUFFICIENT_FUNDS -> this.messages.shopInsuffientFunds(locale);
			case SHOP_INSUFFICIENT_SPACE -> this.messages.shopInsuffientSpace(locale);
			case SHOP_INSUFFICIENT_STOCK -> this.messages.shopInsuffientItems(locale);
			case UNKNOWN_FAILURE -> this.messages.transactionUnknownFailure(locale);
		};
	}

}
