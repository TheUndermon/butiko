package me.undermon.commands;

import java.util.Objects;
import java.util.function.IntUnaryOperator;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

final class PlayerDataAccessor {
	private static final String PREFIX = "count_";
	private Plugin plugin;
	
	public PlayerDataAccessor(Plugin plugin) {
		this.plugin = plugin;
	}
	
	public int shopCount(Player owner, String name) {
		NamespacedKey key = getKey(name);
		
		return Objects.requireNonNull(owner).getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
	}

	public void incrementShopCount(Player owner, String name) {
		updateValue(owner, name, count -> count + 1);
	}
	
	public void decrementShopCount(Player owner, String name) {
		updateValue(owner, name, count -> count - 1);
	}

	private void updateValue(Player owner, String name, IntUnaryOperator operation) {
		Objects.requireNonNull(owner).getPersistentDataContainer().set(
		getKey(name), PersistentDataType.INTEGER, Math.max(0, operation.applyAsInt(shopCount(owner, name))));
	}

	private NamespacedKey getKey(String name) {
		return new NamespacedKey(this.plugin, PREFIX + name);
	}
}
