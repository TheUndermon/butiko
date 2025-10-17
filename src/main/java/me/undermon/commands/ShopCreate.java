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
import me.undermon.shop.CreationResult;
import me.undermon.shop.ShopRepository;
import me.undermon.undrlib.commands.Command;
import me.undermon.undrlib.commands.Inputs;

abstract class ShopCreate extends Command {

	private static final String BUY = "buy";
	private static final String SELL = "sell";
	private static final String AMOUNT = "amount";
	private final ShopRepository shopRepository;
	private final Messages messages;

	protected ShopCreate(String name, ShopRepository shopRepository, Messages messages) {
		super(name);
		this.shopRepository = shopRepository;
		this.messages = messages;

		this.addFlag(BUY);
		this.addFlag(SELL);
		this.addFlag(AMOUNT);
	}

	abstract boolean debitFee(Player player);

	abstract CreationResult createShop(Player player, ItemFrame itemFrame, int amount, double buyPrice, double sellPrice);

	@Override
	protected final void onCommand(CommandSender sender, Inputs inputs) {
		Player player = (Player) sender;
		ItemFrame itemFrame = this.getItemFrameBeingLookedAt(player);
		int amount = this.parseAmount(inputs.getFlag(AMOUNT).orElse("0"));
		double buyPrice = this.parsePrice(inputs.getFlag(BUY).orElse("0"));
		double sellPrice = this.parsePrice(inputs.getFlag(SELL).orElse("0"));
		
		if (itemFrame == null) {
			player.sendMessage(this.messages.notLookingAtItemFrame(player.locale()));

			return;
		}

		if (!this.debitFee(player)) {
			player.sendMessage(this.messages.cannotAffordFee(player.locale()));
			
			return;
		}
		
		if (this.shopRepository.find(itemFrame).isPresent()) {
		 	player.sendMessage(this.messages.duplicatedShop(player.locale()));
			
			return;
		}
		
		CreationResult result = this.createShop(player, itemFrame, amount, buyPrice, sellPrice);

		if (result.isSuccess()) {
			result.shop().ifPresent(
				shop -> {
					shop.startParticles();
					this.shopRepository.save(shop);
				}
			);
		}
		
		player.sendMessage(this.messages.getMessageFor(result, player.locale()));		
	}

	private ItemFrame getItemFrameBeingLookedAt(Player player) {
		Entity targetEntity = player.getTargetEntity(4);

		if (targetEntity != null && targetEntity instanceof ItemFrame itemFrame) {
			return itemFrame;
		} else {
			return null;
		}
	}

	private int parseAmount(String amount) {
		try {
			return Integer.parseInt(amount);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private double parsePrice(String price) {
		try {
			return Double.parseDouble(price.replace(",", "."));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

}
