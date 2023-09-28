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
	private ShopDataAccessor data;


	public NormalShop(ItemFrame itemFrame) {
		this.itemFrame = Objects.requireNonNull(itemFrame);
		this.data = new ShopDataAccessor(itemFrame);
	}

	@Override
	public TransactionResult buy(Player client, Economy economy) {
		return TransactionResult.noStock();
	}

	@Override
	public TransactionResult sell(Player client, Economy economy) {
		return TransactionResult.noStock();
	}

	@Override
	public double buyPrice() {
		return this.data.buyPrice();
	}

	@Override
	public double sellPrice() {
		return this.data.sellPrice();
	}

	@Override
	public void setBuyPrice(double price) {
		this.data.setBuyPrice(price);
	}

	@Override
	public void setSellPrice(double price) {
		this.data.setSellPrice(price);
	}

	@Override
	public int amount() {
		return this.data.amount();
	}

	@Override
	public ManagingResult setAmount(int amount) {
		this.data.setAmount(amount);

		return ManagingResult.valueUpdated();
	}

	@Override
	public int stock() {
		return Integer.MAX_VALUE;
	}

	@Override
	public boolean isAdmin() {
		return this.isAdmin();
	}

	@Override
	public OfflinePlayer owner() {
		return this.data.owner();
	}

	@Override
	public ItemStack product() {
		return this.itemFrame.getItem().asQuantity(this.data.amount());
	}

	public void startParticles() {
		int id = ShopParticle.start(this.itemFrame);
		this.data.setParticleId(id);
	}

	public void stopParticles() {
		ShopParticle.stop(this.data.particleId());
	}

	@Override
	public void remove() {
		this.stopParticles();
		ShopDataAccessor.clear(itemFrame);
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

		if (!ProductUtil.isValidAmount(itemFrame.getItem(), amount)) {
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
