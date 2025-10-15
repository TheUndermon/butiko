/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import java.util.Optional;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.shop.PlayerShop;
import me.undermon.shop.Shop;
import me.undermon.shop.ShopRepository;
import me.undermon.undrlib.commands.Command;
import me.undermon.undrlib.commands.Inputs;

final class ShopRemove extends Command {

	private Messages messages;
	private ShopRepository shopRepository;

	protected ShopRemove(ShopRepository shopRepository, Messages messages) {
		super("remove");
		this.shopRepository = shopRepository;
		this.messages = messages;
	}

	@Override
	protected void onCommand(CommandSender sender, Inputs arguments) {
		Player player = (Player) sender;
		Entity target = player.getTargetEntity(4);
		
		if (!(target instanceof ItemFrame)) {
			player.sendMessage(this.messages.mustLookAtShop(player.locale()));

			return;
		}

		Optional<Shop> possibleShop = this.shopRepository.getShop((ItemFrame) target);

		if (possibleShop.isEmpty()) {
			player.sendMessage(this.messages.mustLookAtShop(player.locale()));

			return;
		}

		boolean success;

		if (possibleShop.get() instanceof PlayerShop playerShop) {
			boolean isOwner = player.getUniqueId().equals(playerShop.owner().getUniqueId());
			
			success = isOwner || Permissions.REMOVE_OTHER_PLAYER_SHOP.has(sender);
		} else {
			success =  Permissions.CREATE_SERVER_SHOP.has(player);
		}

		if (success) {
			player.sendMessage(this.messages.shopRemoved(player.locale()));
			this.shopRepository.remove(possibleShop.get());
			
		} else {
			player.sendMessage(this.messages.notAllowed(player.locale()));

		}
	}

}
