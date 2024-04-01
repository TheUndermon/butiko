/*
* This Source Code Form is subject to the terms of the Mozilla Public
* License, v. 2.0. If a copy of the MPL was not distributed with this
* file, You can obtain one at https://mozilla.org/MPL/2.0/.
*/

package me.undermon;

import org.bukkit.plugin.Plugin;
import org.joml.Math;

public class Configuration {
	private Plugin plugin;

	public Configuration(Plugin plugin) {
		this.plugin = plugin;

		this.plugin.saveDefaultConfig();
	}

	public void reload() {
		this.plugin.reloadConfig();
	}

	public double getCreateFee() {
		return Math.abs(this.plugin.getConfig().getDouble("create-fee")); 
	}

}
