package me.undermon.listeners;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction;
import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.TagResolvers;
import me.undermon.shop.Shop;
import me.undermon.shop.Shop.Transaction;
import me.undermon.shop.exceptions.IllegalStorageException;
import me.undermon.shop.ShopHandler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.milkbowl.vault.economy.Economy;

public final class PlayerTransacation implements Listener {
	private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
	private Configuration configuration;
	private Economy economy;
	private Messages messages;
	private ShopHandler shopHandler;

	public PlayerTransacation(ShopHandler shopHandler, Configuration configuration, Economy economy, Messages messages) {
		this.shopHandler = shopHandler;
		this.configuration = configuration;
		this.economy = economy;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onTransaction(PlayerItemFrameChangeEvent event) {
		Player client = event.getPlayer();

		if (client.isSneaking()) {
			this.shopHandler.getShop(event.getItemFrame()).ifPresent(shop -> {
				event.setCancelled(true);

				try {
					if (event.getAction() == ItemFrameChangeAction.REMOVE) {
						this.onLeftClick(shop, client, this.configuration.isButtonsReversed());
					} else {
						this.onRightClick(shop, client, this.configuration.isButtonsReversed());
					}
				} catch (IllegalStorageException e) {
					this.shopHandler.remove(shop);
				}
			});
		}
	}

	private void onLeftClick(Shop shop, Player client, boolean isReversed) throws IllegalStorageException {
		if (!isReversed) {
			this.sell(shop, client);
		} else {
			this.buy(shop, client);
		}
	}

	private void onRightClick(Shop shop, Player client, boolean isReversed) throws IllegalStorageException {
		if (!isReversed) {
			this.buy(shop, client);
		} else {
			this.sell(shop, client);
		}
	}

	private void sell(Shop shop, OfflinePlayer client) throws IllegalStorageException {
		Player player = client.getPlayer();

		Transaction response = shop.sell(player, economy);

		Component message = parse(shop, this.messages.get(response, player.locale()));

		player.sendMessage(message);
	}

	private void buy(Shop shop, OfflinePlayer client) throws IllegalStorageException {
		Player player = client.getPlayer();

		Transaction response = shop.buy(player, economy);

		Component message = parse(shop, this.messages.get(response, player.locale()));

		player.sendMessage(message);
	}

	private Component parse(Shop shop, String input) {
		return MINI_MESSAGE.deserialize(input, TagResolvers.shop(shop, this.economy));
	}
}
