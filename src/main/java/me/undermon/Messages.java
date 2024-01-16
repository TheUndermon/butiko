package me.undermon;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.DoubleFunction;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.PlayerShop;
import me.undermon.shop.Shop;
import me.undermon.undrlib.LocalizedMessages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public final class Messages extends LocalizedMessages {
	private static final Component DISPLAY_SEPARATOR = Component.text(" · ").color(NamedTextColor.WHITE);
	private static final NamedTextColor SUCCESS_COLOR = NamedTextColor.GREEN;
	private static final NamedTextColor FAILURE_COLOR = NamedTextColor.YELLOW;
	private static final MiniMessage MINI_MESSAGE = MiniMessage.builder().build();
	private final DoubleFunction<String> formatter;

	public Messages(Plugin plugin, DoubleFunction<String> formatter) {
		super(plugin, List.of(new Locale("en"), new Locale("pt")));
		this.formatter = formatter;
	}

	private Component buyPriceOrEmpty(Shop shop, Locale locale) {
		return (shop.buyPrice() > 0) ?
			this.buyingFor(locale, this.formatter.apply(shop.buyPrice())).color(NamedTextColor.RED) : Component.empty();
	}

	private Component sellPriceOrEmpty(Shop shop, Locale locale) {
		return (shop.sellPrice() > 0) ? 
			this.sellingFor(locale, formatter.apply(shop.sellPrice())).color(NamedTextColor.GREEN) : Component.empty();
	}

	private Component productWithAmountComponent(Shop shop) {
		return Component.text(shop.product().getAmount()).
			append(Component.text("x")).
			appendSpace().
			append(Component.translatable(shop.product())).
			color(NamedTextColor.GOLD);
	}

	private Component shopOwnerComponent(Shop shop) {
		if (shop instanceof PlayerShop playerShop) {
			return Component.text(playerShop.owner().getName()).append(DISPLAY_SEPARATOR).color(NamedTextColor.AQUA);
		} else {
			return Component.empty();
		}
	}

	public Component shopDisplay(Shop shop, Locale locale) {
		Builder display = Component.text();

		display.
		append(this.shopOwnerComponent(shop)).
		append(this.productWithAmountComponent(shop)).
		append(enchantmentsComponent(shop.product())).
		append(DISPLAY_SEPARATOR).
		append(this.sellPriceOrEmpty(shop, locale)).
		append((shop.buyPrice() > 0 && shop.sellPrice() > 0) ? DISPLAY_SEPARATOR : Component.empty()).
		append(this.buyPriceOrEmpty(shop, locale));

		return display.build();
	}

	private static Component enchantmentsComponent(ItemStack itemStack) {
		Builder lore = Component.text();
		var enchantments = getEnchantments(itemStack);
		
		for (int i = 0; i < enchantments.size(); i++) {
			Component enchantmentName = Component.translatable(enchantments.get(i).getKey());
			Component enchantmentLevel = Component.text(toRomanNumeral(enchantments.get(i).getValue()));

			lore.append((i == 0) ? Component.text(" ("): Component.empty());
			lore.append(enchantmentName.appendSpace().append(enchantmentLevel));
			lore.append((i != enchantments.size() - 1) ? Component.text(", ") : Component.text(")"));
		}

		return lore.build().color(NamedTextColor.GOLD);
	}

	private static List<Entry<Enchantment, Integer>> getEnchantments(ItemStack itemStack) {
		ItemMeta meta = itemStack.getItemMeta();
		Map<Enchantment, Integer> enchantments = (meta instanceof EnchantmentStorageMeta storage) ?
			storage.getStoredEnchants() : meta.getEnchants();

		return enchantments.entrySet().stream().toList();
	}

	private static String toRomanNumeral(int number) {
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

			default -> String.valueOf(number);
		};
	}

	private Component buyingFor(Locale locale, String price) {
		return MINI_MESSAGE.deserialize(
			this.get("buying_for", locale), Placeholder.component("price", Component.text(price))
		);
	}

	private Component sellingFor(Locale locale, String price) {
		return MINI_MESSAGE.deserialize(
			this.get("selling_for", locale), Placeholder.component("price", Component.text(price))
		);
	}

	public Component shopCreatedWithFee(Locale locale, String fee) {
		return MINI_MESSAGE.deserialize(
			this.get("shop_created_fee", locale), Placeholder.component("fee", Component.text(fee))
		).color(SUCCESS_COLOR);
	}

	public Component shopCreated(Locale locale) {
		return Component.text(this.get("shop_created", locale)).color(SUCCESS_COLOR);
	}

	public Component shopRemoved(Locale locale) {
		return Component.text(this.get("shop_removed", locale)).color(SUCCESS_COLOR);
	}

	public Component noPermissionToRemove(Locale locale) {
		return Component.text(this.get("no_permission_remove", locale)).color(FAILURE_COLOR);
	}

	public Component notLookingAtItemFrame(Locale locale) {
		return Component.text(this.get("must_look_at_itemframe", locale)).color(FAILURE_COLOR);
	}

	public Component duplicatedShop(Locale locale) {
		return Component.text(this.get("duplicated_shop", locale)).color(FAILURE_COLOR);
	}

	public Component filesReloaded(Locale locale) {
		return Component.text(this.get("files_reloaded", locale)).color(SUCCESS_COLOR);
	}

	public Component cannotAffordFee(Locale locale, String fee) {
		return
		MINI_MESSAGE.deserialize(
			this.get("cannot_pay_fee", locale), Placeholder.component("fee", Component.text(fee))
		).color(FAILURE_COLOR);
	}

	public Component shopFee(Locale locale, String fee) {
		return
		MINI_MESSAGE.deserialize(
			this.get("shop_price", locale), Placeholder.component("fee", Component.text(fee))
		).color(SUCCESS_COLOR);
	}

	public Component exemptFromFee(Locale locale) {
		return Component.text(this.get("exempt_from_fee", locale)).color(SUCCESS_COLOR);
	}

	public Component mustLookAtShop(Locale locale) {
		return Component.text(this.get("must_look_at_shop", locale)).color(FAILURE_COLOR);
	}

	public Component shopCommandUsage(Locale locale) {
		return Component.text(this.get("shop_command_usage", locale)).color(FAILURE_COLOR);
	}

	public Component containerNotAllowed(Locale locale) {
		return
		MINI_MESSAGE.deserialize(
			this.get("container_not_allowed", locale),
			Placeholder.component("chest", Component.translatable(Material.CHEST)),
			Placeholder.component("barrel", Component.translatable(Material.BARREL)),
			Placeholder.component("shulkerbox", Component.translatable(Material.SHULKER_BOX))
		).color(FAILURE_COLOR);
	}

	public Component emptyItemFrame(Locale locale) {
		return Component.text(this.get("empty_itemframe", locale)).color(FAILURE_COLOR);
	}

	public Component amountNotNumber(Locale locale) {
		return Component.text(this.get("amount_not_number", locale)).color(FAILURE_COLOR);
	}

	public Component mustBuyOrSell(Locale locale) {
		return Component.text(this.get("must_buy_or_sell", locale)).color(FAILURE_COLOR);
	}

	public Component priceNotAllowed(Locale locale) {
		return Component.text(this.get("price_not_allowed", locale)).color(FAILURE_COLOR);
	}

	public Component boughtSuccesfully(Shop shop, Locale locale) {
		return
		MINI_MESSAGE.deserialize(
			this.get("bought_succesfully", locale),
			Placeholder.component("product", Component.translatable(shop.product())),
			Placeholder.component("amount", Component.text(shop.product().getAmount())),
			Placeholder.component("price", Component.text(formatter.apply(shop.buyPrice()))
		)).color(SUCCESS_COLOR);
	}

	public Component soldSuccesfully(Shop shop, Locale locale) {
		return
		MINI_MESSAGE.deserialize(
			this.get("sold_succesfully", locale),
			Placeholder.component("product", Component.translatable(shop.product())),
			Placeholder.component("amount", Component.text(shop.product().getAmount())),
			Placeholder.component("price", Component.text(formatter.apply(shop.sellPrice()))
		)).color(SUCCESS_COLOR);
	}

	public Component shopOnlyBuys(Locale locale) {
		return Component.text(this.get("buy_only", locale)).color(FAILURE_COLOR);
	}

	public Component shopOnlySells(Locale locale) {
		return Component.text(this.get("sell_only", locale)).color(FAILURE_COLOR);
	}

	public Component transactionFailed(Locale locale) {
		return Component.text(this.get("transaction_failed", locale)).color(FAILURE_COLOR);
	}

	public Component clientInsuffientFunds(Locale locale) {
		return Component.text(this.get("client_insufficient_funds", locale)).color(FAILURE_COLOR);
	}

	public Component clientInsuffientSpace(Locale locale) {
		return Component.text(this.get("client_insufficient_space", locale)).color(FAILURE_COLOR);
	}

	public Component clientInsuffientItems(Locale locale) {
		return Component.text(this.get("client_insufficient_items", locale)).color(FAILURE_COLOR);
	}

	public Component shopInsuffientFunds(Locale locale) {
		return Component.text(this.get("shop_insufficient_funds", locale)).color(FAILURE_COLOR);
	}

	public Component shopInsuffientSpace(Locale locale) {
		return Component.text(this.get("shop_insufficient_space", locale)).color(FAILURE_COLOR);
	}

	public Component shopInsuffientItems(Locale locale) {
		return Component.text(this.get("shop_insufficient_items", locale)).color(FAILURE_COLOR);
	}

	public Component buyPriceMustBeHigherThanSellPrice(Locale locale) {
		return Component.text(this.get("buy_price_too_low", locale)).color(FAILURE_COLOR);
	}

	public Component notAllowed(Locale locale) {
		return Component.text(this.get("not_allowed", locale)).color(FAILURE_COLOR);
	}

}
