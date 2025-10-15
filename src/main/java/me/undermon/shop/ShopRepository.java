/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.shop;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

public final class ShopRepository {
	private final Plugin plugin;
	private static final Map<UUID, Shop> SHOPS_CACHE = new HashMap<>();

	private final NamespacedKey ownerKey;
	private final NamespacedKey amountKey;
	private final NamespacedKey buyPriceKey;
	private final NamespacedKey sellPriceKey;

	public ShopRepository(Plugin plugin) {
		this.plugin = plugin;

		this.ownerKey = new NamespacedKey(plugin, "owner");
		this.amountKey = new NamespacedKey(plugin, "amount");
		this.buyPriceKey = new NamespacedKey(plugin, "buy");
		this.sellPriceKey = new NamespacedKey(plugin, "sell");
	}

	public void removeFromCache(Shop shop) {
		SHOPS_CACHE.remove(shop.itemFrame.getUniqueId());
	}

	public void remove(Shop shop) {
		shop.stopParticles();
		SHOPS_CACHE.remove(shop.itemFrame.getUniqueId());
		this.clearAnyData(shop.itemFrame);
	}

	public PlayerShop createPlayerShop(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		Objects.requireNonNull(itemFrame);
		Objects.requireNonNull(owner);

		boolean hasItemInItemframe = itemFrame.isValid() && itemFrame.getItem().getType() != Material.AIR;
		boolean pricesArePositive = buyPrice > 0 || sellPrice > 0;
		boolean isValidAmount = amount >= 1 && amount <= itemFrame.getItem().getMaxStackSize();
		boolean hasValidHoldingBlock = PlayerShop.isHolderBlockValid(itemFrame);

		if (!hasItemInItemframe) {
			throw new IllegalArgumentException("Itemframe must contain an item");
		} else if (!hasValidHoldingBlock) {
			throw new IllegalArgumentException("Block holding itemframe is not valid");
		} else if (!pricesArePositive) {
			throw new IllegalArgumentException("Prices must be positive");
		} else if (!isValidAmount) {
			throw new IllegalArgumentException("Amount is not valid");
		} else if (this.getShop(itemFrame).isPresent()) {
			throw new IllegalArgumentException("Itemframe is already a shop");
		}

		var container = itemFrame.getPersistentDataContainer();

		container.set(ownerKey, PersistentDataType.BYTE_ARRAY, serializeOfflinePlayer(Objects.requireNonNull(owner)));
		container.set(amountKey, PersistentDataType.INTEGER, amount);
		container.set(buyPriceKey, PersistentDataType.DOUBLE, buyPrice);
		container.set(sellPriceKey, PersistentDataType.DOUBLE, sellPrice);
		
		Shop shop = this.getShop(itemFrame).orElseThrow();

		shop.startParticles();

		SHOPS_CACHE.put(itemFrame.getUniqueId(), shop);

		return (PlayerShop) shop;
	}

	public ServerShop createServerShop(ItemFrame itemFrame , int amount, double buyPrice, double sellPrice) {
		Objects.requireNonNull(itemFrame);

		boolean hasItemInItemframe = itemFrame.isValid() && itemFrame.getItem().getType() != Material.AIR;
		boolean pricesArePositive = buyPrice > 0 || sellPrice > 0;
		boolean isValidAmount = amount >= 1 && amount <= itemFrame.getItem().getMaxStackSize();
		boolean hasValidHoldingBlock = ServerShop.isHolderBlockValid(itemFrame);

		if (!hasItemInItemframe) {
			throw new IllegalArgumentException("Itemframe must contain an item");
		} else if (!hasValidHoldingBlock) {
			throw new IllegalArgumentException("Block holding itemframe is not valid");
		} else if (!pricesArePositive) {
			throw new IllegalArgumentException("Prices must be positive");
		} else if (!isValidAmount) {
			throw new IllegalArgumentException("Amount is not valid");
		} else if (this.getShop(itemFrame).isPresent()) {
			throw new IllegalArgumentException("Itemframe is already a shop");
		}

		var container = itemFrame.getPersistentDataContainer();

		container.set(amountKey, PersistentDataType.INTEGER, amount);
		container.set(buyPriceKey, PersistentDataType.DOUBLE, buyPrice);
		container.set(sellPriceKey, PersistentDataType.DOUBLE, sellPrice);
		
		Shop shop = this.getShop(itemFrame).orElseThrow();

		shop.startParticles();

		SHOPS_CACHE.put(itemFrame.getUniqueId(), shop);

		return (ServerShop) shop;
	}

	public Optional<Shop> getShop(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);
		
		Shop shop = SHOPS_CACHE.get(itemFrame.getUniqueId());
		PersistentDataContainer container = itemFrame.getPersistentDataContainer();
			
		if (shop == null && container.getKeys().containsAll(List.of(this.amountKey, this.buyPriceKey, this.sellPriceKey))) {

			ItemStack product = itemFrame.getItem().asQuantity(container.get(this.amountKey, PersistentDataType.INTEGER));
			double buyPrice = container.get(this.buyPriceKey, PersistentDataType.DOUBLE);
			double sellPrice = container.get(this.sellPriceKey, PersistentDataType.DOUBLE);
			
			if (container.has(ownerKey)) {
				var owner = deserializeOfflinePlayer(container.get(this.ownerKey, PersistentDataType.BYTE_ARRAY));

				shop =  new PlayerShop(this.plugin, itemFrame, owner, product, buyPrice, sellPrice);
			} else {
				shop = new ServerShop(this.plugin, itemFrame, product, buyPrice, sellPrice);
			}

			SHOPS_CACHE.put(itemFrame.getUniqueId(), shop);
		}
	
		return Optional.ofNullable(shop);
	}

	private void clearAnyData(ItemFrame itemFrame) {
		PersistentDataContainer container = itemFrame.getPersistentDataContainer();

		container.remove(ownerKey);
		container.remove(amountKey);
		container.remove(buyPriceKey);
		container.remove(sellPriceKey);
	}

	private static byte[] serializeOfflinePlayer(OfflinePlayer player) {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

		try (var objectOutput = new BukkitObjectOutputStream(outputStream)) {
			objectOutput.writeObject(player);

			return outputStream.toByteArray();
		} catch (IOException e) {
			return new byte[] {};
		}
	}

	private static OfflinePlayer deserializeOfflinePlayer(byte[] data) {
		ByteArrayInputStream inputStream = new ByteArrayInputStream(data);

		try (var objectInput = new BukkitObjectInputStream(inputStream)) {
			return (OfflinePlayer) objectInput.readObject();

		} catch (IOException | ClassNotFoundException e) {
			return null;
		}
	}

}
