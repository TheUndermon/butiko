package me.undermon.commands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.undermon.commands.parser.BaseSubcommand;

public class CreateSubcommand extends BaseSubcommand {

	protected CreateSubcommand() {
		super("create");

		this.addFlag("buy", t -> List.of("a"));
		this.addFlag("sell", t -> List.of("b"));
		this.addFlag("amount", t -> List.of("1", "8", "16", "32", "64"));
		this.addFlag("player", this::getPlayers);
		this.addSwitch("admin");
		this.addPositional("config", t -> List.of("something.yml"));
		this.addPositional("template", t -> List.of("something.template"));
		this.addPositional("executor", t -> List.of("some executor"));

	}

	private List<String> getPlayers(String arg) {
		return Bukkit.getOnlinePlayers().stream().
			map(Player::getName).
			filter(name -> name.toLowerCase().startsWith(arg.toLowerCase())).
			toList();
	}

	@Override
	public boolean onCommand() {
		System.out.println("created!");
		return true;
	}
	
}
