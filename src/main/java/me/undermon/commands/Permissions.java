package me.undermon.commands;

import org.bukkit.permissions.Permissible;

enum Permissions {
	NO_CREATION_FEE("butiko.nofee"),
	CREATE_SHOP("butiko.create"),
	RELOAD_FILES("butiko.admin.reload"),
	CREATE_SERVER_SHOP("butiko.admin.create"),
	REMOVE_OTHER_PLAYER_SHOP("butiko.admin.remove"),
	TOWNY_CREATE_SHOP_ANYWHERE("butiko.towny.anywhere"),
	TOWNY_CREATE_SHOP_TOWN("butiko.towny.town");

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
