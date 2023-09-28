package me.undermon.shop;

import java.util.Objects;
import java.util.stream.Stream;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import me.undermon.shop.results.ManagingResult;
import me.undermon.shop.results.TransactionResult;
import net.milkbowl.vault.economy.Economy;

final class NormalShop implements Shop {
	private ItemFrame itemFrame;


	public NormalShop(ItemFrame itemFrame) {
		this.itemFrame = Objects.requireNonNull(itemFrame);
	}

	private void validShopOrThrow() {
		if (!ShopDataAccessor.isShop(itemFrame)) {
			throw new IllegalStateException();
		}
	}

	@Override
	public TransactionResult buy(Player client, Economy economy) {
		this.validShopOrThrow();

		return TransactionResult.noStock();
	}

	@Override
	public TransactionResult sell(Player client, Economy economy) {
		this.validShopOrThrow();

		return TransactionResult.noStock();
	}

	@Override
	public double buyPrice() {
		this.validShopOrThrow();

		return ShopDataAccessor.buyPrice(itemFrame);
	}

	@Override
	public double sellPrice() {
		this.validShopOrThrow();

		return ShopDataAccessor.sellPrice(itemFrame);
	}

	@Override
	public void setBuyPrice(double price) {
		this.validShopOrThrow();

		ShopDataAccessor.setBuyPrice(price, itemFrame);
	}

	@Override
	public void setSellPrice(double price) {
		this.validShopOrThrow();

		ShopDataAccessor.setSellPrice(price, itemFrame);
	}

	@Override
	public int amount() {
		this.validShopOrThrow();

		return ShopDataAccessor.amount(itemFrame);
	}

	@Override
	public ManagingResult setAmount(int amount) {
		this.validShopOrThrow();

		ShopDataAccessor.setAmount(amount, itemFrame);

		return ManagingResult.valueUpdated();
	}

	@Override
	public int stock() {
		this.validShopOrThrow();

		return Integer.MAX_VALUE;
	}

	@Override
	public boolean isAdmin() {
		this.validShopOrThrow();

		return false;
	}

	@Override
	public OfflinePlayer owner() {
		this.validShopOrThrow();

		return ShopDataAccessor.owner(itemFrame);
	}

	@Override
	public ItemStack product() {
		this.validShopOrThrow();

		return this.itemFrame.getItem().asQuantity(ShopDataAccessor.amount(itemFrame));
	}

	@Override
	public void remove() {
		this.validShopOrThrow();

		this.stopParticles();
		ShopDataAccessor.clear(itemFrame);
	}

	@Override
	public void startParticles() {
		this.validShopOrThrow();

		int id = ShopParticle.start(this.itemFrame);
		ShopDataAccessor.setParticleId(id, itemFrame);
	}

	@Override
	public void stopParticles() {
		this.validShopOrThrow();

		ShopParticle.stop(ShopDataAccessor.particleId(itemFrame));
	}

	@Override
	public String toString() {
		return ShopUtil.print(this);
	}

	/**
	 * Calculates the total amount of {@link ItemStack} that given {@link Player} can hold.
	 * 
	 * @param player from which the inventory storage content will be used
	 * @param itemstack that will be counted for.
	 * @return amount in units, not stacks
	 */
	private static int capacityOf(Player player, ItemStack itemstack) {
		ItemStack[] storageContents = player.getInventory().getStorageContents();
		
		int emptySlots = (int) Stream.of(storageContents).filter(Objects::isNull).count();

		int productUnitsInInventory =	Stream.of(storageContents).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			mapToInt(ItemStack::getAmount).
			sum();

		
		int stacksUsed = (int) (Math.ceil(productUnitsInInventory / (double) itemstack.getMaxStackSize()));
		int stacksLeftOverCapacity = stacksUsed * itemstack.getMaxStackSize() - productUnitsInInventory;
		int emptySlotsCapacity = emptySlots * itemstack.getMaxStackSize();

		return emptySlotsCapacity + stacksLeftOverCapacity;
	}

	protected static Block getBlockHolding(ItemFrame itemframe) {
		return itemframe.getWorld().getBlockAt(itemframe.getLocation()).getRelative(itemframe.getAttachedFace());
	}

	private static boolean isAllowedContainer(Container container) {
		return container instanceof Chest || container instanceof Barrel || container instanceof ShulkerBox;
	}

	public static ManagingResult createAt(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {

		if (ShopDataAccessor.isShop(itemFrame)) {
			// TODO
			return ManagingResult.alreadyExists(null);
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return ManagingResult.emptyItemFrame();
		}

		if (!ShopUtil.isValidAmount(itemFrame.getItem(), amount)) {
			return ManagingResult.invalidAmount();
		}

		if (buyPrice < 0 || sellPrice < 0) {
			return ManagingResult.negativePrice();
		}

		if (buyPrice == 0 && sellPrice == 0) {
			return ManagingResult.mustSellOrBuy();
		}

		if (!(getBlockHolding(itemFrame).getState()instanceof Container container && isAllowedContainer(container))) {
			return ManagingResult.invalidContainer();
		}

		ShopDataAccessor.write(itemFrame, owner, amount, buyPrice, sellPrice, false);

		return ManagingResult.shopCreated(new NormalShop(itemFrame));
	}
}
