package me.undermon.shop;

import java.util.Objects;
import java.util.stream.Stream;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.exceptions.IllegalStorageException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.milkbowl.vault.economy.Economy;

public abstract class Shop {

	private static final Sound SELL_SOUND =
		Sound.sound(Key.key("entity.item_frame.add_item"), Sound.Source.NEUTRAL, 1F, 1F);
	private static final Sound BUY_SOUND =
		Sound.sound(Key.key("entity.item_frame.remove_item"), Sound.Source.NEUTRAL, 1F, 1F);

	protected final ItemFrame itemFrame;
	protected final Double buyPrice;
	protected final Double sellPrice;
	protected final OfflinePlayer owner;
	protected final ItemStack product;
	protected final boolean isServerOwned;
	private final Plugin plugin;

	protected Shop(Plugin plugin, ItemFrame itemFrame, OfflinePlayer owner, ItemStack product, double buyPrice, double sellPrice, boolean isServerOwned) {
		this.itemFrame = Objects.requireNonNull(itemFrame);

		this.plugin = plugin;
		this.owner = owner;
		this.product = product;
		this.buyPrice = buyPrice;
		this.sellPrice = sellPrice;
		this.isServerOwned = isServerOwned;
	}

	public enum Transaction {
		SOLD_SUCCESFULLY,
		BOUGHT_SUCCESFULLY,
		BUY_ONLY,
		SELL_ONLY,
		SHOP_INSUFFICIENT_STOCK,
		SHOP_INSUFFICIENT_FUNDS,
		SHOP_INSUFFICIENT_SPACE,
		CLIENT_INSUFFICIENT_FUNDS,
		CLIENT_INSUFFICIENT_SPACE,
		CLIENT_INSUFFICIENT_ITEMS,
		UNKNOWN_FAILURE;

		public boolean isSuccess() {
			return this.equals(SOLD_SUCCESFULLY) || this.equals(BOUGHT_SUCCESFULLY);
		}
	}

	ItemFrame getItemFrame() {
		return itemFrame;
	}

	public boolean isServerOwned() {
		return this.isServerOwned;
	}

	protected abstract boolean hasValidHoldingBlock();

	protected abstract Transaction onBuy(Player client, Economy economy);

	protected abstract Transaction onSell(Player client, Economy economy);

	protected abstract int onStock();

	public boolean isValid() {
		return (
			this.itemFrame.isValid() &&
			this.itemFrame.getItem().getType() != Material.AIR &&
			this.hasValidHoldingBlock()
		);
	}

	public final int stock() {
		if (this.isValid()) {
			return this.onStock();
		} else {
			return 0;
		}
	}

	public final Transaction buy(Player client, Economy economy) throws IllegalStorageException {
		if (!this.isValid()) {
			throw new IllegalStorageException();
		}

		if (this.buyPrice() == 0) {
			return Transaction.SELL_ONLY;
		}

		if (!economy.has(client, this.buyPrice)) {
			return Transaction.CLIENT_INSUFFICIENT_FUNDS;
		}

		if (this.onStock() == 0) {
			return Transaction.SHOP_INSUFFICIENT_STOCK;
		}

		if (Shop.capacityOf(client.getInventory().getStorageContents(), this.product) < this.product.getAmount()) {
			return Transaction.CLIENT_INSUFFICIENT_SPACE;
		}

		Transaction response = this.onBuy(client, economy);
		
		if (response.isSuccess()) {
			this.itemFrame.getWorld().playSound(BUY_SOUND, this.itemFrame);
		}

		return response;
	}

	public final Transaction sell(Player client, Economy economy) throws IllegalStorageException {
		if (!this.isValid()) {
			throw new IllegalStorageException();
		}

		if (this.sellPrice == 0) {
			return Transaction.BUY_ONLY;
		}

		if (!client.getInventory().containsAtLeast(this.product, this.product.getAmount())) {
			return Transaction.CLIENT_INSUFFICIENT_ITEMS;
		}

		Transaction response = this.onSell(client, economy);
		
		if (response.isSuccess()) {
			this.itemFrame.getWorld().playSound(SELL_SOUND, this.itemFrame);			
		}

		return response;
	}

	public final double buyPrice() {
		return this.buyPrice;
	}

	public final double sellPrice() {
		return this.sellPrice;
	}

	public final OfflinePlayer owner() {
		return this.owner;
	}

	public final ItemStack product() {
		return new ItemStack(this.product);
	}

	public final void startParticles() {
		ShopParticle.start(this.itemFrame, this.plugin);
	}

	public final void stopParticles() {
		ShopParticle.stop(this.itemFrame);
	}

	static int capacityOf(ItemStack[] storage, ItemStack itemstack) {
		int emptySlots = (int) Stream.of(storage).filter(Objects::isNull).count();
	
		int total =	Stream.of(storage).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			mapToInt(ItemStack::getAmount).
			sum();
	
		int stacksUsed = (int) Stream.of(storage).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(itemstack)).
			count();
		
		int leftoverCapacity = stacksUsed * itemstack.getMaxStackSize() - total;
		int emptySlotsCapacity = emptySlots * itemstack.getMaxStackSize();
	
		return emptySlotsCapacity + leftoverCapacity;
	}

	static Block getBlockHolding(ItemFrame itemframe) {
		return itemframe.getWorld().getBlockAt(itemframe.getLocation()).getRelative(itemframe.getAttachedFace());
	}

	@Override
	public String toString() {
		return 
			"Shop [product=" + product.getType() +
			", amount=" + this.product.getAmount() +
			", buyPrice=" + buyPrice +
			", sellPrice=" +sellPrice +
			", owner=" + owner.getName() +
			", isServerOwned=" + isServerOwned +
			", itemframe=" + itemFrame.getUniqueId() +
			"]";
	}

	

}
