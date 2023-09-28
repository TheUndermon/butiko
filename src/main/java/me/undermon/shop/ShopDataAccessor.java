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

import me.undermon.Butiko;
class ShopDataAccessor {
	private static final Plugin PLUGIN = Butiko.getInstance();
	private static final NamespacedKey ADMIN = new NamespacedKey(PLUGIN, "admin");
	private static final NamespacedKey SELL = new NamespacedKey(PLUGIN, "sell");
	private static final NamespacedKey BUY = new NamespacedKey(PLUGIN, "buy");
	private static final NamespacedKey AMOUNT = new NamespacedKey(PLUGIN, "amount");
	private static final NamespacedKey OWNER = new NamespacedKey(PLUGIN, "owner");
	private static final NamespacedKey PARTICLE_ID = new NamespacedKey(PLUGIN, "particleid");

	private ShopDataAccessor() {}

	public static  double buyPrice(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(BUY, PersistentDataType.DOUBLE);
	}

	public static  double sellPrice(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(SELL, PersistentDataType.DOUBLE);
	}

	public static  void setBuyPrice(double price, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(BUY, PersistentDataType.DOUBLE, price);
	}

	public static  void setSellPrice(double price, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(SELL, PersistentDataType.DOUBLE, price);
	}

	public static  void setOwner(OfflinePlayer player, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(OWNER, PersistentDataType.BYTE_ARRAY, serializeOfflinePlayer(player));
	}

	public static  OfflinePlayer owner(ItemFrame itemFrame) {
			return deserializeOfflinePlayer(Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(OWNER, PersistentDataType.BYTE_ARRAY));
	}

	public static  byte[] serializeOfflinePlayer(OfflinePlayer player) {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

		try (var objectOutput = new BukkitObjectOutputStream(outputStream)) {
			objectOutput.writeObject(player);

			return outputStream.toByteArray();
		} catch (IOException e) {
			e.printStackTrace();
			return new byte[] {};
		}
	}

	private static OfflinePlayer deserializeOfflinePlayer(byte[] data) {
		ByteArrayInputStream inputStream = new ByteArrayInputStream(data);

		try (var objectInput = new BukkitObjectInputStream(inputStream)) {
			return (OfflinePlayer) objectInput.readObject();

		} catch (IOException | ClassNotFoundException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static  int amount(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(AMOUNT, PersistentDataType.INTEGER);
	}

	public static  void setAmount(int amount, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(AMOUNT, PersistentDataType.INTEGER, amount);
	}

	public static boolean isAdmin(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(ADMIN, PersistentDataType.BOOLEAN);
	}

	public static  void setAdmin(boolean isAdmin, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(ADMIN, PersistentDataType.BOOLEAN, isAdmin);
	}

	public static  int particleId(ItemFrame itemFrame) {
		return Objects.requireNonNull(itemFrame).getPersistentDataContainer().get(PARTICLE_ID, PersistentDataType.INTEGER);
	}

	public static  void setParticleId(int id, ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame).getPersistentDataContainer().set(PARTICLE_ID, PersistentDataType.INTEGER, id);
	}

	public static boolean isShop(ItemFrame itemframe) {
		return Objects.requireNonNull(itemframe, "itemframe is null").
			getPersistentDataContainer().has(OWNER, PersistentDataType.BYTE_ARRAY);
	}

	public static void write(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isAdmin) {
		PersistentDataContainer container = Objects.requireNonNull(itemFrame).getPersistentDataContainer();

		container.set(OWNER, PersistentDataType.BYTE_ARRAY, serializeOfflinePlayer(owner));
		container.set(AMOUNT, PersistentDataType.INTEGER, amount);
		container.set(BUY, PersistentDataType.DOUBLE, buyPrice);
		container.set(SELL, PersistentDataType.DOUBLE, sellPrice);
		container.set(ADMIN, PersistentDataType.BOOLEAN, isAdmin);
	}

	public static void clear(ItemFrame itemFrame) {
		PersistentDataContainer container = Objects.requireNonNull(itemFrame).getPersistentDataContainer();

		container.remove(OWNER);
		container.remove(AMOUNT);
		container.remove(BUY);
		container.remove(SELL);
		container.remove(ADMIN);
	}
}
