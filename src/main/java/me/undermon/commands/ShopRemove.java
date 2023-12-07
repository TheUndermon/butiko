package me.undermon.commands;

import java.util.Optional;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.komandilo.Command;
import me.undermon.komandilo.Inputs;
import me.undermon.shop.Shop;
import me.undermon.shop.ShopHandler;

final class ShopRemove extends Command {

	private Messages messages;
	private ShopHandler shopHandler;

	protected ShopRemove(ShopHandler shopHandler, Messages messages) {
		super("remove");
		this.shopHandler = shopHandler;
		this.messages = messages;
	}

	@Override
	protected void onCommand(CommandSender sender, Inputs arguments) {
		Player player = (Player) sender;
		Entity target = player.getTargetEntity(4);
		
		if (!(target instanceof ItemFrame)) {
			player.sendMessage(this.messages.notLookingAtItemFrame(player.locale()));

			return;
		}

		Optional<Shop> possibleShop = this.shopHandler.getShop((ItemFrame) target);

		if (possibleShop.isEmpty()) {
			player.sendMessage(this.messages.shopNotFound(player.locale()));

			return;
		}

		Shop shop = possibleShop.get();

		boolean isOwner = player.getUniqueId().equals(shop.owner().getUniqueId());

		boolean isRemovingOwnNormalShop = isOwner && !shop.isServerOwned();
		boolean isRemovingOtherAndHasPerm = !isOwner && Permissions.REMOVE_OTHER_PLAYER_SHOP.has(sender);
		boolean isRemovingServerShopAndHasPerm = shop.isServerOwned() && Permissions.CREATE_SERVER_SHOP.has(target);

		if (isRemovingOwnNormalShop || isRemovingOtherAndHasPerm || isRemovingServerShopAndHasPerm) {
			shopHandler.remove(shop);
			
			player.sendMessage(this.messages.shopRemoved(player.locale()));
		} else {
			player.sendMessage(this.messages.noPermissionToRemove(player.locale()));
		}
	}

}
