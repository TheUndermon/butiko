package me.undermon.commands;

import java.util.Locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.komandilo.Handler;
import me.undermon.komandilo.Command;
import me.undermon.shop.Shops;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.milkbowl.vault.economy.Economy;

public final class ShopHandler extends Handler {
	static final String RELOAD_PERMISSION = "butiko.reload";
	static final String ADMIN_SHOP_CREATE_PERMISSION = "butiko.admin.create";
	static final String ADMIN_SHOP_REMOVE_PERMISSION = "butiko.admin.remove";
	static final String ADMIN_SHOP_REMOVE_OTHER_PERMISSION = "butiko.admin.removeother";
	static final String SHOP_CREATE_PERMISSION = "butiko.shop.create";
	static final String SHOP_REMOVE_PERMISSION = "butiko.shop.remove";
	static final String SHOP_TAX_EXEMPT_PERMISSION = "butiko.taxexempt";

	static final MiniMessage MINI_MESSAGE = MiniMessage.builder().tags(StandardTags.defaults()).build();

	private Messages messages;
	private Shops shops;
	private Configuration configuration;
	private Economy economy;

	public ShopHandler(Configuration configuration, Messages messages, Shops shops, Economy economy) {
		this.configuration = configuration;
		this.messages = messages;
		this.shops = shops;
		this.economy = economy;

		Command create = new ShopCreate(this.messages, this.shops, this.economy, this.configuration);
		this.add(create, Player.class::isInstance);
		this.add(new ShopRemove(this.messages, this.shops), Player.class::isInstance);
		this.add(new ShopReload(this.configuration, messages), sender -> sender.hasPermission(RELOAD_PERMISSION));

		this.onFailure((sender, u) -> {
			sendLocalizedMessage(sender, Message.COMMAND_USAGE);

			return true;
		});
	}

	private void sendLocalizedMessage(CommandSender sender, Message message) {
		if (sender instanceof Player player) {
			sender.sendMessage(MINI_MESSAGE.deserialize(this.messages.get(message, player.locale())));
		} else {
			sender.sendMessage(MINI_MESSAGE.deserialize(this.messages.get(message, Locale.getDefault())));
		}
	}
}
