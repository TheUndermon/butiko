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

	public String getNormalShopDisplayMessage() {
		return this.plugin.getConfig().getString("normal-shop-display");
	}

	public String getAdminShopDisplayMessage() {
		return this.plugin.getConfig().getString("admin-shop-display");
	}

	public boolean isButtonsReversed() {
		return this.plugin.getConfig().getBoolean("reverse-buttons");
	}

	public double getCreatePrice() {
		return this.plugin.getConfig().getDouble("create-price");
	}

	public boolean townyOnlyInShopPlots() {
		return this.plugin.getConfig().getConfigurationSection("towny").getBoolean("only-in-shop-plots");
	}

}
