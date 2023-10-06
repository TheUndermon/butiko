package me.undermon.listeners;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction;
import me.undermon.Configuration;
import me.undermon.shop.Shop;
import me.undermon.shop.Shop.TransactionResponse;
import me.undermon.shop.Shops;
import me.undermon.shop.exceptions.ShopInvalidStateException;
import me.undermon.text.ButikoTagResolvers;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.milkbowl.vault.economy.Economy;

public class PlayerTransacation implements Listener {
	private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
	private Configuration configuration;
	private Economy economy;
	private Shops shops;
	private Messages messages;

	public PlayerTransacation(Configuration configuration, Economy economy, Shops shops, Messages messages) {
		this.configuration = configuration;
		this.economy = economy;
		this.shops = shops;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onTransaction(PlayerItemFrameChangeEvent event) {
		Player client = event.getPlayer();

		if (client.isSneaking()) {
			shops.getAt(event.getItemFrame()).ifPresent(shop -> {
				event.setCancelled(true);

				try {
					if (event.getAction() == ItemFrameChangeAction.REMOVE) {
						this.onLeftClick(shop, client, this.configuration.isButtonsReversed());
					} else {
						this.onRightClick(shop, client, this.configuration.isButtonsReversed());
					}
				} catch (ShopInvalidStateException e) {
					client.sendMessage(MINI_MESSAGE.deserialize(this.messages.get(Message.INVALID_SHOP, client.locale()), StandardTags.defaults()));
				}
			});
		}
	}

	private void onLeftClick(Shop shop, Player client, boolean isReversed) throws ShopInvalidStateException {
		if (!isReversed) {
			this.sell(shop, client);
		} else {
			this.buy(shop, client);
		}
	}

	private void onRightClick(Shop shop, Player client, boolean isReversed) throws ShopInvalidStateException {
		if (!isReversed) {
			this.buy(shop, client);
		} else {
			this.sell(shop, client);
		}
	}

	private void sell(Shop shop, OfflinePlayer client) throws ShopInvalidStateException {
		Player player = client.getPlayer();

		TransactionResponse response = shop.sell(player, economy);

		Component message = parse(shop, this.messages.get(response, player.locale()));

		player.sendMessage(message);
	}

	private void buy(Shop shop, OfflinePlayer client) throws ShopInvalidStateException {
		Player player = client.getPlayer();

		TransactionResponse response = shop.buy(player, economy);

		Component message = parse(shop, this.messages.get(response, player.locale()));

		player.sendMessage(message);
	}

	private Component parse(Shop shop, String input) throws ShopInvalidStateException {
		return MINI_MESSAGE.deserialize(input,
			ButikoTagResolvers.owner(shop.owner()),
			ButikoTagResolvers.product(shop.product()),
			ButikoTagResolvers.amount(shop.amount()),
			ButikoTagResolvers.stock(shop.stock(), shop.amount()),
			ButikoTagResolvers.buyPrice(this.economy.format(shop.buyPrice())),
			ButikoTagResolvers.sellPrice(this.economy.format(shop.sellPrice()))
		);
	}
}
