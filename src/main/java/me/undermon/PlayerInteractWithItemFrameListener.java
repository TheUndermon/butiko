package me.undermon;

import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;

public final class PlayerInteractWithItemFrameListener implements Listener {


	@EventHandler(ignoreCancelled = true)
	public void name(PlayerItemFrameChangeEvent event) {

	}

	@EventHandler(ignoreCancelled = true)
	public void name(PlayerInteractEntityEvent event) {
		Entity e = event.getPlayer().getTargetEntity(5);
		
		
		event.getPlayer().sendMessage((e != null && e instanceof ItemFrame itemframe) ? itemframe.getItem().getType().toString() : "null");
	}

}
