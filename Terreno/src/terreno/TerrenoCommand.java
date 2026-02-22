package terreno;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import com.sk89q.worldedit.BlockVector;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import lib.APICommand;
import lib.ItemBuilder;
import utils.Cuboid;
import utils.ListUtils;
import utils.LocationUtils;
import utils.NumberUtils;
import utils.RegionEnterEvent;

public class TerrenoCommand extends APICommand implements Listener
{
    
    public TerrenoCommand() {
        super("terreno", "Comando de Terrenos", "/terrenos", new String[] { "terrenos", "t", "plot", "plotme" });
    }
    
	@SuppressWarnings("deprecation")
	public void onCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            return;
        }
        Player player = (Player)sender;
        WorldGuardPlugin wg = Main.getWorldGuard();
        RegionManager regionManager = wg.getRegionManager(player.getWorld());
        Location loc = player.getLocation();
        ApplicableRegionSet set = regionManager.getApplicableRegions(player.getLocation());
        if (args.length == 0) {
            this.sendHelp(player);
            return;
        }
        String lowerCase = args[0].toLowerCase();
        switch (lowerCase) {
            case "info": {
                if (!player.getWorld().getName().equalsIgnoreCase("terrenos")) {
                	sender.sendMessage("§cComando exclusivo ao /terrenos.");
                    return;
                }
                ProtectedRegion region = null;
				Iterator<ProtectedRegion> iterator = set.iterator();
                if (iterator.hasNext()) {
                    ProtectedRegion r = (ProtectedRegion) iterator.next();
                    if (r.getId().startsWith("terreno-")) {
                        region = r;
                    }
                }
                if (region == null) {
                    sender.sendMessage("§cNão há informações a serem mostradas aqui.");
                    return;
                }
                String pvp = (region.getFlag(DefaultFlag.PVP) == null || ((StateFlag.State)region.getFlag(DefaultFlag.PVP)).equals(StateFlag.State.ALLOW)) ? "§cligado" : "§7(desligado)";
                sender.sendMessage("ID: §6" + region.getId().split("-")[1]);
                sender.sendMessage("PVP: " + pvp);
                if (region.getOwners().getUniqueIds().contains(player.getUniqueId())) {
                    List<String> members = new ArrayList<String>();
                    for (UUID uuid : region.getMembers().getUniqueIds()) {
                        if (uuid.equals(player.getUniqueId())) {
                            continue;
                        }
                        members.add(Bukkit.getOfflinePlayer(uuid).getName());
                    }
                    String amigos = members.isEmpty() ? "nenhum" : ListUtils.compile(", ", members, 0);
                    sender.sendMessage("Amigos: §6" + amigos);
                    break;
                }
                break;
            }
            case "comprar": {
                if (args.length > 2) {
                	sender.sendMessage("§cUtilize /terreno comprar <tamanho>!");
                    return;
                }
                if (Terreno.getTerrenos(player, false).size() >= getMaxTerrenos(player)) {
                	player.sendMessage("§cVocê execeu o número maximo de terrenos: "+ getMaxTerrenos(player));
                	return;
                }
                if (args.length != 1) {
                    String size = args[1];
                    Type type = null;
                    try {
                        type = Type.valueOf(size.toUpperCase());
                    }
                    catch (Exception ex) {
                    	player.sendMessage("§cVocê inseriu um tipo de terreno inválido.");
                        return;
                    }
                    if (Terreno.addTerreno(player, type)) {
                    	player.sendMessage("§aTerreno comprado com sucesso!");
                    }
                    break;
                }
                ProtectedRegion current = null;
                Player owner = null;
                for (ProtectedRegion region2 : set) {
                    if (region2.getFlag(DefaultFlag.PRICE) != null && !region2.getOwners().contains(player.getUniqueId())) {
                        current = region2;
                        Iterator<UUID> iterator4 = current.getOwners().getUniqueIds().iterator();
                        if (iterator4.hasNext()) {
                            UUID uuid2 = iterator4.next();
                            owner = Bukkit.getPlayer(uuid2);
                        }
                        break;
                    }
                }
                if (current == null || owner == null) {
                	player.sendMessage("§cVocê não está num terreno comprável.");
                    return;
                }
                if (current.getOwners().getUniqueIds().contains(player.getUniqueId())) {
                	player.sendMessage("§cVocê já possui este terreno.");
                    return;
                }
                double priceDouble = (double)current.getFlag(DefaultFlag.PRICE);
                int price = (int)priceDouble;
                if (Main.ECON.getBalance(player.getName()) < price) {
                    player.sendMessage("§cVocê não tem coins suficientes. ");
                    return;
                }
                Main.ECON.withdrawPlayer(player.getName(), price);
                Main.ECON.depositPlayer(owner.getName(), price);
                player.sendMessage("§aVocê comprou este terreno por §f" + price + "§a coins!");
                owner.sendMessage("§a" + player.getName()+ " comprou seu terreno que estava á venda!");
                current.setFlag(DefaultFlag.PRICE, null);
                current.setFlag(DefaultFlag.EXIT_DENY_MESSAGE, null);
                current.getOwners().clear();
                current.getOwners().addPlayer(player.getUniqueId());
                current.getMembers().clear();
                break;
            }
            case "setspawn": {
                if (args.length != 1) {
                	player.sendMessage("§cUtilize /terreno setspawn!");
                    return;
                }
                ProtectedRegion current = null;
                for (ProtectedRegion region3 : set) {
                    if (region3.getOwners().contains(player.getUniqueId())) {
                        current = region3;
                        break;
                    }
                }
                if (current == null) {
                	player.sendMessage("§cVocê está num terreno que não lhe pertence.");
                    return;
                }
                current.setFlag(DefaultFlag.ENTRY_DENY_MESSAGE, LocationUtils.serializeLocation(loc, false, true));
                player.sendMessage("§aVocê definiu o spawn do seu terreno.");
                break;
            }
            case "pvp": {
                if (args.length != 2 || (!args[1].equalsIgnoreCase("on") && !args[1].equalsIgnoreCase("off"))) {
                	player.sendMessage("§cUtilize /terreno pvp <on/off>!");
                    return;
                }
                String arg = args[1];
                ProtectedRegion current2 = null;
                for (ProtectedRegion region2 : set) {
                    if (region2.getOwners().contains(player.getUniqueId())) {
                        current2 = region2;
                        break;
                    }
                }
                if (current2 == null) {
                	player.sendMessage("§cVocê está num terreno que não lhe pertence.");
                    return;
                }
                boolean state = arg.equalsIgnoreCase("on");
                boolean currently = current2.getFlag(DefaultFlag.PVP) != null && current2.getFlag(DefaultFlag.PVP) == StateFlag.State.DENY;
                if (!state && currently) {
                	player.sendMessage("§cO pvp já está desativado.");
                    return;
                }
                if (state && !currently) {
                	player.sendMessage("§cO pvp já está ativado.");
                    return;
                }
                if (!state) {
                    if (Main.ECON.getBalance(player.getName()) < 1000) {
                        player.sendMessage("§cVocê precisa de 1000 coins para desativar o pvp do seu terreno.");
                        return;
                    }
                    Main.ECON.withdrawPlayer(player.getName(), 1000);
                }
                current2.setFlag(DefaultFlag.PVP, (state ? StateFlag.State.ALLOW : StateFlag.State.DENY));
                player.sendMessage("§aVocê" + (state ? " ativou" : " desativou") + " o pvp do seu terreno" + (state ? "." : " e perdeu §f1000§a coins."));
                break;
            }
            case "addamigo": {
                if (args.length != 2) {
                	player.sendMessage("§cUtilize /terreno addamigo <nick>!");
                    return;
                }
                String nick = args[1];
                ProtectedRegion current2 = null;
                for (ProtectedRegion region2 : set) {
                    if (region2.getOwners().contains(player.getUniqueId())) {
                        current2 = region2;
                        break;
                    }
                }
                if (current2 == null) {
                	player.sendMessage("§cVocê está num terreno que não lhe pertence.");
                    return;
                }
                if (nick.equalsIgnoreCase(player.getName())) {
                	player.sendMessage("§cVocê não pode convidar você mesmo.");
                    return;
                }
                Player target = Bukkit.getPlayer(nick);
                if (target == null) {
                	player.sendMessage("§cEsse jogador não está online.");
                    return;
                }
                if (current2.getMembers().contains(target.getUniqueId())) {
                	player.sendMessage("§cEsse jogador já é membro do terreno.");
                    return;
                }
                current2.getMembers().addPlayer(target.getUniqueId());
                player.sendMessage("§aVocê adicionou " + target.getName() + " á lista membros do terreno.");
                break;
            }
            case "removeramigo": {
                if (args.length != 2) {
                	player.sendMessage("§cUtilize /terreno removeramigo <nick>!");
                    return;
                }
                String nick = args[1];
                ProtectedRegion current2 = null;
                for (ProtectedRegion region2 : set) {
                    if (region2.getOwners().contains(player.getUniqueId())) {
                        current2 = region2;
                        break;
                    }
                }
                if (current2 == null) {
                	player.sendMessage("§cVocê está num terreno que não lhe pertence.");
                    return;
                }
                if (nick.equalsIgnoreCase(player.getName())) {
                	player.sendMessage("§cVocê não pode remover você mesmo.");
                    return;
                }
                Player target = Bukkit.getPlayer(nick);
                if (target == null) {
                	player.sendMessage("§cEsse jogador não está online.");
                    return;
                }
                if (!current2.getMembers().contains(target.getUniqueId())) {
                	player.sendMessage("§cEsse jogador não é membro do terreno.");
                    return;
                }
                current2.getMembers().removePlayer(target.getUniqueId());
                player.sendMessage("§aVocê removeu " + target.getName() + " á lista membros do terreno.");
                break;
            }
            case "vender": {
                if (args.length != 2) {
                	player.sendMessage("§cUtilize /terreno vender <preço/remover>!");
                    return;
                }
                boolean remove = args[1].equalsIgnoreCase("remover");
                if (!remove && (!NumberUtils.isInteger(args[1]) || Integer.parseInt(args[1]) <= 0)) {
                	player.sendMessage("§cVocê inseriu um preço inválido.");
                    return;
                }
                ProtectedRegion current2 = null;
                for (ProtectedRegion region2 : set) {
                    if (region2.getOwners().contains(player.getUniqueId())) {
                        current2 = region2;
                        break;
                    }
                }
                if (current2 == null) {
                	player.sendMessage("§cVocê está num terreno que não lhe pertence.");
                    return;
                }
                boolean isSelling = current2.getFlag(DefaultFlag.PRICE) != null;
                if (remove && !isSelling) {
                	player.sendMessage("§cEste terreno não está venda.");
                    return;
                }
                if (remove) {
                    current2.setFlag(DefaultFlag.PRICE, null);
                    player.sendMessage("§aVocê retirou a venda deste terreno.");
                    return;
                }
                int price2 = Integer.parseInt(args[1]);
                current2.setFlag(DefaultFlag.PRICE, (double)price2);
                player.sendMessage("§aO seu terreno esta agora á venda por §f" + price2 + "§a coins.");
                break;
            }
            case "ir": {
                if (args.length != 1) {
                	player.sendMessage("§cUtilize /terreno ir!");
                    return;
                }
                List<ProtectedRegion> terrenos = Terreno.getTerrenos(player, true);
                if (terrenos.isEmpty()) {
                	player.sendMessage("§cVocê não tem nenhum terreno.");
                    return;
                }
                Inventory inv = Bukkit.createInventory(null, 54, "Lista de Terrenos");
                int ownerAux = 0;
                int memberAux = 9;
                ItemBuilder clay = new ItemBuilder(Material.STAINED_CLAY);
                clay.setLore(new String[] { "§7Clique para teleportar." });
                for (ProtectedRegion terreno : terrenos) {
                    boolean owner2 = terreno.getOwners().contains(player.getUniqueId());
                    net.md_5.bungee.api.ChatColor color = owner2 ? net.md_5.bungee.api.ChatColor.GREEN : net.md_5.bungee.api.ChatColor.GOLD;
                    clay.setDurability(owner2 ? 5 : 4);
                    clay.setDisplayName(color + "Terreno #" + terreno.getId().split("-")[1]);
                    if (owner2) {
                        inv.setItem(ownerAux, clay.build());
                        ++ownerAux;
                    }
                    else {
                        inv.setItem(memberAux, clay.build());
                        ++memberAux;
                    }
                }
                player.openInventory(inv);
                break;
            }
            case "abandonar": {
                if (args.length != 1) {
                	player.sendMessage("§cUtilize /terreno abandonar!");
                    return;
                }
                ProtectedRegion current = null;
                for (ProtectedRegion region3 : set) {
                    if (region3.getOwners().contains(player.getUniqueId())) {
                        current = region3;
                        break;
                    }
                }
                if (current == null) {
                	player.sendMessage("§cVocê está num terreno que não lhe pertence.");
                    return;
                }
                BlockVector min = current.getMinimumPoint();
                BlockVector max = current.getMaximumPoint();
                Cuboid cuboid = new Cuboid(new Location(player.getWorld(), min.getX(), min.getY(), min.getZ()), new Location(player.getWorld(), max.getX(), max.getY(), max.getZ()));
                for (Block block : cuboid.getSolidBlocks()) {
                    int y = block.getY();
                    if (y == 0) {
                        continue;
                    }
                    if (y < 3 && block.getType() == Material.DIRT) {
                        continue;
                    }
                    if (y == 3 && block.getType() == Material.GRASS) {
                        continue;
                    }
                    if (block.getState() instanceof InventoryHolder) {
                        ((InventoryHolder)block.getState()).getInventory().clear();
                    }
                    block.setType(Material.AIR);
                }
                for (int x = min.getBlockX(); x <= max.getBlockX(); ++x) {
                    for (int y2 = 1; y2 < 4; ++y2) {
                        for (int z = min.getBlockZ(); z <= max.getBlockZ(); ++z) {
                            Block block2 = player.getWorld().getBlockAt(x, y2, z);
                            block2.setType((y2 == 3) ? Material.GRASS : Material.DIRT);
                        }
                    }
                }
                regionManager.removeRegion(current.getId());
                player.sendMessage("§cVocê abandonou o seu terreno.");
                break;
            }
            default: {
                this.sendHelp(player);
                break;
            }
        }
    }
    
    private void sendHelp(Player player) {
        player.sendMessage("§e/terreno comprar <tamanho> §8-§7 Compra um terreno.");
        player.sendMessage("§e/terreno abandonar §8-§7 Abandona e destrói um terreno.");
        player.sendMessage("§e/terreno info §8-§7 Mostra informações sobre um terreno.");
        player.sendMessage("§e/terreno ir §8-§7 Lista seus terrenos.");
        player.sendMessage("§e/terreno addamigo <nick> §8-§7 Adiciona um amigo.");
        player.sendMessage("§e/terreno removeamigo <nick> §8-§7 Remove um amigo.");
        player.sendMessage("§e/terreno pvp <on/off> §8-§7 Altera o estado de pvp.");
        player.sendMessage("§e/terreno setspawn §8-§7 Definir o spawn do terreno.");
        player.sendMessage("§e/terreno vender <preço> §8-§7 Vende o seu terreno.");
    }
    
    

    @SuppressWarnings("deprecation")
	@EventHandler
    public void onRegionEnter(RegionEnterEvent event) {
        Player player = event.getPlayer();
        ProtectedRegion to = event.getTo();
        if (to.getOwners().contains(player.getUniqueId())) {
            return;
        }
        if (to.getFlag(DefaultFlag.PRICE) != null) {
            double priceDouble = (double)to.getFlag(DefaultFlag.PRICE);
            int price = (int)priceDouble;
        	player.sendMessage("§aVocê entrou num terreno que está á venda!");
        	player.sendMessage("§aCusto: §f" + price + "§a coins.");
        }
    }

    
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getInventory();
        if (inventory.getName().equals("Lista de Terrenos")) {
        	ItemStack click = event.getCurrentItem();
            if (click == null || click.getType() != Material.STAINED_CLAY) {
            	event.setCancelled(true);
                return;  	
            }
            String name = net.md_5.bungee.api.ChatColor.stripColor(click.getItemMeta().getDisplayName());
            int id = Integer.parseInt(name.split("Terreno #")[1]);
            String regionId = "terreno-" + id;
			ProtectedRegion region = Main.getWorldGuard().getRegionManager(Bukkit.getWorld("terrenos")).getRegion(regionId);
			Location spawn = LocationUtils.deserializeLocation(region.getFlag(DefaultFlag.ENTRY_DENY_MESSAGE));
			event.setCancelled(true);
			player.closeInventory();
			player.teleport(spawn);
        }
    }
    
    public int getMaxTerrenos(Player p) {
    	if (p.hasPermission("vip3")) {
    		return 7;
    	}
    	if (p.hasPermission("vip2")) {
    		return 5;
    	}
    	if (p.hasPermission("vip")) {
    		return 3;
    	}
    	return 1;
    }
    
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location from = event.getFrom();
        Location to = event.getTo();
        if (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ()) {
            return;
        }
        Set<ProtectedRegion> regionsFrom = getRegions(from);
        Set<ProtectedRegion> regionsTo = getRegions(to);
        if (regionsFrom == null && regionsTo != null) {
            for (ProtectedRegion r : regionsTo) {
                RegionEnterEvent regionEvent = new RegionEnterEvent(null, r, player);
                Bukkit.getPluginManager().callEvent(regionEvent);
            }
        }
        else if (regionsFrom != null && regionsTo != null) {
            for (ProtectedRegion region : regionsTo) {
                if (!regionsFrom.contains(region)) {
                    for (ProtectedRegion rr : regionsFrom) {
                        if (rr == region) {
                            continue;
                        }
                        RegionEnterEvent regionEvent2 = new RegionEnterEvent(rr, region, player);
                        Bukkit.getPluginManager().callEvent(regionEvent2);
                    }
                }
            }
        }
    }
    
    public static Set<ProtectedRegion> getRegions(Location l) {
        ApplicableRegionSet set = Main.getWorldGuard().getRegionManager(l.getWorld()).getApplicableRegions(l);
        Set<ProtectedRegion> rg = (Set<ProtectedRegion>)set.getRegions();
        if (rg.isEmpty()) {
            return null;
        }
        return rg;
    }
}

