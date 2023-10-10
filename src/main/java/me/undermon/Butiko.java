package me.undermon;

import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import me.undermon.commands.ButikoCommand;
import me.undermon.commands.ShopCommand;
import me.undermon.listeners.PlayerTransacation;
import me.undermon.listeners.PlayerViewShop;
import me.undermon.listeners.ShopFrameDestroyed;
import me.undermon.listeners.ShopFrameLoadsOrUnloads;
import me.undermon.shop.Shops;
import me.undermon.text.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.milkbowl.vault.economy.Economy;
import revxrsal.commands.bukkit.BukkitCommandHandler;
import revxrsal.commands.process.ResponseHandler;

public final class Butiko extends JavaPlugin {
	private Configuration configuration;
	private Economy economy;
	
	@Override
	public void onEnable() {
		Logger logger = this.getSLF4JLogger();
		this.configuration = new Configuration(this);
		this.economy = this.getEconomy();
		Messages messages = new Messages(this, logger);
		Shops shops = new Shops(this);

		registerListeners(shops, messages);

		ButikoCommand butikoCommand = new ButikoCommand(messages);

		this.getCommand("butiko").setExecutor(butikoCommand);
		this.getCommand("butiko").setTabCompleter(butikoCommand);

		/* 
		BukkitCommandHandler commandHandler = BukkitCommandHandler.create(this);

		commandHandler.registerResponseHandler(String.class, ResponseHandler::reply);
		commandHandler.registerResponseHandler(Component.class, (component, actor, command) -> {
			actor.reply(LegacyComponentSerializer.legacyAmpersand().serialize(component));
		});

		commandHandler.register(new ShopCommand(this.configuration, shops, messages)); */

	}

	private void registerListeners(Shops shops, Messages messages) {
		this.getServer().getPluginManager().registerEvents(new PlayerViewShop(this.configuration, this.economy, shops, messages), this);
		this.getServer().getPluginManager().registerEvents(new ShopFrameLoadsOrUnloads(shops), this);
		this.getServer().getPluginManager().registerEvents(new ShopFrameDestroyed(shops), this);
		this.getServer().getPluginManager().registerEvents(new PlayerTransacation(this.configuration, this.economy, shops, messages), this);
	}

	@Override
	public void onDisable() {

	}

	public Economy getEconomy() {
		PluginManager pluginManager = this.getServer().getPluginManager();

		if (pluginManager.getPlugin("Vault") == null) {
			this.getLogger().severe("Dependency Vault not found. Disabling plugin.");
			pluginManager.disablePlugin(this);

			return null;
		} else {
			var serviceProvider = this.getServer().getServicesManager().getRegistration(Economy.class);

			if (serviceProvider == null) {
				this.getLogger().severe("No service provider found for Vault economy. Disabling plugin.");
				pluginManager.disablePlugin(this);
				
				return null;
			} else {

				return serviceProvider.getProvider();
			}
		}
	}
}