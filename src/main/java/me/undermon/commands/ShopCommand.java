package me.undermon.commands;

import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.commands.parser.Command;
import me.undermon.shop.Shops;
import me.undermon.text.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;

public class ShopCommand extends Command {
	static final MiniMessage MINI_MESSAGE = MiniMessage.builder().tags(StandardTags.defaults()).build();

	private Messages messages;
	private Shops shops;
	private Configuration configuration;

	public ShopCommand(Configuration configuration, Messages messages, Shops shops) {
		this.configuration = configuration;
		this.messages = messages;
		this.shops = shops;

		this.addSubcommand(new Create(this.messages, this.shops), Player.class::isInstance);
		this.addSubcommand(new Remove(this.messages, this.shops), Player.class::isInstance);
		this.addSubcommand(new Reload(this.configuration, messages), sender -> sender.hasPermission("butiko.reload"));
		this.addSubcommand(new Test());

		this.onFailure((sender, u) -> {
			sender.sendMessage(Component.text("!!!"));

			return true;
		});
	}
}
