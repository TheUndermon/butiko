package me.undermon;

import java.util.List;
import java.util.logging.Logger;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class ShopCommand implements CommandExecutor, TabCompleter{

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!(sender instanceof Player)) {
			sender.sendMessage(Component.text("Only players can execute this command").color(NamedTextColor.RED));
			return false;
		}

		Player player = (Player) sender;

		Entity targetEntity = player.getTargetEntity(5);
		
		if (targetEntity != null && targetEntity.getType() == EntityType.ITEM_FRAME) {
			sender.sendMessage(Component.text("You are looking at a itemframe").color(NamedTextColor.GREEN));

			Logger.getLogger("Butiko").info("label: " + label);

			for (String arg : args) {
				
			}




			return true;
		} else {
			sender.sendMessage(Component.text("You are not looking at a itemframe").color(NamedTextColor.YELLOW));
			return false;
		}

	}

	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
		return List.of();
	}
	
}
