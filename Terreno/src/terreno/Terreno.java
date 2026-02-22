package terreno;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.util.Vector;

import com.sk89q.worldedit.BlockVector;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.RegionGroup;
import com.sk89q.worldguard.protection.flags.RegionGroupFlag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import lib.ItemBuilder;
import utils.LocationUtils;

public class Terreno
{
    @SuppressWarnings("deprecation")
	public static boolean addTerreno(Player user, Type type) {
        Player player = Bukkit.getPlayer(user.getName());
        Location center = player.getLocation();
        int price = type.getPrice();
        if (!player.getWorld().getName().equalsIgnoreCase("terrenos")) {
        	player.sendMessage("§cVocê deve estar no mundo de construções.");
            return false;
        }
        if (Main.ECON.getBalance(user.getName()) < price) {
            player.sendMessage("§cVocê não tem coins suficientes. ");
            return false;
        }
        World world = Bukkit.getWorld("terrenos");
        WorldGuardPlugin wg = Main.getWorldGuard();
        RegionManager regionManager = wg.getRegionManager(world);
        int radius = type.getRadius();
        Location minLocation = new Location(center.getWorld(), (double)(center.getBlockX() - radius), 0.0, (double)(center.getBlockZ() - radius));
        Location maxLocation = new Location(center.getWorld(), (double)(center.getBlockX() + radius), 256.0, (double)(center.getBlockZ() + radius));
        boolean empty = true;
        for (int x = minLocation.getBlockX(); x <= maxLocation.getBlockX(); ++x) {
            for (int z = minLocation.getBlockZ(); z <= maxLocation.getBlockZ(); ++z) {
                Location loc = new Location(center.getWorld(), (double)x, 0.0, (double)z);
                if (regionManager.getApplicableRegions(loc).size() > 0) {
                    empty = false;
                    break;
                }
            }
        }
        if (!empty) {
        	player.sendMessage("§cJá existe um terreno nas proximidades, escolha outra região.");
            return false;
        }
        int id = -1;
        for (ProtectedRegion region : regionManager.getRegions().values()) {
            if (region.getId().startsWith("terreno-")) {
            	int i = Integer.parseInt(region.getId().split("-")[1]);
            	if (i <= id) {
            		continue;
            	}
            	id = i;
            }
        }
        ++id;
        ProtectedCuboidRegion region2 = new ProtectedCuboidRegion("terreno-" + id, toBlockVector(minLocation), toBlockVector(maxLocation));
        regionManager.addRegion((ProtectedRegion)region2);
        region2.getOwners().addPlayer(player.getUniqueId());
        region2.getMembers().addPlayer(player.getUniqueId());
        StateFlag flag = DefaultFlag.BUILD;
        RegionGroupFlag rFlag = flag.getRegionGroupFlag();
        RegionGroup group = RegionGroup.NON_MEMBERS;
        region2.setFlag(DefaultFlag.BUILD, StateFlag.State.DENY);
        region2.setFlag(rFlag, group);
        region2.setFlag(DefaultFlag.PRICE, null);
        region2.setFlag(DefaultFlag.PVP, StateFlag.State.ALLOW);
        region2.setFlag(DefaultFlag.ENTRY_DENY_MESSAGE, LocationUtils.serializeLocation(center, false, true));
        Main.ECON.withdrawPlayer(player.getName(), price);
        generateWalls(player, region2);
        placeChest(player.getLocation().add(0.0, 0.0, 3.0));
        return true;
    }
    
    public static List<ProtectedRegion> getTerrenos(Player player, boolean member) {
        return getTerrenos(player.getUniqueId(), member);
    }
    
    public static List<ProtectedRegion> getTerrenos(UUID player, boolean member) {
        List<ProtectedRegion> out = new ArrayList<ProtectedRegion>();
        for (ProtectedRegion region : getTerrenos()) {
            if (region.getOwners().contains(player) || (member && region.getMembers().contains(player))) {
                out.add(region);
            }
        }
        return out;
    }
    
    public static List<ProtectedRegion> getTerrenos() {
        World world = Bukkit.getWorld("terrenos");
        WorldGuardPlugin wg = Main.getWorldGuard();
        RegionManager regionManager = wg.getRegionManager(world);
        return new ArrayList<ProtectedRegion>(regionManager.getRegions().values());
    }
    
    private static BlockVector toBlockVector(Location loc) {
        return new BlockVector(loc.getX(), loc.getY(), loc.getZ());
    }
    
    private static void generateWalls(Player p, ProtectedCuboidRegion region) {
        BlockVector min = region.getMinimumPoint();
        BlockVector max = region.getMaximumPoint();
        World world = p.getWorld();
        int minX = min.getBlockX();
        int minZ = min.getBlockZ();
        int maxX = max.getBlockX();
        int maxZ = max.getBlockZ();
        for (int x = minX; x <= maxX; ++x) {
            world.getHighestBlockAt(x, minZ).setType(Material.FENCE);
        }
        for (int z = minZ; z <= maxZ; ++z) {
            world.getHighestBlockAt(minX, z).setType(Material.FENCE);
        }
        for (int x = maxX; x >= minX; --x) {
            world.getHighestBlockAt(x, maxZ).setType(Material.FENCE);
        }
        for (int z = maxZ; z >= minZ; --z) {
            world.getHighestBlockAt(maxX, z).setType(Material.FENCE);
        }
    }
    
    @SuppressWarnings("deprecation")
	private static void placeChest(Location loc) {
        loc = loc.getWorld().getHighestBlockAt(loc).getLocation();
        Location chestLocation = loc.clone().add(new Vector(0, 1, 0));
        chestLocation.getBlock().setType(Material.CHEST);
        loc.getBlock().setType(Material.WOOD_STEP);
        loc.getBlock().setData((byte)9);
        Chest chest = (Chest)chestLocation.getBlock().getState();
        Inventory inventory = chest.getInventory();
        inventory.setItem(10, new ItemBuilder(Material.WOOD).setAmount(64).build());
        inventory.setItem(11, new ItemBuilder(Material.WORKBENCH).setAmount(2).build());
        inventory.setItem(12, new ItemBuilder(Material.FURNACE).setAmount(4).build());
        inventory.setItem(13, new ItemBuilder(Material.CHEST).setAmount(3).build());
        inventory.setItem(14, new ItemBuilder(Material.IRON_PICKAXE).build());
        inventory.setItem(15, new ItemBuilder(Material.IRON_SPADE).build());
        inventory.setItem(16, new ItemBuilder(Material.IRON_AXE).build());
        chest.update();
    }
}
