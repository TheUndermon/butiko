package me.undermon.shop;

import java.util.Random;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ItemFrame;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class ShopParticle extends BukkitRunnable {
	private static final Random RANDOM = new Random();
	private Location particleLocation;
	private double spreadZ;
	private double spreadY;
	private double spreadX;
	private World world;

	public ShopParticle(ItemFrame itemframe) {
		Location location = itemframe.getLocation();
		world = location.getWorld();
		BlockFace facing = itemframe.getFacing();

		final double offsetRatio = 0.15;
		
		final double offSetX = facing.getModX() * offsetRatio;
		final double offSetY = facing.getModY() * offsetRatio;
		final double offSetZ = facing.getModZ() * offsetRatio;
		
		final double spread = 0.15;
		
		spreadX = facing.getModX() == 0 ? spread : 0.0;
		spreadY = facing.getModY() == 0 ? spread : 0.0;
		spreadZ = facing.getModZ() == 0 ? spread : 0.0;
		
		particleLocation = location.add(location, offSetX, offSetY, offSetZ);
	}

	@Override
	public void run() {
		this.world.spawnParticle(Particle.COMPOSTER, particleLocation, 1, spreadX, spreadY, spreadZ);
	}

	public static int start(ItemFrame itemFrame, Plugin plugin) {
		return new ShopParticle(itemFrame).runTaskTimer(plugin, RANDOM.nextInt(0, 21), 20).getTaskId();
	}

	public static void stop(int id) {
		Bukkit.getScheduler().cancelTask(id);
	}
}
