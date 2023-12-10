package me.undermon;

import org.bukkit.plugin.Plugin;

public class Configuration {
	private Plugin plugin;

	public Configuration(Plugin plugin) {
		this.plugin = plugin;

		this.plugin.saveDefaultConfig();
	}

	public void reload() {
		this.plugin.reloadConfig();
	}

	public double getCreateFee() {
		return this.plugin.getConfig().getDouble("create-fee");
	}

	public boolean townyOnlyInShopPlots() {
		return this.plugin.getConfig().getConfigurationSection("towny").getBoolean("only-in-shop-plots");
	}

}
