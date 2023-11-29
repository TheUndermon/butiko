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
import me.undermon.shop.ShopHandler;

public final class ShopFrameLoadsOrUnloads implements Listener {

	private ShopHandler shopHandler;

	public ShopFrameLoadsOrUnloads(ShopHandler shopHandler) {
		this.shopHandler = shopHandler;
	}

	@EventHandler(ignoreCancelled = true)
	public void startParticlesOnLoad(EntitiesLoadEvent event) {
		applyToShops(event.getEntities(), Shop::startParticles);	
	}

	@EventHandler(ignoreCancelled = true)
	public void stopParticlesOnUnload(EntitiesUnloadEvent event) {
		applyToShops(event.getEntities(), Shop::stopParticles);
	}

	private void applyToShops(List<Entity> entities, Consumer<Shop> action) {
		entities.stream().
			filter(ItemFrame.class::isInstance).
			map(ItemFrame.class::cast).
			map(itemframe -> this.shopHandler.getShop(itemframe)).
			filter(Optional::isPresent).
			map(Optional::get).
			forEach(action::accept);
	}
}
