package me.undermon.commands;

import java.util.Optional;

import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.Configuration;
import me.undermon.shop.Shop;
import me.undermon.shop.Shops;
import me.undermon.shop.Shops.ShopResponse;
import me.undermon.text.Messages;
import me.undermon.text.Messages.Message;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Default;
import revxrsal.commands.annotation.Flag;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.annotation.Switch;

@Command("shop")
public final class ShopCommand {
	private static final MiniMessage MINI_MESSAGE = MiniMessage.builder().tags(StandardTags.defaults()).build();
	private Configuration configuration;
	private Shops shops;
	private Messages messages;

	public ShopCommand(Configuration configuration, Shops shops, Messages messages) {
		this.configuration = configuration;
		this.shops = shops;
		this.messages = messages;
	}

	@Subcommand("create")
	public Component create(Player player, @Default("1") @Flag("amount") int amount, @Default("0") @Flag("buy") double buyPrince,
		@Default("0") @Flag("sell") double sellPrice, @Switch("admin") boolean isAdmin) {
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			ShopResponse result = shops.create(itemFrame, player, amount, buyPrince, sellPrice, isAdmin);

			return MINI_MESSAGE.deserialize(this.messages.get(result, player.locale()));
		} else {
			return MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale()));
		}
	}

	@Subcommand("remove")
	public Component remove(Player player) {
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			ShopResponse result = shops.removeAt(itemFrame);

			return MINI_MESSAGE.deserialize(this.messages.get(result, player.locale()));
		} else {
			return MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale()));
		}
	}

	@Subcommand("info")
	public Component info(Player player) {
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			Optional<Shop> possibleShop = shops.getAt(itemFrame);

			if (possibleShop.isPresent()) {
				return Component.text(possibleShop.get().toString());
			} else {
				return MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_SHOP_NOT_FOUND, player.locale()));
			}

		} else {
			return MINI_MESSAGE.deserialize(this.messages.get(Message.COMMAND_MUST_LOOK_AT_ITEMFRAME, player.locale()));
		}
	}

	@Subcommand("reload")
	public void reload() {
		this.configuration.reload();
		this.messages.reload();
	}
}
