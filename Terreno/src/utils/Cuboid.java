package utils;

import org.bukkit.block.*;
import org.bukkit.*;
import java.util.*;

public class Cuboid
{
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;
    private World world;
    
    public Cuboid(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
        this.world = Bukkit.getWorld("world");
    }
    
    public Cuboid(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, String world) {
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
        this.world = Bukkit.getWorld(world);
    }
    
    public Cuboid(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, World world) {
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
        this.world = world;
    }
    
    public Cuboid(Location min, Location max) {
        this(min.getBlockX(), min.getBlockY(), min.getBlockZ(), max.getBlockX(), max.getBlockY(), max.getBlockZ(), min.getWorld());
    }
    
    public Cuboid expand(int x, int y, int z) {
        return new Cuboid(this.minX - x, this.minY - y, this.minZ - z, this.maxX + x, this.maxY + y, this.maxZ + z);
    }
    
    public Cuboid contract(int x, int y, int z) {
        return this.expand(-x, -y, -z);
    }
    
    public Cuboid clone() {
        return new Cuboid(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }
    
    public Location getCenter() {
        double x = (this.maxX - this.minX) / 2;
        double y = (this.maxY - this.minY) / 2;
        double z = (this.maxZ - this.minZ) / 2;
        return new Location(this.world, this.minX + x, this.minY + y, this.minZ + z);
    }
    
    public List<Location> getLocations() {
        List<Location> out = new ArrayList<Location>();
        for (int x = this.minX; x <= this.maxX; ++x) {
            for (int y = this.minY; y <= this.maxY; ++y) {
                for (int z = this.minZ; z <= this.maxZ; ++z) {
                    out.add(this.world.getBlockAt(x, y, z).getLocation());
                }
            }
        }
        return out;
    }
    
    public List<Block> getBlocks() {
        List<Block> out = new ArrayList<Block>();
        for (int x = this.minX; x <= this.maxX; ++x) {
            for (int y = this.minY; y <= this.maxY; ++y) {
                for (int z = this.minZ; z <= this.maxZ; ++z) {
                    out.add(this.world.getBlockAt(x, y, z));
                }
            }
        }
        return out;
    }
    
    public List<Block> getSolidBlocks() {
        List<Block> out = new ArrayList<Block>();
        for (Block b : this.getBlocks()) {
            if (b != null && b.getType() != Material.AIR) {
                out.add(b);
            }
        }
        return out;
    }
    
    public boolean contains(int x, int y, int z) {
        return x >= this.minX && x <= this.maxX && y >= this.minY && x <= this.maxY && z >= this.minZ && z <= this.maxZ;
    }
    
    public Location getMaxLocation() {
        return this.loc(this.maxX, this.maxY, this.maxZ);
    }
    
    public Location getMinLocation() {
        return this.loc(this.minX, this.minY, this.minZ);
    }
    
    private Location loc(double x, double y, double z) {
        return new Location(this.world, x, y, z);
    }
}
