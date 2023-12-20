package me.undermon;

import org.bukkit.plugin.Plugin;
import org.joml.Math;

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
		return Math.abs(this.plugin.getConfig().getDouble("create-fee")); 
	}

}
