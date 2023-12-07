package me.undermon.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import me.undermon.Messages;
import me.undermon.shop.ShopHandler;

public final class PlayerViewShop implements Listener {
	private Messages messages;
	private ShopHandler shopHandler;

	public PlayerViewShop(ShopHandler shopHandler , Messages messages) {
		this.shopHandler = shopHandler;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerViewsShop(PlayerItemFrameChangeEvent event) {
		if (event.getPlayer().isSneaking()) {
			return;
		}

		this.shopHandler.getShop(event.getItemFrame()).ifPresent(shop -> {
			event.setCancelled(true);
			event.getPlayer().sendActionBar(this.messages.shopDisplay(shop, event.getPlayer().locale()));
		});
	}
}
