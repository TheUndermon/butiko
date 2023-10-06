package me.undermon.shop.normal;

import java.util.Objects;
import java.util.stream.Stream;

import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.BaseShop;
import me.undermon.shop.ShopDataAccessor;
import me.undermon.shop.Utils;
import me.undermon.shop.exceptions.ShopInvalidStateException;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;

public final class NormalShop extends BaseShop {

	public NormalShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		super(itemFrame, shopDataAccessor, plugin);
	}

	private Container getContainer() {
		return (Container) Utils.getBlockHolding(this.itemFrame).getState();
	}

	@Override
	public TransactionResponse buy(Player client, Economy economy) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		if (this.buyPrice() == 0) {
			return TransactionResponse.SELL_ONLY;
		}

		if (!economy.has(client, this.buyPrice())) {
			return TransactionResponse.CLIENT_NO_FUNDS;
		}

		if (this.stock() == 0) {
			return TransactionResponse.NO_STOCK;
		}

		EconomyResponse depositOwner = economy.depositPlayer(this.owner(), this.buyPrice());

		if (depositOwner.type != ResponseType.SUCCESS) {
			return TransactionResponse.UNKNOWN_FAILURE;
		}

		EconomyResponse withdrawClient = economy.withdrawPlayer(client, this.buyPrice());

		if (withdrawClient.type == ResponseType.SUCCESS) {
			
			if (Utils.capacityOf(client.getInventory().getStorageContents(), this.product()) < this.amount()) {
				economy.depositPlayer(client, this.sellPrice());
				
				return TransactionResponse.CLIENT_NO_SPACE;
			} else {
				client.getInventory().addItem(this.product());
				this.getContainer().getInventory().removeItem(this.product());
				this.itemFrame.getWorld().playSound(BUY_SOUND, this.itemFrame);
				return TransactionResponse.BOUGHT_SUCCESFULLY;
			}

		} else {
			economy.withdrawPlayer(this.owner(), this.buyPrice());
			return TransactionResponse.UNKNOWN_FAILURE;
		}
	}

	@Override
	public TransactionResponse sell(Player client, Economy economy) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		if (this.sellPrice() == 0) {
			return TransactionResponse.BUY_ONLY;
		}

		if (!client.getInventory().containsAtLeast(this.product(), this.amount())) {
			return TransactionResponse.CLIENT_NO_ITEM;
		}

		if (!economy.has(this.owner(), this.sellPrice())) {
			return TransactionResponse.SHOP_NO_FUNDS;
		}

		if (Utils.capacityOf(getContainer().getInventory().getStorageContents(), this.product()) < this.amount()) {
			return TransactionResponse.SHOP_NO_SPACE;
		}

		EconomyResponse depositToClient = economy.depositPlayer(client, this.sellPrice());

		if (depositToClient.type == ResponseType.SUCCESS) {
			client.getInventory().removeItem(this.product());
			economy.withdrawPlayer(this.owner(), this.sellPrice());
			this.getContainer().getInventory().addItem(this.product());
			this.itemFrame.getWorld().playSound(SELL_SOUND, this.itemFrame);

			return TransactionResponse.SOLD_SUCCESFULLY;
		} else {

			return TransactionResponse.UNKNOWN_FAILURE;
		}
	}

	@Override
	public int stock() throws ShopInvalidStateException {
		this.isValidShopOrThrow();
		
		return Stream.of(getContainer().getInventory().getStorageContents()).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(this.itemFrame.getItem())).
			mapToInt(ItemStack::getAmount).
			sum();
	}

	@Override
	protected boolean isShopContainerValid(Block block) {
		return block.getState() instanceof Container container && isAllowedContainer(container);
	}

	private static boolean isAllowedContainer(Container container) {
		return container instanceof Chest || container instanceof Barrel || container instanceof ShulkerBox;
	}
}