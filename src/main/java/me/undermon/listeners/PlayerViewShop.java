package me.undermon.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import me.undermon.TagResolvers;
import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.shop.Shop;
import me.undermon.shop.ShopHandler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.milkbowl.vault.economy.Economy;

public final class PlayerViewShop implements Listener {
	private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
	private final Configuration configuration;
	private final Economy economy;
	private Messages messages;
	private ShopHandler shopHandler;

	public PlayerViewShop(ShopHandler shopHandler, Configuration configuration, Economy economy, Messages messages) {
		this.shopHandler = shopHandler;
		this.configuration = configuration;
		this.economy = economy;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerViewsShop(PlayerItemFrameChangeEvent event) {
		if (!event.getPlayer().isSneaking()) {
			this.shopHandler.getShop(event.getItemFrame()).ifPresent(shop -> {
				event.setCancelled(true);

				Player client = event.getPlayer();

				Component message;

				if (shop.isServerOwned()) {
					message = getDisplay(shop, client, this.configuration.getAdminShopDisplayMessage());						
				} else {
					message = getDisplay(shop, client, this.configuration.getNormalShopDisplayMessage());
				}

				client.sendMessage(message);

			});
		}
	}

	private Component getDisplay(Shop shop, Player client, String input) {
			return MINI_MESSAGE.deserialize(input,
				TagResolvers.shop(shop, this.economy),
				TagResolvers.message(this.messages, client.locale()),
				TagResolvers.lore(shop.product()),
				TagResolvers.predicate(shop),
				TagResolvers.enchantments(shop.product())
			);
	}
}
