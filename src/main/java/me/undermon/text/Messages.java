package me.undermon.text;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.ResourceBundle;

import org.bukkit.plugin.Plugin;

import me.undermon.shop.Shop.TransactionResponse;
import me.undermon.shop.Shops.ShopResponse;

public class Messages {
	private static final String BASE_NAME = "messages";
	private static final String EXTENSION = "properties";
	private final Plugin plugin;
	private URLClassLoader classloader;

	public enum Message {
		SHOP_CREATED,
		SHOP_REMOVED,
		SHOP_NOT_FOUND,
		ALREADY_EXISTS,
		EMPTY_ITEMFRAME,
		INVALID_AMOUNT,
		INVALID_PRICE,
		INVALID_CONTAINER,
		BOUGHT_SUCCESFULLY,
		SOLD_SUCCESFULLY,
		BUY_ONLY,
		SELL_ONLY,
		NO_STOCK,
		SHOP_NO_FUNDS,
		SHOP_NO_SPACE,
		CLIENT_NO_FUNDS,
		CLIENT_NO_SPACE,
		CLIENT_NO_ITEM,
		MUST_LOOK_AT_ITEMFRAME,
		NO_PERMISSION,
		NO_SHOPS_AVAILABLE,
		UNKNOWN_FAILURE,
		INVALID_SHOP
	}

	public Messages(Plugin plugin) {
		this.plugin = plugin;

		this.saveLocaleFiles(new String[] {"", "en", "pt_BR"});
		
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
		return ResourceBundle.getBundle(BASE_NAME, locale, this.classloader).getString(entry.toLowerCase());
	}

	public String get(TransactionResponse response, Locale locale) {
		Message entry = switch (response) {
			case SOLD_SUCCESFULLY -> Message.SOLD_SUCCESFULLY;
			case BOUGHT_SUCCESFULLY -> Message.BOUGHT_SUCCESFULLY;
			case BUY_ONLY -> Message.BUY_ONLY;
			case SELL_ONLY -> Message.SELL_ONLY;
			case CLIENT_NO_FUNDS -> Message.CLIENT_NO_FUNDS;
			case CLIENT_NO_SPACE -> Message.CLIENT_NO_SPACE;
			case NO_STOCK -> Message.NO_STOCK;
			case SHOP_NO_FUNDS -> Message.SHOP_NO_FUNDS;
			case SHOP_NO_SPACE -> Message.SHOP_NO_SPACE;
			case CLIENT_NO_ITEM -> Message.CLIENT_NO_ITEM;
			case UNKNOWN_FAILURE -> Message.UNKNOWN_FAILURE;
		};
		
		return this.get(entry, locale);
	}

	public String get(ShopResponse response, Locale locale) {
		Message entry = switch (response) {
			case SHOP_CREATED -> Message.SHOP_CREATED;
			case ALREADY_A_SHOP -> Message.ALREADY_EXISTS;
			case EMPTY_ITEMFRAME -> Message.EMPTY_ITEMFRAME;
			case INVALID_AMOUNT -> Message.INVALID_AMOUNT;
			case INVALID_BLOCK -> Message.INVALID_CONTAINER;
			case INVALID_PRICE -> Message.INVALID_PRICE;
			case NOT_A_SHOP -> Message.SHOP_NOT_FOUND;
			case SHOP_REMOVED -> Message.SHOP_REMOVED;
		};
		
		return this.get(entry, locale);
	}
}
