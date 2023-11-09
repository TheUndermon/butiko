package me.undermon.commands;

import java.util.Optional;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.komandilo.Inputs;
import me.undermon.komandilo.Command;
import me.undermon.shop.Shop;
import me.undermon.shop.Shops;
import me.undermon.shop.exceptions.ShopInvalidStateException;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;

final class ShopRemove extends Command {

	private static final boolean RETURN = true;
	private static final String OTHER_FLAG = "other";
	private Messages messages;
	private Shops shops;

	protected ShopRemove(Messages messages, Shops shops) {
		super("remove");

		this.messages = messages;
		this.shops = shops;

		this.addSwitch(OTHER_FLAG, sender -> sender.hasPermission(ShopHandler.ADMIN_SHOP_REMOVE_OTHER_PERMISSION));
	}

	@Override
	protected boolean onCommand(CommandSender sender, Inputs arguments) {
		Player player = (Player) sender;
		Entity target = player.getTargetEntity(4);
		
		if (!(target instanceof ItemFrame)) {
			sendLocalizedMessage(player, Message.COMMAND_MUST_LOOK_AT_ITEMFRAME);

			return RETURN;
		}

		Optional<Shop> possibleShop = shops.getAt((ItemFrame) target);

		if (possibleShop.isEmpty()) {
			sendLocalizedMessage(player, Message.COMMAND_SHOP_NOT_FOUND);

			return RETURN;
		}

		Shop shop = possibleShop.get();

		try {
			boolean isOwner = player.getUniqueId().equals(shop.owner().getUniqueId());

			boolean isRemovingServerShopAndHasPerm = shop.isAdmin() && sender.hasPermission(ShopHandler.ADMIN_SHOP_REMOVE_PERMISSION);
			boolean isRemovingOtherAndHasPerm = sender.hasPermission(ShopHandler.ADMIN_SHOP_REMOVE_OTHER_PERMISSION) && arguments.getSwitch(OTHER_FLAG);
			boolean isRemovingOwnNormalShop = isOwner && !shop.isAdmin();

			if (isRemovingOwnNormalShop || isRemovingOtherAndHasPerm || isRemovingServerShopAndHasPerm) {
				shops.removeAt((ItemFrame) target);
				
				sendLocalizedMessage(player, Message.COMMAND_SHOP_REMOVED);
			} else {
				sendLocalizedMessage(player, Message.COMMAND_NOT_OWNER);

				return RETURN;
			}
		} catch (ShopInvalidStateException e) {
			sendLocalizedMessage(player, Message.TRANSACTION_INVALID_SHOP);
			
			return RETURN;
		}

		return RETURN;
	}

	private void sendLocalizedMessage(Player player, Message message) {
		player.sendMessage(ShopHandler.MINI_MESSAGE.deserialize(this.messages.get(message, player.locale())));
	}
}
