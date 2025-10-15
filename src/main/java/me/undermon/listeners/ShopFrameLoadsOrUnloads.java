/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.listeners;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;

import me.undermon.shop.Shop;
import me.undermon.shop.ShopRepository;

public final class ShopFrameLoadsOrUnloads implements Listener {

	private ShopRepository shopRepository;

	public ShopFrameLoadsOrUnloads(ShopRepository shopRepository) {
		this.shopRepository = shopRepository;
	}

	@EventHandler(ignoreCancelled = true)
	public void onShopItemFrameLoad(EntitiesLoadEvent event) {
		applyToShops(event.getEntities(), Shop::startParticles);	
	}

	@EventHandler(ignoreCancelled = true)
	public void onShopItemFrameUnload(EntitiesUnloadEvent event) {
		applyToShops(event.getEntities(), shop -> {
			shop.stopParticles();
			this.shopRepository.removeFromCache(shop);
		});
	}

	private void applyToShops(List<Entity> entities, Consumer<Shop> action) {
		entities.stream().
			filter(ItemFrame.class::isInstance).
			map(ItemFrame.class::cast).
			map(itemframe -> this.shopRepository.getShop(itemframe)).
			filter(Optional::isPresent).
			map(Optional::get).
			forEach(action::accept);
	}
}
