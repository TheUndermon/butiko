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

public final class ShopHandler {
	private final Plugin plugin;
	private static final Map<UUID, Shop> SHOPS_CACHE = new HashMap<>();

	private final NamespacedKey ownerKey;
	private final NamespacedKey amountKey;
	private final NamespacedKey buyPriceKey;
	private final NamespacedKey sellPriceKey;
	private final NamespacedKey isServerOwned;

	public ShopHandler(Plugin plugin) {
		this.plugin = plugin;

		this.isServerOwned = new NamespacedKey(plugin, "admin");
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
		this.clearData(shop.itemFrame);
	}

	public Shop createPlayerShop(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		return this.createShop(itemFrame, owner, amount, buyPrice, sellPrice, false);
	}

	public boolean hasValidContainerPlayerShop(ItemFrame itemFrame) {
		return PlayerShop.isHolderBlockValid(itemFrame);
	}

	public Shop createServerShop(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		return this.createShop(itemFrame, owner, amount, buyPrice, sellPrice, true);
	}

	public boolean hasValidContainerServerShop(ItemFrame itemFrame) {
		return ServerShop.isHolderBlockValid(itemFrame);
	}

	private Shop createShop(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isServerOwned) {
		Objects.requireNonNull(itemFrame);
		Objects.requireNonNull(owner);

		boolean hasItemInItemframe = itemFrame.isValid() && itemFrame.getItem().getType() != Material.AIR;
		boolean pricesArePositive = buyPrice > 0 || sellPrice > 0;
		boolean isValidAmount = amount >= 1 && amount <= itemFrame.getItem().getMaxStackSize();
		boolean hasValidHoldingBlock = (isServerOwned) ? ServerShop.isHolderBlockValid(itemFrame) : PlayerShop.isHolderBlockValid(itemFrame);

		if (!hasItemInItemframe) {
			throw new IllegalShopException("Itemframe must contain an item");
		} else if (!hasValidHoldingBlock) {
			throw new IllegalShopException("Block holding itemframe is not valid");
		} else if (!pricesArePositive) {
			throw new IllegalShopException("Prices must be positive");
		} else if (!isValidAmount) {
			throw new IllegalShopException("Amount is not valid");
		} else if (this.getShop(itemFrame).isPresent()) {
			throw new IllegalShopException("Itemframe is already a shop");
		} else {
			this.writeData(itemFrame, owner, amount, buyPrice, sellPrice, isServerOwned);
			
			Shop shop = this.getShop(itemFrame).orElseThrow();

			shop.startParticles();

			SHOPS_CACHE.put(itemFrame.getUniqueId(), shop);

			return shop;
		}
	}

	public Optional<Shop> getShop(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);
		
		Shop shop = SHOPS_CACHE.get(itemFrame.getUniqueId());
			
		if (shop == null && this.hasData(itemFrame)) {
			PersistentDataContainer container = itemFrame.getPersistentDataContainer();

			OfflinePlayer owner = this.deserializeOfflinePlayer(container.get(this.ownerKey, PersistentDataType.BYTE_ARRAY));
			ItemStack product = itemFrame.getItem().asQuantity(container.get(this.amountKey, PersistentDataType.INTEGER));
			double buyPrice = container.get(this.buyPriceKey, PersistentDataType.DOUBLE);
			double sellPrice = container.get(this.sellPriceKey, PersistentDataType.DOUBLE);
	
			if (Boolean.TRUE.equals(container.get(this.isServerOwned, PersistentDataType.BOOLEAN))) {
				shop = new ServerShop(this.plugin, itemFrame, owner, product, buyPrice, sellPrice);
			} else {
				shop =  new PlayerShop(this.plugin, itemFrame, owner, product, buyPrice, sellPrice);
			}

			SHOPS_CACHE.put(itemFrame.getUniqueId(), shop);
		}
	
		return Optional.ofNullable(shop);
	}

	private boolean hasData(ItemFrame itemFrame) {
		PersistentDataContainer container = itemFrame.getPersistentDataContainer();

		return container.getKeys().containsAll(List.of(this.isServerOwned, this.ownerKey, this.amountKey, this.buyPriceKey, this.sellPriceKey));
	}
	
	private void writeData(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isAdmin) {
		PersistentDataContainer container = itemFrame.getPersistentDataContainer();

		container.set(ownerKey, PersistentDataType.BYTE_ARRAY, serializeOfflinePlayer(Objects.requireNonNull(owner)));
		container.set(amountKey, PersistentDataType.INTEGER, amount);
		container.set(buyPriceKey, PersistentDataType.DOUBLE, buyPrice);
		container.set(sellPriceKey, PersistentDataType.DOUBLE, sellPrice);
		container.set(isServerOwned, PersistentDataType.BOOLEAN, isAdmin);
	}

	private void clearData(ItemFrame itemFrame) {
		PersistentDataContainer container = itemFrame.getPersistentDataContainer();

		container.remove(ownerKey);
		container.remove(amountKey);
		container.remove(buyPriceKey);
		container.remove(sellPriceKey);
		container.remove(isServerOwned);
	}

	private byte[] serializeOfflinePlayer(OfflinePlayer player) {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

		try (var objectOutput = new BukkitObjectOutputStream(outputStream)) {
			objectOutput.writeObject(player);

			return outputStream.toByteArray();
		} catch (IOException e) {
			return new byte[] {};
		}
	}

	private OfflinePlayer deserializeOfflinePlayer(byte[] data) {
		ByteArrayInputStream inputStream = new ByteArrayInputStream(data);

		try (var objectInput = new BukkitObjectInputStream(inputStream)) {
			return (OfflinePlayer) objectInput.readObject();

		} catch (IOException | ClassNotFoundException e) {
			return null;
		}
	}

}
