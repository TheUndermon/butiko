package me.undermon.text;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public class ButikoTagResolvers {
	private static boolean hasPAPI = false;
	
	private ButikoTagResolvers() {}

	public static boolean isHasPAPI() {
		return hasPAPI;
	}

	public static void setHasPAPI(boolean hasPAPI) {
		ButikoTagResolvers.hasPAPI = hasPAPI;
	}

	public static TagResolver owner(OfflinePlayer owner) {
		return Placeholder.component("owner", Component.text(owner.getName()));
	}

	public static TagResolver product(ItemStack product) {
		return Placeholder.component("product", Component.translatable(product));
	}

	public static TagResolver amount(int amount) {
		return Placeholder.component("amount", Component.text(amount));
	}

	public static TagResolver stock(int stock, int amount) {
		return Placeholder.component("stock", 
				Component.text((stock < Integer.MAX_VALUE) ? String.valueOf(stock / amount) : "∞"));
	}

	public static TagResolver buyPrice(String price) {
		return Placeholder.component("buy", Component.text(price));
	}

	public static TagResolver sellPrice(String price) {
		return Placeholder.component("sell", Component.text(price));
	}

	public static TagResolver enchantments(ItemStack product) {
		return TagResolver.resolver("enchantments", (args, context) -> {
			Component prefix = Component.text(args.pop().toString());
			Component infix = Component.text(args.pop().toString());
			Component sufix = Component.text(args.pop().toString());
			
			ItemMeta itemeta = product.getItemMeta();
			Map<Enchantment, Integer> enchants = (itemeta instanceof EnchantmentStorageMeta storage) ?
			storage.getStoredEnchants() : itemeta.getEnchants();
			
			Builder lore = Component.text();
			List<Entry<Enchantment, Integer>> enchantments = enchants.entrySet().stream().toList();
			
			for (int i = 0; i < enchantments.size(); i++) {
				Component name = Component.translatable(enchantments.get(i).getKey());
				Component level = Component.text(enchantments.get(i).getValue());
				
				int isLast = enchantments.size() - 1;
				
				Component prefixToAppend = (i == 0) ? prefix: Component.empty();
				Component infixToAppend = (i != isLast) ? infix: Component.empty();
				Component sufixToAppend = (i == isLast) ? sufix: Component.empty();
				
				lore.append(
				prefixToAppend.
				append(name.appendSpace().append(level)).
				append(infixToAppend).
				append(sufixToAppend));
			}
			
			return Tag.inserting(lore.build());
		});
	}

	public static TagResolver lore(ItemStack product) {
		return TagResolver.resolver("lore", (args, context) -> {
			Component prefix = Component.text(args.pop().toString());
			Component infix = Component.text(args.pop().toString());
			Component sufix = Component.text(args.pop().toString());
			
			Builder builder = Component.text();
			List<Component> lore = (product.lore() != null) ? product.lore(): List.of();

			for (int i = 0; i < lore.size(); i++) {
				var name = lore.get(i);
				
				int isLast = lore.size() - 1;
				
				Component prefixToAppend = (i == 0) ? prefix: Component.empty();
				Component infixToAppend = (i != isLast) ? infix: Component.empty();
				Component sufixToAppend = (i == isLast) ? sufix: Component.empty();
				
				builder.append(
				prefixToAppend.
				append(name).
				append(infixToAppend).
				append(sufixToAppend));
			}
			
			return Tag.inserting(builder.build());
		});
	}
}
