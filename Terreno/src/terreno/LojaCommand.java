package terreno;

import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.DefaultFlag;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import lib.APICommand;
import lib.APIScheduler;
import lib.Cooldowns;
import utils.ListUtils;
import utils.LocationUtils;
import utils.Teleports;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LojaCommand extends APICommand {
	
    @SuppressWarnings({ "unchecked", "rawtypes" })
	private static LinkedList<Anuncio> fila = new LinkedList();
    private static boolean running = false;

    public LojaCommand() {
        super("loja", "Comando de loja", "/loja", new String[]{"shop", "mercado"});
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
	public void onCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            return;
        }
        Player player = (Player)sender;
        if (args.length == 0) {
            Teleports.teleportPlayer(player, "loja", false);
            return;
        }
        String arg = args[0];
        WorldGuardPlugin wg = Main.getWorldGuard();
        RegionManager regionManager = wg.getRegionManager(player.getWorld());
        if (arg.equalsIgnoreCase("setar")) {
            Player user = (Player)sender;
            if (!user.hasPermission("vip")) {
            	sender.sendMessage("§cVocê precisa do grupo VIP ou superior para executar este comando.");
                return;
            }
            Location loc = player.getLocation();
            ApplicableRegionSet set = regionManager.getApplicableRegions(loc);
            ProtectedRegion current = null;
            for (ProtectedRegion region2 : set) {
                if (!region2.getOwners().contains(player.getUniqueId())) continue;
                current = region2;
                break;
            }
            if (current == null) {
            	player.sendMessage("§cVocê está num terreno que não lhe pertence.");
                return;
            }
            for (ProtectedRegion region2 : Terreno.getTerrenos(player, false)) {
                region2.setFlag(DefaultFlag.EXIT_DENY_MESSAGE, null);
            }
            current.setFlag(DefaultFlag.EXIT_DENY_MESSAGE, LocationUtils.serializeLocation(loc, false, true));
            player.sendMessage("§aVocê setou a sua loja. §7(/loja "+ player.getName()+ "§7)");
            return;
        }
        if (arg.equalsIgnoreCase("remover")) {
            Player user = (Player)player;
            ProtectedRegion loja = this.getLoja(user);
            if (loja == null || !user.hasPermission("vip")) {
            	player.sendMessage("§cVocê não tem loja setada!");
                return;
            }
            loja.setFlag((Flag)DefaultFlag.EXIT_DENY_MESSAGE, null);
            player.sendMessage("§cVocê removeu a sua loja.");
            return;
        }
        if (arg.equalsIgnoreCase("anunciar")) {
            if (args.length < 2) {
            	player.sendMessage("§cUtilize /loja anunciar <texto>.");
                return;
            }
            String text = ListUtils.compile(" ", Arrays.asList(args), (int)1);
            Player user = (Player)player;
            if (!user.hasPermission("vip")) {
            	sender.sendMessage("§cVocê precisa do grupo VIP ou superior para executar este comando.");
                return;
            }
            if (!Cooldowns.hasEnded(player, "loja-anunciar")) {
            	player.sendMessage("§cVocê ainda não pode anúnciar sua loja. (Tempo restante: " + Cooldowns.getTimeLeft(player.getName(), "loja-anunciar") + " )");
                return;
            }
            boolean contains = false;
            int index = 0;
            for (Anuncio a : fila) {
                if (a.id == user.getName()) {
                    contains = true;
                    break;
                }
                ++index;
            }
            if (contains) {
            	player.sendMessage("§cVocê já está na fila de anúncios.");
            	player.sendMessage("§aSua posição na fila: #" + index);
                return;
            }
            ProtectedRegion loja = this.getLoja(user);
            if (loja == null) {
            	player.sendMessage("§cVocê não tem loja setada.");
                return;
            }
            if (text.length() < 15) {
            	player.sendMessage("§cSua mensagem deve conter pelo menos 15 caractéres.");
                return;
            }
            Cooldowns.init(player, "loja-anunciar", 5, TimeUnit.MINUTES);
            Anuncio anuncio = new Anuncio();
            anuncio.id = user.getName();
            anuncio.text = text;
            fila.add(anuncio);
            player.sendMessage("§aVocê entrou na fila de anúncios.");
            if (fila.size() > 1) {
            	player.sendMessage("§aSua posição na fila: #" + fila.size());
            }
            this.task();
            return;
        }
        Player targetUser = Bukkit.getPlayer(arg);
        if (targetUser == null) {
        	player.sendMessage("§cEsse jogador não existe.");
            return;
        }
        ProtectedRegion regionTp = this.getLoja(targetUser);
        if (regionTp == null || !targetUser.hasPermission("vip")) {
        	player.sendMessage("§cEsse jogador não tem uma loja setada.");
            return;
        }
        Location loc = LocationUtils.deserializeLocation((regionTp.getFlag(DefaultFlag.EXIT_DENY_MESSAGE)));
        player.teleport(loc);
    }

    @SuppressWarnings({ })
	private ProtectedRegion getLoja(Player targetUser) {
        List<ProtectedRegion> terrenos = Terreno.getTerrenos(targetUser.getUniqueId(), false);
        ProtectedRegion regionTp = null;
        if (targetUser.hasPermission("vip")) {
            for (ProtectedRegion t : terrenos) {
                if (t.getFlag(DefaultFlag.EXIT_DENY_MESSAGE) == null) continue;
                regionTp = t;
                break;
            }
        }
        return regionTp;
    }

    private void task() {
        if (running) {
            return;
        }
        running = true;
        APIScheduler.startTask(new APIScheduler.TaskRunnable(){

            @SuppressWarnings({ })
			public void run() {
                if (fila.isEmpty()) {
                    this.cancel();
                    running = false;
                    return;
                }
                Anuncio anuncio = (Anuncio)fila.remove(0);
                Player user = Bukkit.getPlayer(anuncio.id);
                ProtectedRegion region = LojaCommand.this.getLoja(user);
                String pvp = region.getFlag(DefaultFlag.PVP) == null || ((StateFlag.State)region.getFlag(DefaultFlag.PVP)).equals(StateFlag.State.ALLOW) ? ChatColor.RED + "(pvp on)" : ChatColor.GRAY + "(pvp off)";
                Bukkit.broadcastMessage("");
                Bukkit.broadcastMessage("    §eAnúncio de @"+ user.getName());
                Bukkit.broadcastMessage("");
                Bukkit.broadcastMessage("       " + anuncio.text+ " ");
                Bukkit.broadcastMessage("");
                Bukkit.broadcastMessage("   §6/loja " + user.getName() + " "+ pvp);
                Bukkit.broadcastMessage("");
                for (Player on : Bukkit.getOnlinePlayers()) {
                	on.playSound(on.getLocation(), Sound.LEVEL_UP, 2.5F, 0.1F);
                }
            }
        }, 20, APIScheduler.SchedulerUnit.SECOND);
    }

    private static class Anuncio {
        private String id;
        private String text;

        private Anuncio() {
        }
    }

}


