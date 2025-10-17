/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon;

import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import me.undermon.commands.ShopTabExecutor;
import me.undermon.shop.Shop;
import me.undermon.shop.ShopRepository;
import me.undermon.shop.TransactionResult;
import me.undermon.undrlib.commands.CommandTabExecutor;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;

public final class Butiko extends JavaPlugin implements Listener {
	private static final int BSTATS_ID = 19924;

	private Configuration configuration;
	private Economy economy;
	private Messages messages;
	private final ShopRepository shopRepository = new ShopRepository(this);
	
	@Override
	public void onEnable() {
		
		this.economy = this.getEconomy();

		if (this.economy == null) {
			this.getLogger().severe("No economy plugin found.");
			this.getServer().getPluginManager().disablePlugin(this);
			
			return;
		}
	
		this.messages = new Messages(this, this.economy::format);
		this.configuration = new Configuration(this);
		this.getServer().getPluginManager().registerEvents(this, this);


		CommandTabExecutor shopCommand = new ShopTabExecutor(this, this.shopRepository, this.configuration, this.messages, this.economy);

		this.getCommand("shop").setExecutor(shopCommand);
		this.getCommand("shop").setTabCompleter(shopCommand);

		this.startMetrics();
		
		this.getLogger().info("Butiko started succesfully.");
	}

	private void startMetrics() {
		Metrics metrics = new Metrics(this, BSTATS_ID);

		metrics.addCustomChart(
			new SimplePie("hasCreationFee",
			() -> Boolean.toString(this.configuration.getCreateFee() > 0))
		);
	}

	private Economy getEconomy() {
		var serviceProvider = this.getServer().getServicesManager().getRegistration(Economy.class);

		return (serviceProvider != null) ? serviceProvider.getProvider() : null;
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onTransaction(PlayerItemFrameChangeEvent event) {
		Player client = event.getPlayer();

		if (!client.isSneaking()) {
			return;
		}

		this.shopRepository.find(event.getItemFrame()).ifPresent(shop -> {
			event.setCancelled(true);
			
			boolean isLeftClick = event.getAction() == PlayerItemFrameChangeEvent.ItemFrameChangeAction.REMOVE;
			TransactionResult response = (isLeftClick) ? shop.sell(client, economy) : shop.buy(client, economy);


			client.sendActionBar(this.messages.getMessageFor(response, client.locale()));

			if (response.status() == TransactionResult.TransactionStatus.INVALID_SHOP) {
				shop.stopParticles();
				this.shopRepository.delete(shop);
			}
		});
	}
	
	@EventHandler(ignoreCancelled = true)
	public void onPlayerViewsShop(PlayerItemFrameChangeEvent event) {
		if (event.getPlayer().isSneaking()) {
			return;
		}

		this.shopRepository.find(event.getItemFrame()).ifPresent(shop -> {
			event.setCancelled(true);
			event.getPlayer().sendActionBar(this.messages.shopDisplay(shop, event.getPlayer().locale()));
		});
	}
	
	@EventHandler(ignoreCancelled = true)
	public void removeOnFrameBreak(HangingBreakEvent event) {
		if (event.getEntity() instanceof ItemFrame itemFrame) {
			this.shopRepository.find(itemFrame).ifPresent(
				shop -> {
					shop.stopParticles();
					this.shopRepository.delete(shop);
				}
			);
		}
	}

	private void applyOnlyToShops(List<Entity> entities, Consumer<Shop> action) {
		entities.stream().
			filter(ItemFrame.class::isInstance).
			map(ItemFrame.class::cast).
			map(this.shopRepository::find).
			filter(Optional::isPresent).
			map(Optional::get).
			forEach(action::accept);
	}

	@EventHandler(ignoreCancelled = true)
	public void onShopItemFrameLoad(EntitiesLoadEvent event) {
		applyOnlyToShops(event.getEntities(), Shop::startParticles);	
	}

	@EventHandler(ignoreCancelled = true)
	public void onShopItemFrameUnload(EntitiesUnloadEvent event) {
		applyOnlyToShops(event.getEntities(),
			shop -> {
				shop.stopParticles();
				this.shopRepository.unchache(shop);
			}
		);
	}
}
