package me.undermon.commands;

import java.util.List;
import java.util.function.BiFunction;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.commands.parser.Arguments;
import me.undermon.commands.parser.Subcommand;
import me.undermon.commands.parser.ParsingResult;
import me.undermon.shop.Shops;
import me.undermon.shop.Shops.ShopResponse;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;

final class Create extends Subcommand {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private static final String ADMIN = "admin";

	private Messages messages;
	private Shops shops;

	protected Create(Messages messages, Shops shops) {
		super("create");

		this.messages = messages;
		this.shops = shops;

		this.addNamed(BUY, noSuggestions());
		this.addNamed(SELL, noSuggestions());
		this.addNamed(AMOUNT, noSuggestions());
		this.addFlag(ADMIN, sender -> sender.hasPermission("butiko.admin"));

	}

	private BiFunction<CommandSender, String, List<String>> noSuggestions() {
		return (sender, arg) -> List.of();
	}

	@Override
	public boolean onCommand(CommandSender sender, Arguments arguments, ParsingResult parsingResult) {
		Player player = (Player) sender;
		Entity target = player.getTargetEntity(4);

		if (!(target instanceof ItemFrame)) {
			player.sendMessage(ShopCommand.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale())));
			return true;
		}

		if (arguments.get(BUY).isEmpty() && arguments.get(SELL).isEmpty()) {
			return false;
		}

		boolean isAdmin = arguments.getFlag(ADMIN);
		int amount = Integer.parseInt(arguments.get(AMOUNT).orElse("1"));
		double buyPrice = Integer.parseInt(arguments.get(BUY).orElse("0"));
		double sellPrice = Integer.parseInt(arguments.get(SELL).orElse("0"));

		ShopResponse result = shops.create((ItemFrame) target, player, amount, buyPrice, sellPrice, isAdmin);

		player.sendMessage(ShopCommand.MINI_MESSAGE.deserialize(this.messages.get(result, player.locale())));
		return true;
	}
	
}
