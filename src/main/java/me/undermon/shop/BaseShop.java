package me.undermon.shop;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.exceptions.ShopInvalidContainerException;
import me.undermon.shop.exceptions.ShopInvalidItemframeException;
import me.undermon.shop.exceptions.ShopInvalidPersistenceException;
import me.undermon.shop.exceptions.ShopInvalidStateException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;

public abstract class BaseShop implements Shop {
	protected static final Sound SELL_SOUND = Sound.sound(Key.key("entity.item_frame.add_item"), Sound.Source.NEUTRAL, 1F, 1F);
	protected static final Sound BUY_SOUND = Sound.sound(Key.key("entity.item_frame.remove_item"), Sound.Source.NEUTRAL, 1F, 1F);

	private final Plugin plugin;
	protected final ItemFrame itemFrame;
	protected final ShopDataAccessor shopDataAccessor;

	protected BaseShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		this.itemFrame = Objects.requireNonNull(itemFrame);
		this.shopDataAccessor = Objects.requireNonNull(shopDataAccessor);
		this.plugin = Objects.requireNonNull(plugin);
	}

	protected abstract boolean isShopContainerValid(Block block);

	protected void isValidShopOrThrow() throws ShopInvalidStateException {
		if (!this.itemFrame.isValid()) {
			throw new ShopInvalidItemframeException();
		}

		if (this.itemFrame.getItem().getType() == Material.AIR) {
			throw new ShopInvalidItemframeException();
		}

		if (!this.isShopContainerValid(Utils.getBlockHolding(itemFrame))) {
			throw new ShopInvalidContainerException();
		}

		if (!this.shopDataAccessor.hasShopData(itemFrame)) {
			throw new ShopInvalidPersistenceException();
		}
	}

	@Override
	public double buyPrice() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.shopDataAccessor.buyPrice(itemFrame).get();
	}

	@Override
	public double sellPrice() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.shopDataAccessor.sellPrice(itemFrame).get();
	}

	@Override
	public int amount() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.shopDataAccessor.amount(itemFrame).get();
	}

	@Override
	public boolean isAdmin() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.shopDataAccessor.isAdmin(itemFrame).get();
	}

	@Override
	public OfflinePlayer owner() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.shopDataAccessor.owner(itemFrame).get();
	}

	@Override
	public ItemStack product() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.itemFrame.getItem().asQuantity(this.amount());
	}

	public void startParticles() throws ShopInvalidItemframeException {
		if (!this.itemFrame.isValid()) {
			throw new ShopInvalidItemframeException();
		}

		if (this.itemFrame.getItem().getType() == Material.AIR) {
			throw new ShopInvalidItemframeException();
		}
	
		int id = ShopParticle.start(itemFrame, this.plugin);
		this.shopDataAccessor.setParticleId(id, itemFrame);
	}

	public void stopParticles() throws ShopInvalidPersistenceException {
		Optional<Integer> possibleParticleId = this.shopDataAccessor.particleId(itemFrame);

		if (!possibleParticleId.isPresent()) {
			throw new ShopInvalidPersistenceException();
		}
		
		ShopParticle.stop(possibleParticleId.get());
	}
}
