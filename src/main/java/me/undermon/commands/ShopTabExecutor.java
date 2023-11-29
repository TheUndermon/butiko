package me.undermon.commands;

import java.util.Locale;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.Messages;
import me.undermon.Messages.Message;
import me.undermon.komandilo.CommandTabExecutor;
import me.undermon.shop.ShopHandler;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import net.milkbowl.vault.economy.Economy;

public final class ShopTabExecutor extends CommandTabExecutor {
	static final String RELOAD_PERMISSION = "butiko.reload";
	static final String ADMIN_SHOP_CREATE_PERMISSION = "butiko.admin.create";
	static final String ADMIN_SHOP_REMOVE_PERMISSION = "butiko.admin.remove";
	static final String ADMIN_SHOP_REMOVE_OTHER_PERMISSION = "butiko.admin.removeother";
	static final String SHOP_CREATE_PERMISSION = "butiko.shop.create";
	static final String SHOP_REMOVE_PERMISSION = "butiko.shop.remove";
	static final String SHOP_TAX_EXEMPT_PERMISSION = "butiko.taxexempt";

	static final MiniMessage MINI_MESSAGE = MiniMessage.builder().tags(StandardTags.defaults()).build();

	private Messages messages;
	private Configuration configuration;
	private Economy economy;

	public ShopTabExecutor(ShopHandler shopHandler, Configuration configuration, Messages messages, Economy economy) {
		this.configuration = configuration;
		this.messages = messages;
		this.economy = economy;

		this.add(new ShopCreate(shopHandler, this.messages, this.economy, this.configuration), Player.class::isInstance);
		this.add(new ShopRemove(shopHandler, this.messages), Player.class::isInstance);
		this.add(new ShopReload(this.configuration, messages), sender -> sender.hasPermission(RELOAD_PERMISSION));
	}

	private void sendLocalizedMessage(CommandSender sender, Message message) {
		if (sender instanceof Player player) {
			sender.sendMessage(MINI_MESSAGE.deserialize(this.messages.get(message, player.locale())));
		} else {
			sender.sendMessage(MINI_MESSAGE.deserialize(this.messages.get(message, Locale.getDefault())));
		}
	}

	@Override
	protected void onFailure(CommandSender sender) {
		sendLocalizedMessage(sender, Message.COMMAND_USAGE);
	}
}
