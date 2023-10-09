package me.undermon.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import me.undermon.Configuration;
import me.undermon.shop.Shop;
import me.undermon.shop.Shops;
import me.undermon.shop.exceptions.ShopInvalidStateException;
import me.undermon.text.ButikoTagResolvers;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.milkbowl.vault.economy.Economy;

public final class PlayerViewShop implements Listener {
	private final Configuration configuration;
	private final Economy economy;
	private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
	private final Shops shops;
	private Messages messages;

	public PlayerViewShop(Configuration configuration, Economy economy, Shops shops, Messages messages) {
		this.configuration = configuration;
		this.economy = economy;
		this.shops = shops;
		this.messages = messages;
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerViewsShop(PlayerItemFrameChangeEvent event) {
		if (!event.getPlayer().isSneaking()) {
			shops.getAt(event.getItemFrame()).ifPresent(shop -> {
				event.setCancelled(true);

				Player client = event.getPlayer();
				try {
					Component message;

					if (shop.isAdmin()) {
						message = getDisplay(shop, client, this.configuration.getAdminShopDisplayMessage());						
					} else {
						message = getDisplay(shop, client, this.configuration.getNormalShopDisplayMessage());
					}

					client.sendMessage(message);
				} catch (ShopInvalidStateException e) {
					client.sendMessage(MINI_MESSAGE.deserialize(this.messages.get(Message.TRANSACTION_INVALID_SHOP, client.locale()), StandardTags.defaults()));
				}

			});
		}
	}

	private Component getDisplay(Shop shop, Player client, String input) throws ShopInvalidStateException {
			return MINI_MESSAGE.deserialize(input,
				ButikoTagResolvers.shop(shop, this.economy),
				ButikoTagResolvers.message(this.messages, client.locale()),
				ButikoTagResolvers.lore(shop.product()),
				ButikoTagResolvers.predicate(shop),
				ButikoTagResolvers.enchantments(shop.product())
			);
	}
}
