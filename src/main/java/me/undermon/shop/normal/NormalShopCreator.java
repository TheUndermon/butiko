package me.undermon.shop.normal;

import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.ShulkerBox;
import org.bukkit.inventory.ItemStack;

import me.undermon.shop.ShopCreator;
import me.undermon.shop.ShopDataAccessor;

public class NormalShopCreator extends ShopCreator {
	public NormalShopCreator(ShopDataAccessor shopDataAccessor) {
		super(shopDataAccessor);
	}

	@Override
	public boolean isValidBlock(Block block) {
		return block.getState() instanceof Container container && isAllowedContainer(container);
	}

	private static boolean isAllowedContainer(Container container) {
		return container instanceof Chest || container instanceof Barrel || container instanceof ShulkerBox;
	}

	@Override
	public boolean isValidAmount(ItemStack product, int amount) {
		return amount >= 1 && amount <= product.getMaxStackSize();
	}

	@Override
	public boolean isValidPrice(double buy, double sell) {
		boolean hasAtLeastOnePrice = Math.max(0, buy) + Math.max(0, sell) > 0;
		boolean hasNoNegativePrice = !(buy < 0 && sell < 0);
		boolean noInfiniteMoney = buy == 0 || buy > sell;

		return hasNoNegativePrice && hasAtLeastOnePrice && noInfiniteMoney;
	}

	@Override
	protected boolean isAdmin() {
		return false;
	}
}
