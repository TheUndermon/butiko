package me.undermon.shop;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ItemFrame;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import me.undermon.shop.exceptions.ShopInvalidContainerException;
import me.undermon.shop.exceptions.ShopInvalidItemframeException;
import me.undermon.shop.exceptions.ShopInvalidPersistenceException;
import me.undermon.shop.exceptions.ShopInvalidStateException;

public abstract class BaseShop implements Shop {
	private final Plugin plugin;
	protected final ItemFrame itemFrame;
	protected final ShopDataAccessor shopDataAccessor;

	protected BaseShop(ItemFrame itemFrame, ShopDataAccessor shopDataAccessor, Plugin plugin) {
		this.itemFrame = Objects.requireNonNull(itemFrame);
		this.shopDataAccessor = Objects.requireNonNull(shopDataAccessor);
		this.plugin = Objects.requireNonNull(plugin);
	}

	protected abstract boolean isShopContainerValid();

	protected void isValidShopOrThrow() throws ShopInvalidStateException {
		if (!this.itemFrame.isValid()) {
			throw new ShopInvalidItemframeException();
		}

		if (this.itemFrame.getItem().getType() == Material.AIR) {
			throw new ShopInvalidItemframeException();
		}

		if (!this.isShopContainerValid()) {
			throw new ShopInvalidContainerException();
		}

		if (!this.shopDataAccessor.hasShopData(itemFrame)) {
			throw new ShopInvalidPersistenceException();
		}
	}

	@Override
	public ItemFrame getItemFrame() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.itemFrame;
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
	public void setBuyPrice(double price) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		this.shopDataAccessor.setBuyPrice(price, itemFrame);
	}

	@Override
	public void setSellPrice(double price) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		this.shopDataAccessor.setSellPrice(price, itemFrame);
	}

	@Override
	public int amount() throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		return this.shopDataAccessor.amount(itemFrame).get();
	}

	@Override
	public void setAmount(int amount) throws ShopInvalidStateException {
		this.isValidShopOrThrow();

		this.shopDataAccessor.setAmount(amount, itemFrame);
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
