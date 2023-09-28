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
// TODO
class ShopDataAccessor {
	private static final Plugin PLUGIN = Butiko.getInstance();
	private static final NamespacedKey ADMIN = new NamespacedKey(PLUGIN, "admin");
	private static final NamespacedKey SELL = new NamespacedKey(PLUGIN, "sell");
	private static final NamespacedKey BUY = new NamespacedKey(PLUGIN, "buy");
	private static final NamespacedKey AMOUNT = new NamespacedKey(PLUGIN, "amount");
	private static final NamespacedKey OWNER = new NamespacedKey(PLUGIN, "owner");
	private static final NamespacedKey PARTICLE_ID = new NamespacedKey(PLUGIN, "particleid");
	private PersistentDataContainer data;

	public ShopDataAccessor(ItemFrame itemFrame) {
		this.data = Objects.requireNonNull(itemFrame).getPersistentDataContainer();
	}

	public double buyPrice() {
		return this.data.get(BUY, PersistentDataType.DOUBLE);
	}

	public double sellPrice() {
		return this.data.get(SELL, PersistentDataType.DOUBLE);
	}

	public void setBuyPrice(double price) {
		this.data.set(BUY, PersistentDataType.DOUBLE, price);
	}

	public void setSellPrice(double price) {
		this.data.set(SELL, PersistentDataType.DOUBLE, price);
	}

	public void setOwner(OfflinePlayer player) {
		this.data.set(OWNER, PersistentDataType.BYTE_ARRAY, serializeOfflinePlayer(player));
	}

	public OfflinePlayer owner() {
			return deserializeOfflinePlayer(this.data.get(OWNER, PersistentDataType.BYTE_ARRAY));
	}

	public static byte[] serializeOfflinePlayer(OfflinePlayer player) {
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

	public int amount() {
		return this.data.get(AMOUNT, PersistentDataType.INTEGER);
	}

	public void setAmount(int amount) {
		this.data.set(AMOUNT, PersistentDataType.INTEGER, amount);
	}

	public boolean isAdmin() {
		return this.data.get(ADMIN, PersistentDataType.BOOLEAN);
	}

	public static boolean isAdmin(ItemFrame itemFrame) {
		return itemFrame.getPersistentDataContainer().get(ADMIN, PersistentDataType.BOOLEAN);
	}

	public void setAdmin(boolean isAdmin) {
		this.data.set(ADMIN, PersistentDataType.BOOLEAN, isAdmin);
	}

	public int particleId() {
		return this.data.get(PARTICLE_ID, PersistentDataType.INTEGER);
	}

	public void setParticleId(int id) {
		this.data.set(PARTICLE_ID, PersistentDataType.INTEGER, id);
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
