package me.undermon.shop;

import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.Economy;

public abstract class Shop {
	private static final String NAMESPACE = "butiko";
	private static final NamespacedKey ADMIN = new NamespacedKey(NAMESPACE, "admin");
	private static final NamespacedKey SELL = new NamespacedKey(NAMESPACE, "sell");
	private static final NamespacedKey BUY = new NamespacedKey(NAMESPACE, "buy");
	private static final NamespacedKey AMOUNT = new NamespacedKey(NAMESPACE, "amount");
	private static final NamespacedKey OWNER = new NamespacedKey(NAMESPACE, "owner");
	protected ItemStack product;
	protected PersistentDataContainer data;
	
	protected Shop(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		this.data = itemFrame.getPersistentDataContainer();
		this.product = itemFrame.getItem().asQuantity(this.data.get(AMOUNT, PersistentDataType.INTEGER));
	}

	public UUID owner() {
		return UUID.fromString(this.data.get(OWNER, PersistentDataType.STRING));
	}

	public ItemStack product() {
		return new ItemStack(this.product);
	}

	public TransactionResult buy(Player client, Economy economy) {
		if (this.buyPrice() == 0) {
			return TransactionResult.Builder.sellOnly().build();
		}

		if (this.stock() < this.product.getMaxStackSize()) {
			return TransactionResult.Builder.noStock().build();
		}

		if (!economy.has(client, this.buyPrice())) {
			return TransactionResult.Builder.clientNoFunds().build();
		}

		if (capacityOf(client, product) < this.product.getMaxStackSize()) {
			return TransactionResult.Builder.clientNoSpace().build();
		}

		economy.withdrawPlayer(client, this.sellPrice());
		client.getInventory().addItem(new ItemStack(this.product));

		this.afterBuy(client, economy);

		return TransactionResult.Builder.boughtSuccesfully().
			addArg("NAMESPACE").
			addArg(Component.translatable(product).toString()).
			build();
	}

	protected abstract void afterBuy(Player client, Economy economy);

	public TransactionResult sell(Player client, Economy economy) {
		if (this.sellPrice() == 0) {
			return TransactionResult.Builder.buyOnly().build();
		}

		if (this.stock() < this.product.getMaxStackSize()) {
			return TransactionResult.Builder.noStock().build();
		}

		if (!economy.has(client, this.sellPrice())) {
			return TransactionResult.Builder.clientNoFunds().build();
		}

		if (capacityOf(client, product) < this.product.getMaxStackSize()) {
			return TransactionResult.Builder.clientNoSpace().build();
		}

		economy.depositPlayer(client, this.sellPrice());
		client.getInventory().removeItem(new ItemStack(this.product));

		this.afterSell(client, economy);

		return TransactionResult.Builder.soldSuccesfully().
			addArg("NAMESPACE").
			addArg(Component.translatable(product).toString()).
			build();
	}

	protected abstract void afterSell(Player client, Economy economy);

	public abstract int stock();

	public double sellPrice() {
		return this.data.get(SELL, PersistentDataType.DOUBLE); 
	}

	public double buyPrice() {
		return getBuyPrice(); 
	}

	protected Double getBuyPrice() {
		return this.data.get(BUY, PersistentDataType.DOUBLE);
	}

	public void sellPrice(double price) {
		this.data.set(SELL, PersistentDataType.DOUBLE, price);
	}

	public void buyPrice(double price) {
		this.data.set(BUY, PersistentDataType.DOUBLE, price);
	}

	public int amount() {
		return this.data.get(AMOUNT, PersistentDataType.INTEGER); 
	}

	public ManagingResult amount(int amount) {
		if (isValidAmount(this.product, amount)) {
			this.data.set(AMOUNT, PersistentDataType.INTEGER, amount);

			return ManagingResult.VALUE_UPDATED;
		} else {
			return ManagingResult.INVALID_AMOUNT;
		}
	}

	public boolean isAdmin() {
		return this.data.get(ADMIN, PersistentDataType.BOOLEAN); 
	}

	private static boolean isAllowedContainer(Container container) {
		return !(container instanceof Chest && container instanceof Barrel  && container instanceof ShulkerBox);
	}

	public static boolean isShop(ItemFrame itemframe) {
		return Objects.requireNonNull(itemframe, "itemframe is not a shop").getPersistentDataContainer().has(ADMIN, PersistentDataType.BOOLEAN);
	}

	public static PossibleShop at(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		PersistentDataContainer datacontainer = itemFrame.getPersistentDataContainer();

		Shop shop = null;

		if (datacontainer.has(OWNER, PersistentDataType.STRING)) {
			shop = (datacontainer.get(ADMIN, PersistentDataType.BOOLEAN)) ? new AdminShop(itemFrame) : new NormalShop(itemFrame);
			
			return new PossibleShop(ManagingResult.SHOP_FOUND, shop);
		} else {

			return new PossibleShop(ManagingResult.SHOP_NOT_FOUND, shop);
		}
	}

	public static ManagingResult removeAt(ItemFrame itemFrame) {
		Objects.requireNonNull(itemFrame);

		if (!isShop(itemFrame)) {
			return ManagingResult.SHOP_NOT_FOUND;
		}

		PersistentDataContainer datacontainer = itemFrame.getPersistentDataContainer();

		datacontainer.remove(OWNER);
		datacontainer.remove(AMOUNT);
		datacontainer.remove(BUY);
		datacontainer.remove(SELL);
		datacontainer.remove(ADMIN);

		return ManagingResult.SHOP_REMOVED;
	}

	public static PossibleShop createAt(ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice, boolean isAdmin) {
		Shop shop = null;
		
		if (isShop(itemFrame)) {
			return new PossibleShop(ManagingResult.ALREADY_EXISTS, shop);
		}

		if (itemFrame.getItem().getType() == Material.AIR) {
			return new PossibleShop(ManagingResult.EMPTY_ITEMFRAME, shop);
		}

		if (!isValidAmount(itemFrame.getItem(), amount)) {
			return new PossibleShop(ManagingResult.INVALID_AMOUNT, shop);
		}

		if (buyPrice < 0 || sellPrice < 0) {
			return new PossibleShop(ManagingResult.NEGATIVE_PRICE, shop);
		}

		if (buyPrice == 0 && sellPrice == 0) {
			return new PossibleShop(ManagingResult.MUST_SELL_OR_BUY, shop);
		}

		if (sellPrice > buyPrice) {
			return new PossibleShop(ManagingResult.BUY_PRICE_TOO_LOW, shop);
		}

		if (!isAdmin && !(getBlockHolding(itemFrame).getBlockData() instanceof Container container && isAllowedContainer(container))) {
			return new PossibleShop(ManagingResult.INVALID_CONTAINER, shop);
		}

		var data = itemFrame.getPersistentDataContainer();

		data.set(OWNER, PersistentDataType.STRING, owner.getUniqueId().toString());
		data.set(AMOUNT, PersistentDataType.INTEGER, amount);
		data.set(BUY, PersistentDataType.DOUBLE, buyPrice);
		data.set(SELL, PersistentDataType.DOUBLE, sellPrice);
		data.set(ADMIN, PersistentDataType.BOOLEAN, isAdmin);

		return new PossibleShop(ManagingResult.SHOP_CREATED, at(itemFrame).shop());
	}

	private static boolean isValidAmount(ItemStack itemStack, int amount) {
		return amount < 1 || amount > itemStack.getMaxStackSize();
	}

	protected static Block getBlockHolding(ItemFrame itemframe) {
		return itemframe.getWorld().getBlockAt(itemframe.getLocation()).getRelative(itemframe.getAttachedFace());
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
}
