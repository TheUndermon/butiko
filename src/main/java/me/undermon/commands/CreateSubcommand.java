package me.undermon.commands;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.commands.parser.Arguments;
import me.undermon.commands.parser.BaseSubcommand;
import me.undermon.commands.parser.ParsingResult;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class CreateSubcommand extends BaseSubcommand {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private static final String PLAYER = "player";
	private static final String ITEM = "item";
	private static final String ADMIN = "admin";
	private static final String CONFIG = "config";
	private static final String TEMPLATE = "template";
	private static final String EXECUTOR = "executor";

	protected CreateSubcommand() {
		super("create");

		this.addFlag(BUY, noSuggestions());
		this.addFlag(SELL, noSuggestions());
		this.addFlag(AMOUNT, noSuggestions());
		this.addFlag(PLAYER, this::getPlayers);
		this.addFlag(ITEM, this::getMaterials, isAdmin());
		this.addSwitch(ADMIN, isAdmin());
		this.addPositional(CONFIG, (sender, arg) -> List.of("something.yml"));
		this.addPositional(TEMPLATE, (sender, arg) -> List.of("something.template"));
		this.addPositional(EXECUTOR, (sender, arg) -> List.of("some executor"));

	}

	private Function<CommandSender, Boolean> isAdmin() {
		return sender -> sender.hasPermission("butiko.admin");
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
	public boolean onCommand(CommandSender sender, Arguments arguments, ParsingResult result) {
		sender.sendMessage(Component.text("created!").color(NamedTextColor.GREEN));
		return true;
	}
	
}
