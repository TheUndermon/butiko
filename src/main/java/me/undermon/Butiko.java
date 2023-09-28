package me.undermon;

import org.bukkit.plugin.java.JavaPlugin;

import me.undermon.shop.ParticleLifeManager;
import revxrsal.commands.bukkit.BukkitCommandHandler;
import revxrsal.commands.process.ResponseHandler;

public final class Butiko extends JavaPlugin {
	private static Butiko instance;

	@Override
	public void onLoad() {
		this.saveResource("butiko_en.properties", false);
		this.saveDefaultConfig();
	}

	@Override
	public void onEnable() {
		instance = this;

		this.getServer().getPluginManager().registerEvents(new PlayerInteractWithItemFrameListener(), this);
		this.getServer().getPluginManager().registerEvents(new ParticleLifeManager(), this);
		
		BukkitCommandHandler commandHandler = BukkitCommandHandler.create(this);

		commandHandler.registerResponseHandler(String.class, ResponseHandler::reply);

		commandHandler.register(new ShopCommand());
	}

	@Override
	public void onDisable() {
	}

	public static Butiko getInstance() {
		return instance;
	}
}