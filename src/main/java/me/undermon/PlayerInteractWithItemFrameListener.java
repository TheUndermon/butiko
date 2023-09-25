package me.undermon;

import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;

public class PlayerInteractWithItemFrameListener implements Listener {


	@EventHandler(ignoreCancelled = true)
	public void name(PlayerItemFrameChangeEvent event) {


	}

	@EventHandler(ignoreCancelled = true)
	public void name(PlayerInteractEntityEvent event) {
		Entity e = event.getPlayer().getTargetEntity(3);
		
		
		event.getPlayer().sendMessage((e != null) ? e.getType().toString() : "null");
	}
}
