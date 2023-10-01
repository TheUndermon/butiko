package me.undermon.listeners;

import java.util.function.BiFunction;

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
import me.undermon.text.ButikoTagResolvers;
import me.undermon.text.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.milkbowl.vault.economy.Economy;

public class PlayerTransacation implements Listener {
	private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
	private Configuration configuration;
	private Economy economy;
	private Shops shops;

	public PlayerTransacation(Configuration configuration, Economy economy, Shops shops) {
		this.configuration = configuration;
		this.economy = economy;
		this.shops = shops;
	}

	@EventHandler(ignoreCancelled = true)
	public void onTransaction(PlayerItemFrameChangeEvent event) {
		if (event.getPlayer().isSneaking()) {
			shops.getAt(event.getItemFrame()).ifPresent(shop -> {
				event.setCancelled(true);

				if (event.getAction() == ItemFrameChangeAction.REMOVE) {
					this.onSell(shop, event.getPlayer());
				} else {
					this.onBuy(shop, event.getPlayer());
				}
			});
		}
	}

	private void onSell(Shop shop, OfflinePlayer client) {
		shopOperation(shop, client, (t, u) -> t.sell(u, economy));
	}

	private void onBuy(Shop shop, OfflinePlayer client) {
		shopOperation(shop, client, (t, u) -> t.buy(u, economy));
	}

	private void shopOperation(Shop shop, OfflinePlayer client, BiFunction<Shop, Player, TransactionResponse> operation) {
		Player player = client.getPlayer();

		TransactionResponse response = operation.apply(shop, player);

		Component message = parse(shop, Messages.get(response, player.locale()));

		player.sendMessage(message);
	}

	private Component parse(Shop shop, String input) {
		return MINI_MESSAGE.deserialize(input,
			ButikoTagResolvers.owner(shop.owner()),
			ButikoTagResolvers.product(shop.product()),
			ButikoTagResolvers.amount(shop.amount()),
			ButikoTagResolvers.stock(shop.stock()),
			ButikoTagResolvers.buyPrice(this.economy.format(shop.buyPrice())),
			ButikoTagResolvers.sellPrice(this.economy.format(shop.sellPrice()))
		);
	}
}
