/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.shop;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class ShopRepository {
	private static final Map<UUID, Shop> CACHE = new HashMap<>();

	private final NamespacedKey ownerKey;
	private final NamespacedKey amountKey;
	private final NamespacedKey buyPriceKey;
	private final NamespacedKey sellPriceKey;
	private final NamespacedKey classKey;
	private final Plugin plugin;


	public ShopRepository(Plugin plugin) {
		this.plugin = plugin;
		
		this.ownerKey = new NamespacedKey(plugin, "owner");
		this.amountKey = new NamespacedKey(plugin, "amount");
		this.buyPriceKey = new NamespacedKey(plugin, "buy");
		this.sellPriceKey = new NamespacedKey(plugin, "sell");
		this.classKey = new NamespacedKey(plugin, "class");
	}

	public void unchache(Shop shop) {
		CACHE.remove(shop.itemFrame.getUniqueId());
	}

	public void save(Shop shop) {
		CACHE.put(shop.getItemFrame().getUniqueId(), shop);

		var container = shop.getItemFrame().getPersistentDataContainer();

		container.set(ownerKey, PersistentDataType.BYTE_ARRAY, shop.getOwner());
		container.set(amountKey, PersistentDataType.INTEGER, shop.product().getAmount());
		container.set(buyPriceKey, PersistentDataType.DOUBLE, shop.buyPrice());
		container.set(sellPriceKey, PersistentDataType.DOUBLE, shop.sellPrice());
		container.set(classKey, PersistentDataType.STRING, shop.getClass().getName());		
	}

	public void delete(Shop shop) {
		CACHE.remove(shop.itemFrame.getUniqueId());
		
		PersistentDataContainer container = shop.getItemFrame().getPersistentDataContainer();

		container.remove(ownerKey);
		container.remove(amountKey);
		container.remove(buyPriceKey);
		container.remove(sellPriceKey);
		container.remove(classKey);
	}
	
	public Optional<Shop> find(ItemFrame itemframe) {
		if (CACHE.containsKey(itemframe.getUniqueId())) {
		 return Optional.of(CACHE.get(itemframe.getUniqueId()));
		}
	
		var container = itemframe.getPersistentDataContainer();

		if (!container.getKeys().containsAll(List.of(this.ownerKey, this.amountKey, this.buyPriceKey, this.sellPriceKey, this.classKey))) {
			return Optional.empty();
		}
		
		byte[] owner = container.get(ownerKey, PersistentDataType.BYTE_ARRAY);
		int amount = container.get(amountKey, PersistentDataType.INTEGER);
		double buyPrice  = container.get(buyPriceKey, PersistentDataType.DOUBLE);
		double sellPrice = container.get(sellPriceKey, PersistentDataType.DOUBLE);
		String className = container.get(classKey, PersistentDataType.STRING);

		try {
			Class cls = Class.forName(className);
			
			var constructor = cls.getConstructor(Plugin.class, ItemFrame.class, byte[].class, ItemStack.class, double.class, double.class);

			Object object = constructor.newInstance(this.plugin, itemframe, owner, itemframe.getItem().asQuantity(amount), buyPrice, sellPrice);
			
			return Optional.of((Shop) object);

		} catch (
			ClassNotFoundException | InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
			this.plugin.getLogger().severe(e.getMessage());
		}
		
		return Optional.empty();
	}

}
