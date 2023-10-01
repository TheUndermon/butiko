package me.undermon.shop;

import java.util.Optional;

import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.PermissionAttachmentInfo;

class NormalShopCreator extends ShopCreator {

	private static final String PERMISSION = "butiko.create";

	NormalShopCreator(ShopDataAccessor shopDataAccessor, OwnerDataAccessor ownerDataAccessor) {
		super(shopDataAccessor, ownerDataAccessor);
	}

	@Override
	public boolean isValidBlock(Block block) {
		return block.getState()instanceof Container container && isAllowedContainer(container);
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

		return hasNoNegativePrice && hasAtLeastOnePrice && buy > sell;
	}

	@Override
	public boolean isAdmin() {
		return false;
	}

	@Override
	boolean isOwnerAllowed(Player player) {
		Optional<String> permission = player.getEffectivePermissions().stream().
			map(PermissionAttachmentInfo::getPermission).
			filter(node -> node.startsWith(PERMISSION)).
			findFirst();

		return permission.isPresent();
	}

	@Override
	boolean hasShopsAvailable(Player player, OwnerDataAccessor ownerData) {
		Optional<String> permission = player.getEffectivePermissions().stream().
			map(PermissionAttachmentInfo::getPermission).
			filter(node -> node.startsWith(PERMISSION)).
			findFirst();
		
		if (permission.isPresent()) {
			int available = Integer.MAX_VALUE;

			try {
				available = Integer.parseInt(permission.get().split("\\.")[2]);
			} catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
				// Do nothing
			}

			return ownerData.shopCount(player) < available;
		} else {
			return true;
		}
	}

	@Override
	boolean incrementShopCount() {
		return true;
	}
}
