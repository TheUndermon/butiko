package me.undermon;

import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import me.undermon.shop.Shop;
import me.undermon.shop.results.ManagingResult;
import net.kyori.adventure.text.Component;

public final class PlayerInteractWithItemFrameListener implements Listener {


	@EventHandler(ignoreCancelled = true)
	public void name(PlayerItemFrameChangeEvent event) {
		ManagingResult result = Shop.at(event.getItemFrame());

		if (result.isSuccess()) {
			event.getPlayer().sendActionBar(Component.text("change"));
			event.setCancelled(true);
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void name(PlayerInteractEntityEvent event) {
		if (event.getRightClicked() instanceof ItemFrame itemFrame) {
			ManagingResult result = Shop.at(itemFrame);
	
			if (result.isSuccess()) {
				event.getPlayer().sendActionBar(Component.text("interact"));
				event.setCancelled(true);
			}
		}
	}

	@EventHandler(ignoreCancelled = true)
	public void removeShopOnItemFrameBreak(HangingBreakEvent event) {
		if (event.getEntity() instanceof ItemFrame itemFrame) {
			ManagingResult result = Shop.at(itemFrame);
	
			if (result.isSuccess()) {
				 Shop.removeAt(result.shop().getItemFrame());
			}
		}
	}
}
