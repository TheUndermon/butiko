/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.listeners;

import java.util.Locale;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction;
import me.undermon.Messages;
import me.undermon.shop.IllegalShopException;
import me.undermon.shop.Shop;
import me.undermon.shop.Shop.Transaction;
import me.undermon.shop.ShopRepository;
import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.Economy;

public final class PlayerTransacation implements Listener {
	private Economy economy;
	private Messages messages;
	private ShopRepository shopRepository;

	public PlayerTransacation(ShopRepository shopRepository , Economy economy, Messages messages) {
		this.shopRepository = shopRepository;
		this.economy = economy;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onTransaction(PlayerItemFrameChangeEvent event) {
		Player client = event.getPlayer();

		if (!client.isSneaking()) {
			return;
		}

		this.shopRepository.getShop(event.getItemFrame()).ifPresent(shop -> {
			event.setCancelled(true);
			Transaction response;
			
			try {
				if (event.getAction() == ItemFrameChangeAction.REMOVE) {
					response = shop.sell(client, economy);
				} else {
					response = shop.buy(client, economy);
				}

				client.sendActionBar(this.getMessageFor(response, shop, client.locale()));

			} catch (IllegalShopException e) {
				this.shopRepository.remove(shop);
			}
		});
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
			case UNKNOWN_FAILURE -> this.messages.transactionFailed(locale);
		};
	}

}
