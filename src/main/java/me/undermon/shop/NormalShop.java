package me.undermon.shop;

import java.util.Objects;
import java.util.stream.Stream;

import org.bukkit.block.Container;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import net.milkbowl.vault.economy.Economy;

final class NormalShop extends Shop {
	private Inventory inventory;

	protected NormalShop(ItemFrame itemFrame) {
		super(itemFrame);

		if (getBlockHolding(itemFrame).getBlockData() instanceof Container container) {
			this.inventory = container.getInventory(); 
		} else {
			throw new IllegalArgumentException("not acontainer");
		}	
	}

	@Override
	protected void afterBuy(Player client, Economy economy) {
		this.inventory.remove(this.product);
	}

	@Override
	protected void afterSell(Player client, Economy economy) {
		this.inventory.addItem(new ItemStack(this.product));
	}

	@Override
	public int stock() {
		return	Stream.of(this.inventory.getStorageContents()).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(this.product)).
			mapToInt(ItemStack::getAmount).
			sum();
	}

	
}
