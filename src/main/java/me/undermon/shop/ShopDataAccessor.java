package me.undermon.shop;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

public class ShopDataAccessor {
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

	public Optional<Double> buyPrice(ItemFrame itemFrame) {
		Double value = Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(buyPriceKey, PersistentDataType.DOUBLE);

		return Optional.ofNullable(value);
	}

	public Optional<Double> sellPrice(ItemFrame itemFrame) {
		Double value = Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(sellPriceKey, PersistentDataType.DOUBLE);
		
		return Optional.ofNullable(value);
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

	public Optional<OfflinePlayer> owner(ItemFrame itemFrame) {
		OfflinePlayer value = deserializeOfflinePlayer(Objects.requireNonNull(itemFrame).getPersistentDataContainer().
			getOrDefault(ownerKey, PersistentDataType.BYTE_ARRAY, new byte[] {}));
		
		return Optional.ofNullable(value);
	}

	public byte[] serializeOfflinePlayer(OfflinePlayer player) {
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

	public Optional<Integer> amount(ItemFrame itemFrame) {
		Integer value = Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(amountKey, PersistentDataType.INTEGER);
		
		return Optional.ofNullable(value);
	}

	public void setAmount(int amount, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(amountKey, PersistentDataType.INTEGER, amount);
	}

	public Optional<Boolean> isAdmin(ItemFrame itemFrame) {
		Boolean value = Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(isAdminKey, PersistentDataType.BOOLEAN);
		
		return Optional.ofNullable(value);
	}

	public void setAdmin(boolean isAdmin, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(isAdminKey, PersistentDataType.BOOLEAN, isAdmin);
	}

	public Optional<Integer> particleId(ItemFrame itemFrame) {
		Integer value = Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(particleIdKey, PersistentDataType.INTEGER);
		
		return Optional.ofNullable(value);
	}

	public void setParticleId(int id, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(particleIdKey, PersistentDataType.INTEGER, id);
	}

	public boolean hasShopData(ItemFrame itemframe) {
		Objects.requireNonNull(itemframe);

		return this.owner(itemframe).isPresent() && this.amount(itemframe).isPresent() &&
			this.buyPrice(itemframe).isPresent() && this.sellPrice(itemframe).isPresent() && this.isAdmin(itemframe).isPresent();
	}

	public boolean hasAnyShopData(ItemFrame itemframe) {
		Objects.requireNonNull(itemframe);

		return this.owner(itemframe).isPresent() || this.amount(itemframe).isPresent() ||
			this.buyPrice(itemframe).isPresent() || this.sellPrice(itemframe).isPresent() || this.isAdmin(itemframe).isPresent();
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
