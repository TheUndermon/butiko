/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.listeners;

import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.hanging.HangingBreakEvent;

import me.undermon.shop.ShopRepository;

public final class ShopFrameDestroyed implements Listener {
	private ShopRepository shopRepository;

	public ShopFrameDestroyed(ShopRepository shopRepository) {
		this.shopRepository = shopRepository;
	}

	@EventHandler(ignoreCancelled = true)
	public void removeOnFrameBreak(HangingBreakEvent event) {
		if (event.getEntity() instanceof ItemFrame itemFrame) {
			this.shopRepository.getShop(itemFrame).ifPresent(this.shopRepository::remove);
		}
	}
}
