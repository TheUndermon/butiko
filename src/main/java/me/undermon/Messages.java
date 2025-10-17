/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.DoubleFunction;
import me.undermon.shop.CreationResult;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.Shop;
import me.undermon.shop.TransactionResult;
import static me.undermon.shop.TransactionResult.TransactionStatus.*;
import me.undermon.undrlib.localization.LocalizedMessages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

public final class Messages extends LocalizedMessages {
	
	// Message placeholders
	private static final String PRICE_PLACEHOLDER = "price";
	private static final String FEE_PLACEHOLDER = "fee";
	private static final String CHEST_PLACEHOLDER = "chest";
	private static final String BARREL_PLACEHOLDER = "barrel";
	private static final String SHULKERBOX_PLACEHOLDER = "shulkerbox";
	private static final String PRODUCT_PLACEHOLDER = "product";
	private static final String AMOUNT_PLACEHOLDER = "amount";
	
	// Message entries
	private static final String BOUGHT_SUCCESFULLY = "bought_succesfully";
	private static final String SOLD_SUCCESFULLY = "sold_succesfully";
	private static final String BUYING_FOR = "buying_for";
	private static final String SELLING_FOR = "selling_for";
	private static final String SHOP_CREATED_FEE = "shop_created_fee";
	private static final String SHOP_CREATED = "shop_created";
	private static final String SHOP_REMOVED = "shop_removed";
	private static final String CONTAINER_NOT_ALLOWED = "container_not_allowed";
	private static final String MUST_LOOK_AT_ITEMFRAME = "must_look_at_itemframe";
	private static final String DUPLICATED_SHOP = "duplicated_shop";
	private static final String FILES_RELOADED = "files_reloaded";
	private static final String CANNOT_PAY_FEE = "cannot_pay_fee";
	private static final String SHOP_PRICE = "shop_price";
	private static final String EXEMPT_FROM_FEE = "exempt_from_fee";
	private static final String MUST_LOOK_AT_SHOP = "must_look_at_shop";
	private static final String SHOP_COMMAND_USAGE = "shop_command_usage";
	private static final String EMPTY_ITEMFRAME = "empty_itemframe";
	private static final String MUST_BUY_OR_SELL = "must_buy_or_sell";
	private static final String BUY_ONLY = "buy_only";
	private static final String SELL_ONLY = "sell_only";
	private static final String TRANSACTION_FAILED = "transaction_failed";
	private static final String CLIENT_INSUFFICIENT_FUNDS = "client_insufficient_funds";
	private static final String CLIENT_INSUFFICIENT_SPACE = "client_insufficient_space";
	private static final String CLIENT_INSUFFICIENT_ITEMS = "client_insufficient_items";
	private static final String SHOP_INSUFFICIENT_FUNDS = "shop_insufficient_funds";
	private static final String SHOP_INSUFFICIENT_SPACE = "shop_insufficient_space";
	private static final String SHOP_INSUFFICIENT_ITEMS = "shop_insufficient_items";
	private static final String BUY_PRICE_TOO_LOW = "buy_price_too_low";
	private static final String NOT_ALLOWED = "not_allowed";

	private static final Component DISPLAY_SEPARATOR = Component.text(" · ").color(NamedTextColor.WHITE);
	private static final NamedTextColor SUCCESS_COLOR = NamedTextColor.GREEN;
	private static final NamedTextColor FAILURE_COLOR = NamedTextColor.YELLOW;
	private static final MiniMessage MINI_MESSAGE = MiniMessage.builder().build();
	private final DoubleFunction<String> formatter;

