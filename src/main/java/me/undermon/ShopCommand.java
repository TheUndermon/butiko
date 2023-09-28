package me.undermon;

import java.util.ResourceBundle;

import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import me.undermon.shop.Shop;
import me.undermon.shop.results.ManagingResult;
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
			ManagingResult result = Shop.createAt(itemFrame, player, amount, buyPrince, sellPrice, isAdmin);

			return extracted(player, result);
		} else {
			return "Look at the itemframe you want to use as a shop";
		}
	}

	@Subcommand("remove")
	public String remove(Player player) {
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			ManagingResult result = Shop.removeAt(itemFrame);

			return extracted(player, result);
		} else {
			return "Look at the itemframe of the shop you want to remove";
		}
	}

	private @NotNull String extracted(Player player, ManagingResult result) {
		return ResourceBundle.getBundle("butiko", player.locale()).getString(result.translationKey());
	}

	@Subcommand("info")
	public String info(Player player) {
		Entity target = player.getTargetEntity(4);
		if (target != null && target instanceof ItemFrame itemFrame) {
			ManagingResult result = Shop.at((ItemFrame) target);
			
			if (result.isSuccess()) {
				Shop shop = result.shop();

				return shop.toString();
			} else {

				return extracted(player, result);
			}
		} else {

			return "Look at the shop itemframe you want information";
		}
	}
}
