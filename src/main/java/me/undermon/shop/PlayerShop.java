/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.shop;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import org.bukkit.OfflinePlayer;
import org.bukkit.block.Barrel;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.bukkit.Material;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

public final class PlayerShop extends Shop {

	private final OfflinePlayer owner;

	public static CreationResult create(Plugin plugin, ItemFrame itemFrame, OfflinePlayer owner, int amount, double buyPrice, double sellPrice) {
		Objects.requireNonNull(plugin, "Plugin cannot be null");
		Objects.requireNonNull(itemFrame, "ItemFrame cannot be null");
		
		if (itemFrame.getItem().getType() == Material.AIR) {
			return CreationResult.noProduct();
		}
		
		if (!PlayerShop.isHolderBlockValid(itemFrame)) {
			return CreationResult.supportBlockNotAllowed();
		}
		
		if (buyPrice <= 0 && sellPrice <= 0) {
			return CreationResult.notBuyingOrSelling();
		}

		if (buyPrice != 0 && buyPrice <= sellPrice) {
			return CreationResult.buyLessThanSellPrice();
		}

		Shop shop = new PlayerShop(
			plugin,
			itemFrame,
			owner,
			itemFrame.getItem().asQuantity(Shop.getAmountOrFallback(itemFrame.getItem(), amount)),
			buyPrice,
			sellPrice
		);
		
		return CreationResult.success(shop);
	}
	
	// Used by ShopRepository
	public PlayerShop(Plugin plugin, ItemFrame itemFrame, byte[] owner, ItemStack product, double buyPrice, double sellPrice) {
		super(plugin, itemFrame, product, buyPrice, sellPrice);
		this.owner = deserializeOfflinePlayer(owner);
	}

	private PlayerShop(Plugin plugin, ItemFrame itemFrame, OfflinePlayer owner, ItemStack product, double buyPrice, double sellPrice) {
		super(plugin, itemFrame, product, buyPrice, sellPrice);
		this.owner = owner;
	}

	private Inventory getInventory() {
		Container container = (Container) Shop.getBlockHolding(this.itemFrame).getState();

		return container.getInventory();
	}

	@Override
	protected int onStock() {
		return Stream.of(getInventory().getStorageContents()).
			filter(Objects::nonNull).
			filter(item -> item.isSimilar(this.product)).
			mapToInt(ItemStack::getAmount).
			sum() / this.product.getAmount();
	}

	@Override
	protected boolean hasValidHoldingBlock() {
		return PlayerShop.isHolderBlockValid(this.itemFrame);
	}

	private static boolean isHolderBlockValid(ItemFrame itemFrame) {
		return Shop.getBlockHolding(itemFrame).getState() instanceof Container container && PlayerShop.isAllowedContainer(container);
	}

	private static boolean isAllowedContainer(Container container) {
		return container instanceof Chest || container instanceof Barrel || container instanceof ShulkerBox;
	}

	@Override
	protected TransactionResult onBuy(Player client, Economy economy) {

		EconomyResponse depositOwner = economy.depositPlayer(this.owner, this.buyPrice);

		if (depositOwner.type != ResponseType.SUCCESS) {
			return TransactionResult.unknownFailure(this);
		}

		EconomyResponse withdrawFromClient = economy.withdrawPlayer(client, this.buyPrice);

		if (withdrawFromClient.type == ResponseType.SUCCESS) {			
			client.getInventory().addItem(new ItemStack(this.product));
			this.getInventory().removeItem(this.product);

			return TransactionResult.boughtSuccessfuly(this);

		} else {
			economy.withdrawPlayer(this.owner, this.buyPrice);
			return TransactionResult.unknownFailure(this);
		}
	}

	@Override
	protected TransactionResult onSell(Player client, Economy economy) {

		if (!economy.has(this.owner, this.sellPrice)) {
			return TransactionResult.shopInsufficientFunds(this);
		}

		if (Shop.capacityOf(this.getInventory().getStorageContents(), this.product) < this.product.getAmount()) {
			return TransactionResult.shopInsufficientSpace(this);
		}

		EconomyResponse depositToClient = economy.depositPlayer(client, this.sellPrice);
		EconomyResponse withdrawFromOwner = economy.withdrawPlayer(this.owner, this.sellPrice);

		if (depositToClient.type == ResponseType.SUCCESS && withdrawFromOwner.type == ResponseType.SUCCESS) {
			client.getInventory().removeItem(this.product);
			
			this.getInventory().addItem(new ItemStack(this.product));

			return TransactionResult.soldSuccessfuly(this);
		} else {
			if (depositToClient.type == ResponseType.SUCCESS) {
				economy.withdrawPlayer(client, this.sellPrice);
			}

			if (withdrawFromOwner.type == ResponseType.SUCCESS) {
				economy.depositPlayer(this.owner, this.sellPrice);
			}

			return TransactionResult.unknownFailure(this);
		}
	}

	@Override
	public boolean isOwner(Object object) {
		if (object instanceof OfflinePlayer player) {
			return this.owner.getUniqueId().equals(player.getUniqueId());
		} else {
			return false;
		}
	}
	
	@Override
	protected byte[] getOwner() {
		return serializeOfflinePlayer(this.owner);
	}

	@Override
	public Optional<String> getOwnerName() {
		return Optional.ofNullable(this.owner.getName());
	}
	
	private static byte[] serializeOfflinePlayer(OfflinePlayer player) {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

		try (var objectOutput = new BukkitObjectOutputStream(outputStream)) {
			objectOutput.writeObject(player);

			return outputStream.toByteArray();
		} catch (IOException e) {
			return new byte[] {};
		}
	}

	private static OfflinePlayer deserializeOfflinePlayer(byte[] data) {
		ByteArrayInputStream inputStream = new ByteArrayInputStream(data);

		try (var objectInput = new BukkitObjectInputStream(inputStream)) {
			return (OfflinePlayer) objectInput.readObject();

		} catch (IOException | ClassNotFoundException e) {
			return null;
		}
	}
}