package me.undermon.commands;

import org.bukkit.permissions.Permissible;

enum Permissions {
	NO_CREATION_FEE("butiko.nofee"),
	SHOP_PRICE("butiko.price"),
	CREATE_SHOP("butiko.create"),
	RELOAD_FILES("butiko.admin.reload"),
	CREATE_SERVER_SHOP("butiko.admin.create"),
	REMOVE_OTHER_PLAYER_SHOP("butiko.admin.remove");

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
