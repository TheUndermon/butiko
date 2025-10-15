/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction;
import me.undermon.Messages;
import me.undermon.shop.Shop.Transaction;
import me.undermon.shop.ShopRepository;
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

		this.shopRepository.getShop(event.getItemFrame()).ifPresent((var shop) -> {
			event.setCancelled(true);
			
			boolean isLeftClick = event.getAction() == ItemFrameChangeAction.REMOVE;
			var response = (isLeftClick) ? shop.sell(client, economy) : shop.buy(client, economy);


			client.sendActionBar(this.messages.getMessageFor(response, shop, client.locale()));

			if (response == Transaction.INVALID_SHOP) {
				this.shopRepository.remove(shop);
			}
		});
	}
}
