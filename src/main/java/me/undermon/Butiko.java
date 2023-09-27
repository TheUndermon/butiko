package me.undermon;

import org.bukkit.plugin.java.JavaPlugin;

import revxrsal.commands.bukkit.BukkitCommandHandler;
import revxrsal.commands.process.ResponseHandler;

public final class Butiko extends JavaPlugin {
	@Override
	public void onLoad() {

	}

	@Override
	public void onEnable() {
		this.getServer().getPluginManager().registerEvents(new PlayerInteractWithItemFrameListener(), this);

		
		BukkitCommandHandler commandHandler = BukkitCommandHandler.create(this);

		commandHandler.registerResponseHandler(String.class, ResponseHandler::reply);
		commandHandler.register(new ShopCommand());
	}

	@Override
	public void onDisable() {

	}
}