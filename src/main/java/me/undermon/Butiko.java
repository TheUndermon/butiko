/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon;

import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import me.undermon.commands.ShopTabExecutor;
import me.undermon.listeners.PlayerTransacation;
import me.undermon.listeners.PlayerViewShop;
import me.undermon.listeners.ShopFrameDestroyed;
import me.undermon.listeners.ShopFrameLoadsOrUnloads;
import me.undermon.shop.ShopRepository;
import me.undermon.undrlib.commands.CommandTabExecutor;
import net.milkbowl.vault.economy.Economy;

public final class Butiko extends JavaPlugin {
	private static final int BSTATS_ID = 19924;

	private Configuration configuration;
	private Economy economy;
	private Messages messages;
	private ShopRepository shopRepository = new ShopRepository(this);
	
	@Override
	public void onEnable() {
		
		this.economy = this.getEconomy();

		if (this.economy == null) {
			this.getLogger().severe("No economy plugin found.");
			this.getServer().getPluginManager().disablePlugin(this);
			
			return;
		}
	
		this.messages = new Messages(this, this.economy::format);
		this.configuration = new Configuration(this);
		this.registerListeners();

		CommandTabExecutor shopCommand = new ShopTabExecutor(this.shopRepository, this.configuration, this.messages, this.economy);

		this.getCommand("shop").setExecutor(shopCommand);
		this.getCommand("shop").setTabCompleter(shopCommand);

		this.startMetrics();
	}

	private void startMetrics() {
		Metrics metrics = new Metrics(this, BSTATS_ID);

		metrics.addCustomChart(
			new SimplePie("hasCreationFee",
			() -> Boolean.toString(this.configuration.getCreateFee() > 0))
		);
	}

	private void registerListeners() {
		Listener[] listeners = new Listener[] {
			new PlayerViewShop(this.shopRepository, this.messages),
			new ShopFrameLoadsOrUnloads(this.shopRepository),
			new ShopFrameDestroyed(this.shopRepository),
			new PlayerTransacation(this.shopRepository, this.economy, this.messages)
		};

		for (Listener listener : listeners) {
			this.getServer().getPluginManager().registerEvents(listener, this);
		}
	}

	private Economy getEconomy() {
		var serviceProvider = this.getServer().getServicesManager().getRegistration(Economy.class);

		return (serviceProvider != null) ? serviceProvider.getProvider() : null;
	}
}