package me.undermon;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class Butiko extends JavaPlugin {
	@Override
	public void onLoad() {

	}

	@Override
	public void onEnable() {
		this.getServer().getPluginManager().registerEvents(new PlayerInteractWithItemFrameListener(), this);

		PluginCommand command = this.getCommand("shop");
		ShopCommand shopCommand = new ShopCommand();
		command.setExecutor(shopCommand);
		command.setTabCompleter(shopCommand);
	}

	@Override
	public void onDisable() {

	}
}