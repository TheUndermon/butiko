package me.undermon.commands;

import java.util.Optional;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.Messages.Message;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
import me.undermon.shop.Shop;
import me.undermon.shop.ShopHandler;

final class ShopRemove extends Command {

	private static final String OTHER_FLAG = "other";
	private Messages messages;
	private ShopHandler shopHandler;

	protected ShopRemove(ShopHandler shopHandler, Messages messages) {
		super("remove");
		this.shopHandler = shopHandler;

		this.messages = messages;

		this.addSwitch(OTHER_FLAG, sender -> sender.hasPermission(ShopTabExecutor.ADMIN_SHOP_REMOVE_OTHER_PERMISSION));
	}

	@Override
	protected void onCommand(CommandSender sender, Inputs arguments) {
		Player player = (Player) sender;
		Entity target = player.getTargetEntity(4);
		
		if (!(target instanceof ItemFrame)) {
			sendLocalizedMessage(player, Message.COMMAND_MUST_LOOK_AT_ITEMFRAME);

			return;
		}

		Optional<Shop> possibleShop = this.shopHandler.getShop((ItemFrame) target);

		if (possibleShop.isEmpty()) {
			sendLocalizedMessage(player, Message.COMMAND_SHOP_NOT_FOUND);

			return;
		}

		Shop shop = possibleShop.get();

		boolean isOwner = player.getUniqueId().equals(shop.owner().getUniqueId());

		boolean isRemovingServerShopAndHasPerm = shop.isServerOwned() && sender.hasPermission(ShopTabExecutor.ADMIN_SHOP_REMOVE_PERMISSION);
		boolean isRemovingOtherAndHasPerm = sender.hasPermission(ShopTabExecutor.ADMIN_SHOP_REMOVE_OTHER_PERMISSION) && arguments.getSwitch(OTHER_FLAG);
		boolean isRemovingOwnNormalShop = isOwner && !shop.isServerOwned();

		if (isRemovingOwnNormalShop || isRemovingOtherAndHasPerm || isRemovingServerShopAndHasPerm) {
			shopHandler.remove(shop);
			
			sendLocalizedMessage(player, Message.COMMAND_SHOP_REMOVED);
		} else {
			sendLocalizedMessage(player, Message.COMMAND_NOT_OWNER);
		}
	}

	private void sendLocalizedMessage(Player player, Message message) {
		player.sendMessage(ShopTabExecutor.MINI_MESSAGE.deserialize(this.messages.get(message, player.locale())));
	}
}
