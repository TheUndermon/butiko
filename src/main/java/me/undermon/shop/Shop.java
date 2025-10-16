/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.shop;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.BlockFace;

public abstract class Shop {

	private static final Sound SELL_SOUND =
		Sound.sound(Key.key("entity.item_frame.add_item"), Sound.Source.NEUTRAL, 1F, 1F);
	private static final Sound BUY_SOUND =
		Sound.sound(Key.key("entity.item_frame.remove_item"), Sound.Source.NEUTRAL, 1F, 1F);

	protected final ItemFrame itemFrame;
	protected final Double buyPrice;
	protected final Double sellPrice;
	protected final ItemStack product;
	private final Plugin plugin;

	protected Shop(Plugin plugin, ItemFrame itemFrame, ItemStack product, double buyPrice, double sellPrice) {
		this.itemFrame = Objects.requireNonNull(itemFrame);

		this.plugin = plugin;
		this.product = product;
		this.buyPrice = buyPrice;
		this.sellPrice = sellPrice;
	}

	public enum Transaction {
		SOLD_SUCCESFULLY,
		BOUGHT_SUCCESFULLY,
		BUY_ONLY,
		SELL_ONLY,
		SHOP_INSUFFICIENT_STOCK,
		SHOP_INSUFFICIENT_FUNDS,
		SHOP_INSUFFICIENT_SPACE,
		CLIENT_INSUFFICIENT_FUNDS,
		CLIENT_INSUFFICIENT_SPACE,
		CLIENT_INSUFFICIENT_ITEMS,
		INVALID_SHOP,
		UNKNOWN_FAILURE;

		public boolean isSuccess() {
			return this.equals(SOLD_SUCCESFULLY) || this.equals(BOUGHT_SUCCESFULLY);
		}
	}

	ItemFrame getItemFrame() {
		return itemFrame;
	}

	protected abstract boolean hasValidHoldingBlock();

	protected abstract Transaction onBuy(Player client, Economy economy);

	protected abstract Transaction onSell(Player client, Economy economy);

	protected abstract int onStock();
	
	public abstract boolean isOwner(Object object);
	
	public abstract Optional<String> getOwnerName();
	
	protected abstract Object getOwner();
	
	public boolean isValid() {
		return (
			this.itemFrame.isValid() &&
			this.itemFrame.getItem().getType() != Material.AIR &&
			this.hasValidHoldingBlock()
		);
	}

	public final int stock() {
		if (this.isValid()) {
			return this.onStock();
		} else {
			return 0;
		}
	}

	public final Transaction buy(Player client, Economy economy)  {
		if (!this.isValid()) {
			return Transaction.SHOP_INSUFFICIENT_STOCK;
		}

		if (this.buyPrice() == 0) {
			return Transaction.SELL_ONLY;
		}

		if (this.onStock() == 0) {
			return Transaction.SHOP_INSUFFICIENT_STOCK;
		}

		if (!economy.has(client, this.buyPrice)) {
			return Transaction.CLIENT_INSUFFICIENT_FUNDS;
		}

		if (Shop.capacityOf(client.getInventory().getStorageContents(), this.product) < this.product.getAmount()) {
			return Transaction.CLIENT_INSUFFICIENT_SPACE;
		}

		Transaction response = this.onBuy(client, economy);
		
		if (response.isSuccess()) {
			this.itemFrame.getWorld().playSound(BUY_SOUND, this.itemFrame);
		}

		return response;
	}

	public final Transaction sell(Player client, Economy economy) {
		if (!this.isValid()) {
			return Transaction.INVALID_SHOP;
		}

		if (this.sellPrice == 0) {
			return Transaction.BUY_ONLY;
		}

		if (!client.getInventory().containsAtLeast(this.product, this.product.getAmount())) {
			return Transaction.CLIENT_INSUFFICIENT_ITEMS;
		}

		Transaction response = this.onSell(client, economy);
		
		if (response.isSuccess()) {
			this.itemFrame.getWorld().playSound(SELL_SOUND, this.itemFrame);			
		}

		return response;
	}

	public final double buyPrice() {
		return this.buyPrice;
	}

	public final double sellPrice() {
		return this.sellPrice;
	}

	public final ItemStack product() {
		return new ItemStack(this.product);
	}


	private static final Map<UUID, Integer> ACTIVE_PARTICLES = new HashMap<>();
	private static final Random RANDOM = new Random();
	private static final int PARTICLE_TIME_INTERVAL = 20;
	
	public final void startParticles() {
		Location itemFramelocation = this.itemFrame.getLocation();
		BlockFace facing = this.itemFrame.getFacing();

		final double offsetRatio = 0.15;
		
		final double offSetX = facing.getModX() * offsetRatio;
		final double offSetY = facing.getModY() * offsetRatio;
		final double offSetZ = facing.getModZ() * offsetRatio;
		
		final double spread = 0.15;
		
		double spreadX = facing.getModX() == 0 ? spread : 0.0;
		double spreadY = facing.getModY() == 0 ? spread : 0.0;
		double spreadZ = facing.getModZ() == 0 ? spread : 0.0;

		var particleLocation = itemFramelocation.add(offSetX, offSetY, offSetZ);
		
		final Runnable task = () -> {
			itemFramelocation.getWorld().spawnParticle(
				Particle.COMPOSTER,
				particleLocation,
				1,
				spreadX,
				spreadY,
				spreadZ
			);
		};
		
		final int startDelay = RANDOM.nextInt(0, 21);

		int taskId = this.plugin.getServer().getScheduler().
			runTaskTimer(this.plugin, task, startDelay, PARTICLE_TIME_INTERVAL).getTaskId();
		
		ACTIVE_PARTICLES.put(itemFrame.getUniqueId(), taskId);
	}

	public final void stopParticles() {
		if (ACTIVE_PARTICLES.containsKey(this.itemFrame.getUniqueId())) {
			this.plugin.getServer().getScheduler().cancelTask(ACTIVE_PARTICLES.get(itemFrame.getUniqueId()));

			ACTIVE_PARTICLES.remove(itemFrame.getUniqueId());
		}
	}

	static int capacityOf(ItemStack[] storage, ItemStack itemstack) {
		int emptySlots = (int) Stream.of(storage).filter(Objects::isNull).count();
	
		int total =	Stream.of(storage).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			mapToInt(ItemStack::getAmount).
			sum();
	
		int stacksUsed = (int) Stream.of(storage).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			count();
		
		int leftoverCapacity = stacksUsed * itemstack.getMaxStackSize() - total;
		int emptySlotsCapacity = emptySlots * itemstack.getMaxStackSize();
	
		return emptySlotsCapacity + leftoverCapacity;
	}

	static Block getBlockHolding(ItemFrame itemframe) {
		return itemframe.getWorld().getBlockAt(itemframe.getLocation()).getRelative(itemframe.getAttachedFace());
	}

}
