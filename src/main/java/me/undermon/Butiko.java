package me.undermon;

import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;

import me.undermon.commands.ShopTabExecutor;
import me.undermon.komandilo.CommandTabExecutor;
import me.undermon.listeners.PlayerTransacation;
import me.undermon.listeners.PlayerViewShop;
import me.undermon.listeners.ShopFrameDestroyed;
import me.undermon.listeners.ShopFrameLoadsOrUnloads;
import me.undermon.shop.ShopHandler;
import net.milkbowl.vault.economy.Economy;

public final class Butiko extends JavaPlugin {
	private Configuration configuration;
	private Economy economy;
	private ShopHandler shopHandler = new ShopHandler(this);

	@Override
	public void onEnable() {
		Logger logger = this.getSLF4JLogger();

		this.configuration = new Configuration(this);
		this.economy = this.getEconomy();
		Messages messages = new Messages(this, logger);

		registerListeners(messages);

		CommandTabExecutor shopCommand = new ShopTabExecutor(this.shopHandler, configuration, messages, economy, this.hasTowny());


		this.getCommand("shop").setExecutor(shopCommand);
		this.getCommand("shop").setTabCompleter(shopCommand);
	}

	private void registerListeners(Messages messages) {
		this.getServer().getPluginManager().registerEvents(new PlayerViewShop(this.shopHandler, this.configuration, this.economy, messages), this);
		this.getServer().getPluginManager().registerEvents(new ShopFrameLoadsOrUnloads(this.shopHandler), this);
		this.getServer().getPluginManager().registerEvents(new ShopFrameDestroyed(this.shopHandler), this);
		this.getServer().getPluginManager().registerEvents(new PlayerTransacation(this.shopHandler, this.configuration, this.economy, messages), this);
	}

	private boolean hasTowny() {
		return this.getServer().getPluginManager().getPlugin("Towny") != null;
	}

	private Economy getEconomy() {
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