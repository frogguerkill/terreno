package utils;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationUtils
{
    
    public static Location deserializeLocation(String str) {
        String[] split = str.split(";");
        if (split.length < 4) {
            return null;
        }
        Location location = new Location(Bukkit.getWorld(split[0]), 0.0, 0.0, 0.0);
        location.setX((double)new Double(split[1]));
        location.setY((double)new Double(split[2]));
        location.setZ((double)new Double(split[3]));
        if (split.length < 6) {
            return location;
        }
        location.setYaw((float)new Float(split[4]));
        location.setPitch((float)new Float(split[5]));
        return location;
    }
    
    public static String serializeLocation(Location loc, boolean round, boolean direction) {
        StringBuilder builder = new StringBuilder();
        World world = loc.getWorld();
        builder.append(world.getName() + ";");
        builder.append((round ? loc.getBlockX() : loc.getX()) + ";");
        builder.append((round ? loc.getBlockY() : loc.getY()) + ";");
        builder.append(round ? loc.getBlockZ() : loc.getZ());
        if (direction) {
            builder.append(";" + (round ? ((float)(int)loc.getYaw()) : loc.getYaw()) + ";");
            builder.append(round ? ((float)(int)loc.getPitch()) : loc.getPitch());
        }
        return builder.toString();
    }
    
}
