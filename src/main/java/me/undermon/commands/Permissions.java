package me.undermon.commands;

import org.bukkit.permissions.Permissible;

enum Permissions {
	RELOAD("butiko.reload"),
	CREATE_SERVER_SHOP("butiko.admin.create"),
	CREATE_PLAYER_SHOP("butiko.shop.create"),
	REMOVE_PLAYER_SHOP("butiko.shop.remove"),
	REMOVE_OTHER_PLAYER_SHOP("butiko.admin.removeother"),
	REMOVE_SERVER_SHOP("butiko.admin.remove");

	private String node;

	private Permissions(String node) {
		this.node = node;
	}

	public boolean has(Permissible permissible) {
		return permissible.hasPermission(this.node);
	}

	public String getNode() {
		return node;
	}

}
