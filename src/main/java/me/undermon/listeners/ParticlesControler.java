package me.undermon.listeners;

import java.util.List;
import java.util.function.Consumer;

import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;

import me.undermon.shop.Shop;
import me.undermon.shop.results.ManagingResult;

public final class ParticlesControler implements  Listener{

	@EventHandler(ignoreCancelled = true)
	public void start(EntitiesLoadEvent event) {
		applyToShops(event.getEntities(), Shop::startParticles);
	}

	@EventHandler(ignoreCancelled = true)
	public void stop(EntitiesUnloadEvent event) {
		applyToShops(event.getEntities(), Shop::stopParticles);
	}

	private static void applyToShops(List<Entity> entities, Consumer<Shop> action) {
			entities.stream().
				filter(ItemFrame.class::isInstance).
				map(ItemFrame.class::cast).
				filter(Shop::isShop).
				map(Shop::at).
				map(ManagingResult::shop).
				forEach(action::accept);
		}
}
