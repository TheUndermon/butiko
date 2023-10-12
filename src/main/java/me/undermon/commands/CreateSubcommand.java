package me.undermon.commands;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.commands.parser.BaseSubcommand;
import me.undermon.commands.parser.ParsingResult;

public class CreateSubcommand extends BaseSubcommand {

	protected CreateSubcommand() {
		super("create");

		this.addFlag("buy", false, noSuggestions());
		this.addFlag("sell", false, noSuggestions());
		this.addFlag("amount", false, noSuggestions());
		this.addFlag("player", false, this::getPlayers);
		this.addFlag("item", false, this::getMaterials, "butiko.admin");
		this.addSwitch("admin", "butiko.admin");
		this.addPositional("config", (sender, arg) -> List.of("something.yml"));
		this.addPositional("template", (sender, arg) -> List.of("something.template"));
		this.addPositional("executor", (sender, arg) -> List.of("some executor"));

	}

	private BiFunction<CommandSender, String, List<String>> noSuggestions() {
		return (sender, arg) -> List.of();
	}

	private List<String> getPlayers(CommandSender sender, String arg) {
		return Bukkit.getOnlinePlayers().stream().
			map(Player::getName).
			filter(name -> name.toLowerCase().startsWith(arg.toLowerCase())).
			toList();
	}

	private List<String> getMaterials(CommandSender sender, String arg) {
		return Stream.of(Material.values()).
			map(material -> material.toString().toLowerCase()).
			filter(name -> name.startsWith(arg.toLowerCase())).
			toList();
	}

	@Override
	public boolean onCommand(ParsingResult result) {
		System.out.println("created!");
		return true;
	}
	
}
