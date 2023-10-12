package me.undermon.commands;

import org.bukkit.command.CommandSender;

import me.undermon.commands.parser.Arguments;
import me.undermon.commands.parser.BaseSubcommand;
import me.undermon.commands.parser.ParsingResult;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class ReloadSubcommand extends BaseSubcommand {

	protected ReloadSubcommand() {
		super("reload");

		this.setAvailability(sender -> sender.hasPermission("butiko.admin"));
	}

	@Override
	protected boolean onCommand(CommandSender sender, Arguments arguments, ParsingResult parsingResult) {
		sender.sendMessage(Component.text("reloaded!").color(NamedTextColor.GREEN));
		return true;
	}
	
}