	public Messages(Plugin plugin, DoubleFunction<String> formatter) {
		super(plugin, List.of());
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
		return shop.getOwnerName().
			map((name) -> Component.text(name).append(DISPLAY_SEPARATOR).color(NamedTextColor.AQUA)).
			orElse(Component.empty());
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
	
	public final Component getMessageFor(TransactionResult result, Locale locale) {
		return switch (result.status()) {
			case BOUGHT_SUCCESFULLY -> this.boughtSuccesfully(result.shop(), locale);
			case SOLD_SUCCESFULLY -> this.soldSuccesfully(result.shop(), locale);
			case BUY_ONLY -> this.shopOnlyBuys(locale);
			case SELL_ONLY -> this.shopOnlySells(locale);
			case CLIENT_INSUFFICIENT_FUNDS -> this.clientInsuffientFunds(locale);
			case CLIENT_INSUFFICIENT_ITEMS -> this.clientInsuffientItems(locale);
			case CLIENT_INSUFFICIENT_SPACE -> this.clientInsuffientSpace(locale);
			case SHOP_INSUFFICIENT_FUNDS -> this.shopInsuffientFunds(locale);
			case SHOP_INSUFFICIENT_SPACE -> this.shopInsuffientSpace(locale);
			case SHOP_INSUFFICIENT_STOCK -> this.shopInsuffientItems(locale);
			case INVALID_SHOP -> this.transactionFailed(locale);
			case UNKNOWN_FAILURE -> this.transactionFailed(locale);
		};
	}
	
	public final Component getMessageFor(CreationResult result, Locale locale) {
		return switch (result.status()) {
			case NOT_BUYING_OR_SELLING -> this.mustBuyOrSell(locale);
			case BUY_LESS_THAN_SELL_PRICE -> this.buyPriceMustBeHigherThanSellPrice(locale);
			case SUCCESS -> this.shopCreated(locale);
			case SUPPORT_BLOCK_NOT_ALLOWED -> this.containerNotAllowed(locale);
			case NO_PRODUCT -> this.emptyItemFrame(locale);
		};
	}

	private Component buyingFor(Locale locale, String price) {
		return MINI_MESSAGE.deserialize(
			this.get(BUYING_FOR, locale), Placeholder.component(PRICE_PLACEHOLDER, Component.text(price))
		);
	}

	private Component sellingFor(Locale locale, String price) {
		return MINI_MESSAGE.deserialize(
			this.get(SELLING_FOR, locale), Placeholder.component(PRICE_PLACEHOLDER, Component.text(price))
		);
	}

	public Component shopCreatedWithFee(Locale locale, String fee) {
		return MINI_MESSAGE.deserialize(
			this.get(SHOP_CREATED_FEE, locale), Placeholder.component(FEE_PLACEHOLDER, Component.text(fee))
		).color(SUCCESS_COLOR);
	}

	public Component shopCreated(Locale locale) {
		return Component.text(this.get(SHOP_CREATED, locale)).color(SUCCESS_COLOR);
	}

	public Component shopRemoved(Locale locale) {
		return Component.text(this.get(SHOP_REMOVED, locale)).color(SUCCESS_COLOR);
	}

	public Component notLookingAtItemFrame(Locale locale) {
		return Component.text(this.get(MUST_LOOK_AT_ITEMFRAME, locale)).color(FAILURE_COLOR);
	}

	public Component duplicatedShop(Locale locale) {
		return Component.text(this.get(DUPLICATED_SHOP, locale)).color(FAILURE_COLOR);
	}

	public Component filesReloaded(Locale locale) {
		return Component.text(this.get(FILES_RELOADED, locale)).color(SUCCESS_COLOR);
	}

	public Component cannotAffordFee(Locale locale) {
		return Component.text(this.get(CANNOT_PAY_FEE, locale)).color(FAILURE_COLOR);
	}

	public Component shopFee(Locale locale, String fee) {
		return
		MINI_MESSAGE.deserialize(
			this.get(SHOP_PRICE, locale), Placeholder.component(FEE_PLACEHOLDER, Component.text(fee))
		).color(SUCCESS_COLOR);
	}

	public Component exemptFromFee(Locale locale) {
		return Component.text(this.get(EXEMPT_FROM_FEE, locale)).color(SUCCESS_COLOR);
	}

	public Component mustLookAtShop(Locale locale) {
		return Component.text(this.get(MUST_LOOK_AT_SHOP, locale)).color(FAILURE_COLOR);
	}

	public Component shopCommandUsage(Locale locale) {
		return Component.text(this.get(SHOP_COMMAND_USAGE, locale)).color(FAILURE_COLOR);
	}

	public Component containerNotAllowed(Locale locale) {
		return
		MINI_MESSAGE.deserialize(
			this.get(CONTAINER_NOT_ALLOWED, locale),
			Placeholder.component(CHEST_PLACEHOLDER, Component.translatable(Material.CHEST)),
			Placeholder.component(BARREL_PLACEHOLDER, Component.translatable(Material.BARREL)),
			Placeholder.component(SHULKERBOX_PLACEHOLDER, Component.translatable(Material.SHULKER_BOX))
		).color(FAILURE_COLOR);
	}

	public Component emptyItemFrame(Locale locale) {
		return Component.text(this.get(EMPTY_ITEMFRAME, locale)).color(FAILURE_COLOR);
	}

	public Component mustBuyOrSell(Locale locale) {
		return Component.text(this.get(MUST_BUY_OR_SELL, locale)).color(FAILURE_COLOR);
	}

	public Component boughtSuccesfully(Shop shop, Locale locale) {
		return
		MINI_MESSAGE.deserialize(
			this.get(BOUGHT_SUCCESFULLY, locale),
			Placeholder.component(PRODUCT_PLACEHOLDER, Component.translatable(shop.product())),
			Placeholder.component(AMOUNT_PLACEHOLDER, Component.text(shop.product().getAmount())),
			Placeholder.component(PRICE_PLACEHOLDER, Component.text(formatter.apply(shop.buyPrice()))
		)).color(SUCCESS_COLOR);
	}

	public Component soldSuccesfully(Shop shop, Locale locale) {
		return
		MINI_MESSAGE.deserialize(
			this.get(SOLD_SUCCESFULLY, locale),
			Placeholder.component(PRODUCT_PLACEHOLDER, Component.translatable(shop.product())),
			Placeholder.component(AMOUNT_PLACEHOLDER, Component.text(shop.product().getAmount())),
			Placeholder.component(PRICE_PLACEHOLDER, Component.text(formatter.apply(shop.sellPrice()))
		)).color(SUCCESS_COLOR);
	}

	public Component shopOnlyBuys(Locale locale) {
		return Component.text(this.get(BUY_ONLY, locale)).color(FAILURE_COLOR);
	}

	public Component shopOnlySells(Locale locale) {
		return Component.text(this.get(SELL_ONLY, locale)).color(FAILURE_COLOR);
	}

	public Component transactionFailed(Locale locale) {
		return Component.text(this.get(TRANSACTION_FAILED, locale)).color(FAILURE_COLOR);
	}

	public Component clientInsuffientFunds(Locale locale) {
		return Component.text(this.get(CLIENT_INSUFFICIENT_FUNDS, locale)).color(FAILURE_COLOR);
	}

	public Component clientInsuffientSpace(Locale locale) {
		return Component.text(this.get(CLIENT_INSUFFICIENT_SPACE, locale)).color(FAILURE_COLOR);
	}

	public Component clientInsuffientItems(Locale locale) {
		return Component.text(this.get(CLIENT_INSUFFICIENT_ITEMS, locale)).color(FAILURE_COLOR);
	}

	public Component shopInsuffientFunds(Locale locale) {
		return Component.text(this.get(SHOP_INSUFFICIENT_FUNDS, locale)).color(FAILURE_COLOR);
	}

	public Component shopInsuffientSpace(Locale locale) {
		return Component.text(this.get(SHOP_INSUFFICIENT_SPACE, locale)).color(FAILURE_COLOR);
	}

	public Component shopInsuffientItems(Locale locale) {
		return Component.text(this.get(SHOP_INSUFFICIENT_ITEMS, locale)).color(FAILURE_COLOR);
	}

	public Component buyPriceMustBeHigherThanSellPrice(Locale locale) {
		return Component.text(this.get(BUY_PRICE_TOO_LOW, locale)).color(FAILURE_COLOR);
	}

	public Component notAllowed(Locale locale) {
		return Component.text(this.get(NOT_ALLOWED, locale)).color(FAILURE_COLOR);
	}

	public static Locale localeOf(CommandSender sender) {
		return (sender instanceof Player player) ? player.locale() : Locale.getDefault();
	}

}
