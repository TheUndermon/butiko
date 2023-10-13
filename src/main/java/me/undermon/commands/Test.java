package me.undermon.commands;

import java.util.List;
import java.util.function.BiFunction;

import org.bukkit.command.CommandSender;

import me.undermon.komandilo.Arguments;
import me.undermon.komandilo.ParsingResult;
import me.undermon.komandilo.Subcommand;
import net.kyori.adventure.text.Component;

public class Test extends Subcommand {

	protected Test() {
		super("test");

		this.addNamed("buy", noSuggestions());
		this.addNamed("sell", noSuggestions());
		this.addNamed("amount", noSuggestions());
		this.addFlag("admin", sender -> sender.hasPermission("butiko.admin"));
		this.addPositional("my_positional", noSuggestions());
		this.addPositional("my_positional2", noSuggestions());
		this.addPositional("my_positional3", noSuggestions());

	}

	@Override
	protected boolean onCommand(CommandSender sender, Arguments arguments, ParsingResult parsingResult) {
		sender.sendMessage(Component.text(arguments.toString()));
		sender.sendMessage(Component.text(parsingResult.toString()));

		return true;
	}

	private BiFunction<CommandSender, String, List<String>> noSuggestions() {
		return (sender, arg) -> List.of();
	}
	
}
