package me.undermon.listeners;

import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.hanging.HangingBreakEvent;

import me.undermon.shop.Shops;

public class ShopFrameDestroyed implements Listener {
	private Shops shops;

	public ShopFrameDestroyed(Shops shops) {
		this.shops = shops;
	}

	@EventHandler(ignoreCancelled = true)
	public void removeOnFrameBreak(HangingBreakEvent event) {
		if (event.getEntity() instanceof ItemFrame itemFrame) {
			shops.getAt(itemFrame).ifPresent(shop -> shops.removeAt(itemFrame));
		}
	}
}
