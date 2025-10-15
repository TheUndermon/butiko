/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import me.undermon.Messages;
import me.undermon.shop.ShopRepository;

public final class PlayerViewShop implements Listener {
	private Messages messages;
	private ShopRepository shopRepository;

	public PlayerViewShop(ShopRepository shopRepository , Messages messages) {
		this.shopRepository = shopRepository;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerViewsShop(PlayerItemFrameChangeEvent event) {
		if (event.getPlayer().isSneaking()) {
			return;
		}

		this.shopRepository.getShop(event.getItemFrame()).ifPresent(shop -> {
			event.setCancelled(true);
			event.getPlayer().sendActionBar(this.messages.shopDisplay(shop, event.getPlayer().locale()));
		});
	}
}
