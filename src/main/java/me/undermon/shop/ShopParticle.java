package me.undermon.shop;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ItemFrame;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

class ShopParticle extends BukkitRunnable {
	private Location particleLocation;
	private double spreadZ;
	private double spreadY;
	private double spreadX;
	private World world;

	public ShopParticle(ItemFrame itemframe) {
		Location loc = itemframe.getLocation();
		world = loc.getWorld();
		BlockFace facing = itemframe.getFacing();

		final double offsetRatio = 0.15;
		
		final double offSetX = facing.getModX() * offsetRatio;
		final double offSetY = facing.getModY() * offsetRatio;
		final double offSetZ = facing.getModZ() * offsetRatio;
		
		final double spread = 0.15;
		
		spreadX = facing.getModX() == 0 ? spread : 0.0;
		spreadY = facing.getModY() == 0 ? spread : 0.0;
		spreadZ = facing.getModZ() == 0 ? spread : 0.0;
		
		particleLocation = loc.add(loc, offSetX, offSetY, offSetZ);
	}

	@Override
	public void run() {
		this.world.spawnParticle(Particle.COMPOSTER, particleLocation, 1, spreadX, spreadY, spreadZ);
	}

	public static int start(ItemFrame itemFrame, Plugin plugin) {
		int taskId = new ShopParticle(itemFrame).runTaskTimer(plugin, 0, 20).getTaskId();
		System.out.println("CREATED: " + taskId);
		return taskId;
	}

	public static void stop(int id) {
		System.out.println("CANCELLED: " + id);
		Bukkit.getScheduler().cancelTask(id);
	}
}
