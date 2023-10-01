package me.undermon.shop;

import java.util.Objects;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class OwnerDataAccessor {
	private final NamespacedKey shopCountKey;

	public OwnerDataAccessor(Plugin plugin) {
		shopCountKey = new NamespacedKey(plugin, "count");
	}

	public int shopCount(Player owner) {
		return Objects.requireNonNull(owner).getPersistentDataContainer().getOrDefault(shopCountKey, PersistentDataType.INTEGER, 0);
	}

	public void incrementShopCount(Player owner) {
		Objects.requireNonNull(owner).getPersistentDataContainer().set(
			shopCountKey, PersistentDataType.INTEGER, shopCount(owner) + 1);
	}

	public void decrementShopCount(Player owner) {
		Objects.requireNonNull(owner).getPersistentDataContainer().set(
			shopCountKey, PersistentDataType.INTEGER, shopCount(owner) - 1);
	}
}
