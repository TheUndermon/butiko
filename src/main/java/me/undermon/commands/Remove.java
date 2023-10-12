package me.undermon.commands;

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

final class Remove extends Subcommand {

	private Messages messages;
	private Shops shops;

	protected Remove(Messages messages, Shops shops) {
		super("remove");
		this.messages = messages;
		this.shops = shops;
	}

	@Override
	protected boolean onCommand(CommandSender sender, Arguments arguments, ParsingResult parsingResult) {
		if (!(sender instanceof Player)) {
			return false;
		}

		Player player = (Player) sender;
		
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			ShopResponse result = shops.removeAt(itemFrame);

			player.sendMessage(ShopCommand.MINI_MESSAGE.deserialize(this.messages.get(result, player.locale())));
			return true;
		} else {

			player.sendMessage(ShopCommand.MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale())));
			return true;
		}
	}
	
}
