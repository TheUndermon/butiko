/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Messages;
import me.undermon.shop.ShopRepository;
import me.undermon.undrlib.commands.Command;
import me.undermon.undrlib.commands.Inputs;

final class ShopRemove extends Command {

	private final Messages messages;
	private final ShopRepository shopRepository;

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
		
		this.shopRepository.find((ItemFrame) target).ifPresentOrElse(
			(shop) -> {
				if (shop.isOwner(player) || Permissions.REMOVE_OTHER_PLAYER_SHOP.has(player)) {
					player.sendMessage(this.messages.shopRemoved(player.locale()));
					this.shopRepository.delete(shop);
					shop.stopParticles();
				} else {
					player.sendMessage(this.messages.notAllowed(player.locale()));
				}
			},
			() -> {
				player.sendMessage(this.messages.mustLookAtShop(player.locale()));
			}
		);
	}

}
