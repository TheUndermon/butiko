package me.undermon;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import me.undermon.shop.Shop;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.milkbowl.vault.economy.Economy;

public final class TagResolvers {
	
	private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

	private TagResolvers() {}

	private enum PREDICATES {
		BUYS_SELLS,
		BUYS,
		NOT_BUYS,
		SELLS,
		NOT_SELLS,
		STOCK,
		NOT_STOCK,
		ADMIN,
		NOT_ADMIN
	}

	public static TagResolver shop(Shop shop, Economy economy) {
		return TagResolver.resolver(owner(shop.owner()), product(shop.product()), amount(shop.product().getAmount()), stock(shop.stock()), buyPrice(economy.format(shop.buyPrice())), sellPrice(economy.format(shop.sellPrice())));
	}

	private static TagResolver owner(OfflinePlayer owner) {
		return Placeholder.component("owner", Component.text(owner.getName()));
	}

	private static TagResolver product(ItemStack product) {
		return Placeholder.component("product", Component.translatable(product));
	}

	private static TagResolver amount(int amount) {
		return Placeholder.component("amount", Component.text(amount));
	}

	private static TagResolver stock(int stock) {
		return Placeholder.component("stock", 
				Component.text((stock < Integer.MAX_VALUE) ? String.valueOf(stock) : "∞"));
	}

	private static TagResolver buyPrice(String price) {
		return Placeholder.component("buy", Component.text(price));
	}

	private static TagResolver sellPrice(String price) {
		return Placeholder.component("sell", Component.text(price));
	}

	public static TagResolver message(Messages messages, Locale locale) {
		return TagResolver.resolver("message", (args, context) -> {
			String entry = args.pop().toString();

			return Tag.preProcessParsed(messages.get(entry, locale));
		});
	}

	public static TagResolver predicate(Shop shop) {
		boolean buys = shop.buyPrice() > 0;
		boolean sells = shop.sellPrice() > 0;
		boolean hasStock = shop.stock() > 0;

		return TagResolver.resolver("if", (args, context) -> {
			String condition = args.pop().value();
			String input = args.pop().value();
			

			switch (PREDICATES.valueOf(condition.toUpperCase())) {
				case BUYS_SELLS:
					return inputOrEmpty(buys && sells, input);
				case BUYS:
					return inputOrEmpty(buys, input);
				case NOT_BUYS:
					return inputOrEmpty(!buys, input);
				case SELLS:
					return inputOrEmpty(sells, input);
				case NOT_SELLS:
					return inputOrEmpty(!sells, input);
				case STOCK:
					return inputOrEmpty(hasStock, input);
				case NOT_STOCK:
					return inputOrEmpty(!hasStock, input);
				default:
					return Tag.preProcessParsed("");
			}
		});
	}

	private static Tag inputOrEmpty(boolean value, String input) {
		return (value) ? Tag.preProcessParsed(input) : Tag.preProcessParsed("");
	}

	public static TagResolver enchantments(ItemStack product) {
		return TagResolver.resolver("enchantments", (args, context) -> {
			Component prefix = MINI_MESSAGE.deserialize(args.pop().value());
			Component infix = MINI_MESSAGE.deserialize(args.pop().value());
			Component sufix = MINI_MESSAGE.deserialize(args.pop().value());
			
			ItemMeta itemeta = product.getItemMeta();
			Map<Enchantment, Integer> enchants = (itemeta instanceof EnchantmentStorageMeta storage) ?
			storage.getStoredEnchants() : itemeta.getEnchants();
			
			Builder lore = Component.text();
			List<Entry<Enchantment, Integer>> enchantments = enchants.entrySet().stream().toList();
			
			for (int i = 0; i < enchantments.size(); i++) {
				Component name = Component.translatable(enchantments.get(i).getKey());
				Component level = Component.text(asRomanNumeral(enchantments.get(i).getValue()));
				
				int isLast = enchantments.size() - 1;
				
				Component prefixToAppend = (i == 0) ? prefix: Component.empty();
				Component infixToAppend = (i != isLast) ? infix: Component.empty();
				Component sufixToAppend = (i == isLast) ? sufix: Component.empty();
				
				lore.append(
					prefixToAppend.
					append(name.appendSpace().append(level)).
					append(infixToAppend).
					append(sufixToAppend)
				);
			}
			
			return Tag.inserting(lore.build());
		});
	}

	private static String asRomanNumeral(int number) {
		return switch (number) {
			case 1 -> "I";
			case 2 -> "II"; 
			case 3 -> "III"; 
			case 4 -> "IV"; 
			case 5 -> "V"; 
			case 6 -> "VI"; 
			case 7 -> "VII"; 
			case 8 -> "VIII"; 
			case 9 -> "IX"; 
			case 10 -> "X"; 
 
			default -> "X+";
		};
	}

	public static TagResolver lore(ItemStack product) {
		return TagResolver.resolver("lore", (args, context) -> {
			String prefix = args.pop().value();
			String infix = args.pop().value();
			String sufix = args.pop().value();
			
			StringBuilder builder = new StringBuilder();
			List<Component> lore = (product.lore() != null) ? product.lore(): List.of();

			for (int i = 0; i < lore.size(); i++) {
				String name = PlainTextComponentSerializer.plainText().serialize(lore.get(i));
				
				int isLast = lore.size() - 1;
				
				String prefixToAppend = (i == 0) ? prefix: "";
				String infixToAppend = (i != isLast) ? infix: "";
				String sufixToAppend = (i == isLast) ? sufix: "";
				
				builder.
					append(prefixToAppend).
					append(name).
					append(infixToAppend).
					append(sufixToAppend);
			}
			
			return Tag.preProcessParsed(builder.toString());
		});
	}
}
