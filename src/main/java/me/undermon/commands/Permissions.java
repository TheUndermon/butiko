/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon.commands;

import org.bukkit.permissions.Permissible;

enum Permissions {
	BUTIKO_COMMAND("butiko.command"),
	PLAYER_SHOP_NO_FEE("butiko.player.nofee"),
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
