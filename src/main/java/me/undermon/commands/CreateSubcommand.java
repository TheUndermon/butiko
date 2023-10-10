package me.undermon.commands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.undermon.commands.parser.Subcommand;

public class CreateSubcommand extends Subcommand {

	protected CreateSubcommand() {
		super("create");

		this.addFlag("buy", t -> List.of("a"));
		this.addFlag("sell", t -> List.of("b"));
		this.addFlag("amount", t -> List.of("c"));
		this.addFlag("player", this::getPlayers);
		this.addSwitch("admin");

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
