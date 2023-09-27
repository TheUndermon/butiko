package me.undermon;

import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;

import me.undermon.shop.PossibleShop;
import me.undermon.shop.Shop;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Default;
import revxrsal.commands.annotation.Flag;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.annotation.Switch;

@Command("shop")
public final class ShopCommand {

	@Subcommand("create")
	public String create(Player player, @Default("1") @Flag("amount") int amount, @Default("0") @Flag("buy") double buyPrince,
		@Default("0") @Flag("sell") double sellPrice, @Switch("admin") boolean isAdmin) {

		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			PossibleShop possibleShop = Shop.createAt(itemFrame, player, amount, buyPrince, sellPrice, isAdmin);

			return possibleShop.response().message(player.locale()).toString();
		} else {
			return "Look at the itemframe you want to use as a shop";
		}
	}

	@Subcommand("remove")
	public String remove(Player player) {
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {

			return Shop.removeAt(itemFrame).message(player.locale()).toString();
		} else {
			return "Look at the itemframe of the shop you want to remove";
		}
	}

	@Subcommand("info")
	public String info(Player player) {
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			PossibleShop possibleShop = Shop.at((ItemFrame) target);
			
			if (possibleShop.isSuccess()) {
				Shop shop = possibleShop.shop();

				return getDebug(shop);
			} else {

				return possibleShop.response().message(player.locale()).toString();
			}
		} else {

			return "Look at the shop itemframe you want information";
		}
	}

	private String getDebug(Shop shop) {
		StringBuilder builder = new StringBuilder();

		builder.append("owner: " + shop.owner()).append("\n").
			append("product: " + shop.product().getType()).append("\n").	
			append("amount: " + shop.amount()).append("\n").
			append("buy: " + shop.buyPrice()).append("\n").
			append("sell: " + shop.sellPrice()).append("\n").
			append("admin: " + shop.isAdmin()).append("\n");

		return builder.toString();
	}

}
