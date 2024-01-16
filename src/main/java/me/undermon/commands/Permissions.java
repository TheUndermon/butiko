package me.undermon.commands;

import org.bukkit.permissions.Permissible;

enum Permissions {
	PLAYER_SHOP_NO_FEE("butiko.player.nofee"),
	VIEW_SHOP_PRICE("butiko.player.price"),
	CREATE_PLAYER_SHOP("butiko.player.create"),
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
