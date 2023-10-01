package me.undermon.listeners;

import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.hanging.HangingBreakEvent;

import me.undermon.shop.Shops;

public class ShopFrameBreaks implements Listener {
	private Shops shops;

	public ShopFrameBreaks(Shops shops) {
		this.shops = shops;
	}

	@EventHandler(ignoreCancelled = true)
	public void removeShopOnItemFrameBreaks(HangingBreakEvent event) {
		if (event.getEntity() instanceof ItemFrame itemFrame) {
			shops.getAt(itemFrame).ifPresent(shop -> shops.removeAt(itemFrame));
		}
	}
}
