package me.undermon.text;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;

import me.undermon.shop.Shop.TransactionResponse;
import me.undermon.shop.Shops.ShopResponse;

public final class Messages {
	private static final String BASE_NAME = "messages";
	private static final String EXTENSION = "properties";
	private final Plugin plugin;
	private URLClassLoader classloader;
	private Logger logger;

	public enum Message {
		COMMAND_SHOP_CREATED,
		COMMAND_SHOP_REMOVED,
		COMMAND_SHOP_NOT_FOUND,
		COMMAND_ALREADY_EXISTS,
		COMMAND_EMPTY_ITEMFRAME,
		COMMAND_INVALID_AMOUNT,
		COMMAND_INVALID_PRICE,
		COMMAND_INVALID_CONTAINER,
		COMMAND_MUST_LOOK_AT_ITEMFRAME,
		COMMAND_NO_PERMISSION,
		COMMAND_NO_SHOPS_AVAILABLE,
		TRANSACTION_BOUGHT_SUCCESFULLY,
		TRANSACTION_SOLD_SUCCESFULLY,
		TRANSACTION_BUY_ONLY,
		TRANSACTION_SELL_ONLY,
		TRANSACTION_NO_STOCK,
		TRANSACTION_SHOP_NO_FUNDS,
		TRANSACTION_SHOP_NO_SPACE,
		TRANSACTION_CLIENT_NO_FUNDS,
		TRANSACTION_CLIENT_NO_SPACE,
		TRANSACTION_CLIENT_NO_ITEM,
		TRANSACTION_UNKNOWN_FAILURE,
		TRANSACTION_INVALID_SHOP,
		DISPLAY_SELLING_FOR,
		DISPLAY_BUYING_FOR,
		DISPLAY_WITH_STOCK,
		DISPLAY_NO_STOCK;

		public String getKey() {
			return this.toString().toLowerCase();
		} 
	}

	public Messages(Plugin plugin, Logger logger) {
		this.plugin = plugin;
		this.logger = logger;

		this.saveLocaleFiles(new String[] {""});
		
		this.classloader = getClassloader();
	}

	private void saveLocaleFiles(String[] locales) {
		for (String locale : locales) {
			this.saveToDataFolderIfNotPresent(locale);
		}
	}

	private void saveToDataFolderIfNotPresent(String locale) {
		String localeFile = getLocaleFileName(locale);
		Path filePath = Paths.get(this.plugin.getDataFolder().getAbsolutePath(), localeFile);
		
		if (!Files.exists(filePath)) {
			this.plugin.saveResource(localeFile, false);
		}
	}

	private URLClassLoader getClassloader() {
		URL[] urls = new URL[1];

		try {
			urls[0] = this.plugin.getDataFolder().toURI().toURL();
		} catch (MalformedURLException e) {
			e.printStackTrace();
		}

		return new URLClassLoader(urls);
	}

	private String getLocaleFileName(String locale) {
		return (locale.isBlank()) ? "%s.%s".formatted(BASE_NAME, EXTENSION) : "%s_%s.%s".formatted(BASE_NAME, locale, EXTENSION); 
	}

	public void reload() {
		this.classloader = getClassloader();
	}

	public String get(Message entry, Locale locale) {
		return this.get(entry.toString().toLowerCase(), locale);
	}

	public String get(String entry, Locale locale) {
		try {
			return ResourceBundle.getBundle(BASE_NAME, locale, this.classloader).getString(entry.toLowerCase());
		} catch (MissingResourceException e) {
			this.logger.warn("Couldn't find message: %s".formatted(e.getKey()));
			return "<not found: %s>".formatted(e.getKey());
		}
	}

	public String get(TransactionResponse response, Locale locale) {
		Message entry = switch (response) {
			case SOLD_SUCCESFULLY -> Message.TRANSACTION_SOLD_SUCCESFULLY;
			case BOUGHT_SUCCESFULLY -> Message.TRANSACTION_BOUGHT_SUCCESFULLY;
			case BUY_ONLY -> Message.TRANSACTION_BUY_ONLY;
			case SELL_ONLY -> Message.TRANSACTION_SELL_ONLY;
			case CLIENT_NO_FUNDS -> Message.TRANSACTION_CLIENT_NO_FUNDS;
			case CLIENT_NO_SPACE -> Message.TRANSACTION_CLIENT_NO_SPACE;
			case NO_STOCK -> Message.TRANSACTION_NO_STOCK;
			case SHOP_NO_FUNDS -> Message.TRANSACTION_SHOP_NO_FUNDS;
			case SHOP_NO_SPACE -> Message.TRANSACTION_SHOP_NO_SPACE;
			case CLIENT_NO_ITEM -> Message.TRANSACTION_CLIENT_NO_ITEM;
			case UNKNOWN_FAILURE -> Message.TRANSACTION_UNKNOWN_FAILURE;
		};
		
		return this.get(entry, locale);
	}

	public String get(ShopResponse response, Locale locale) {
		Message entry = switch (response) {
			case SHOP_CREATED -> Message.COMMAND_SHOP_CREATED;
			case ALREADY_A_SHOP -> Message.COMMAND_ALREADY_EXISTS;
			case EMPTY_ITEMFRAME -> Message.COMMAND_EMPTY_ITEMFRAME;
			case INVALID_AMOUNT -> Message.COMMAND_INVALID_AMOUNT;
			case INVALID_BLOCK -> Message.COMMAND_INVALID_CONTAINER;
			case INVALID_PRICE -> Message.COMMAND_INVALID_PRICE;
			case NOT_A_SHOP -> Message.COMMAND_SHOP_NOT_FOUND;
			case SHOP_REMOVED -> Message.COMMAND_SHOP_REMOVED;
		};
		
		return this.get(entry, locale);
	}
}
