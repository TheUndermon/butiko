package me.undermon.shop;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

class ShopDataAccessor {
	private final NamespacedKey particleIdKey;
	private final NamespacedKey ownerKey;
	private final NamespacedKey amountKey;
	private final NamespacedKey buyPriceKey;
	private final NamespacedKey sellPriceKey;
	private final NamespacedKey isAdminKey;

	public ShopDataAccessor(Plugin plugin) {
		isAdminKey = new NamespacedKey(plugin, "admin");
		sellPriceKey = new NamespacedKey(plugin, "sell");
		buyPriceKey = new NamespacedKey(plugin, "buy");
		amountKey = new NamespacedKey(plugin, "amount");
		ownerKey = new NamespacedKey(plugin, "owner");
		particleIdKey = new NamespacedKey(plugin, "particleid");
	}

	public double buyPrice(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(buyPriceKey, PersistentDataType.DOUBLE);
	}

	public double sellPrice(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(sellPriceKey, PersistentDataType.DOUBLE);
	}

	public void setBuyPrice(double price, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(buyPriceKey, PersistentDataType.DOUBLE, price);
	}

	public void setSellPrice(double price, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(sellPriceKey, PersistentDataType.DOUBLE, price);
	}

	public void setOwner(OfflinePlayer player, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(ownerKey, PersistentDataType.BYTE_ARRAY, serializeOfflinePlayer(player));
	}

	public OfflinePlayer owner(ItemFrame itemFrame) {
			return deserializeOfflinePlayer(Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(ownerKey, PersistentDataType.BYTE_ARRAY));
	}

	public byte[] serializeOfflinePlayer(OfflinePlayer player) {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

		try (var objectOutput = new BukkitObjectOutputStream(outputStream)) {
			objectOutput.writeObject(player);

			return outputStream.toByteArray();
		} catch (IOException e) {
			e.printStackTrace();
			return new byte[] {};
		}
	}

	private OfflinePlayer deserializeOfflinePlayer(byte[] data) {
		ByteArrayInputStream inputStream = new ByteArrayInputStream(data);

		try (var objectInput = new BukkitObjectInputStream(inputStream)) {
			return (OfflinePlayer) objectInput.readObject();

		} catch (IOException | ClassNotFoundException e) {
			e.printStackTrace();
			return null;
		}
	}

	public int amount(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(amountKey, PersistentDataType.INTEGER);
	}

	public void setAmount(int amount, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(amountKey, PersistentDataType.INTEGER, amount);
	}

	public boolean isAdmin(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(isAdminKey, PersistentDataType.BOOLEAN);
	}

	public void setAdmin(boolean isAdmin, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(isAdminKey, PersistentDataType.BOOLEAN, isAdmin);
	}

	public int particleId(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(particleIdKey, PersistentDataType.INTEGER);
	}

	public void setParticleId(int id, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(particleIdKey, PersistentDataType.INTEGER, id);
	}

	public boolean isShop(ItemFrame itemframe) {
		return Objects.requireNonNull(itemframe, "itemframe is null").
			getPersistentDataContainer().has(ownerKey, PersistentDataType.BYTE_ARRAY);
	}

	public void write(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isAdmin) {
		PersistentDataContainer container = Objects.requireNonNull(itemFrame).getPersistentDataContainer();

		container.set(ownerKey, PersistentDataType.BYTE_ARRAY, serializeOfflinePlayer(owner));
		container.set(amountKey, PersistentDataType.INTEGER, amount);
		container.set(buyPriceKey, PersistentDataType.DOUBLE, buyPrice);
		container.set(sellPriceKey, PersistentDataType.DOUBLE, sellPrice);
		container.set(isAdminKey, PersistentDataType.BOOLEAN, isAdmin);
	}

	public void clear(ItemFrame itemFrame) {
		PersistentDataContainer container = Objects.requireNonNull(itemFrame).getPersistentDataContainer();

		container.remove(ownerKey);
		container.remove(amountKey);
		container.remove(buyPriceKey);
		container.remove(sellPriceKey);
		container.remove(isAdminKey);
		container.remove(particleIdKey);
	}
}
