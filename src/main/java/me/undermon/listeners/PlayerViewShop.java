package me.undermon.listeners;

import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent.ItemFrameChangeAction;
import me.undermon.Configuration;
import me.undermon.shop.Shop;
import me.undermon.shop.Shops;
import me.undermon.shop.Shops.ShopResponse;
import me.undermon.text.ButikoTagResolvers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.milkbowl.vault.economy.Economy;

public final class PlayerViewShop implements Listener {
	private final Configuration configuration;
	private final Economy economy;
	private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
	private final Shops shops;

	public PlayerViewShop(Configuration configuration, Economy economy, Shops shops) {
		this.configuration = configuration;
		this.economy = economy;
		this.shops = shops;
	}

	@EventHandler(ignoreCancelled = true)
	public void onPlayerViewsShop(PlayerItemFrameChangeEvent event) {
		if (!event.getPlayer().isSneaking()) {
			shops.getAt(event.getItemFrame()).ifPresent(shop -> {
				event.setCancelled(true);


				Component message = getDisplay(shop, this.configuration.getNormalShopDisplayMessage());

				event.getPlayer().sendMessage(message);
			});
		}
	}

	private Component getDisplay(Shop shop, String input) {
		return MINI_MESSAGE.deserialize(input,
			ButikoTagResolvers.owner(shop.owner()),
			ButikoTagResolvers.product(shop.product()),
			ButikoTagResolvers.amount(shop.amount()),
			ButikoTagResolvers.stock(shop.stock()),
			ButikoTagResolvers.buyPrice(this.economy.format(shop.buyPrice())),
			ButikoTagResolvers.sellPrice(this.economy.format(shop.sellPrice())),
			ButikoTagResolvers.lore(shop.product()),
			ButikoTagResolvers.enchantments(shop.product())
		);
	}
}
