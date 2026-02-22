package terreno;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;

import lib.CommandManager;
import net.milkbowl.vault.economy.Economy;

public class Main extends JavaPlugin {
	
	
	private static Main INSTANCE;
    private static WorldGuardPlugin WORLDGUARD;
    public static Economy ECON;

    public void onEnable() {
        INSTANCE = this;
        
        CommandManager.register(new TerrenoCommand());
        CommandManager.register(new LojaCommand());
        
        Bukkit.getPluginManager().registerEvents(new TerrenoCommand(), this);
        
        initVault();
    }

    public void onDisable() {
    	
    }

    public static Main getInstance() {
        return INSTANCE;
    }

    public static WorldGuardPlugin getWorldGuard() {
        if (WORLDGUARD == null) {
            Plugin plugin = Bukkit.getServer().getPluginManager().getPlugin("WorldGuard");
            if (plugin == null || !(plugin instanceof WorldGuardPlugin)) {
                return null;
            }
            WORLDGUARD = (WorldGuardPlugin)plugin;
        }
        return WORLDGUARD;
    }
    
	private static void initVault() {
        RegisteredServiceProvider<Economy> eco = (RegisteredServiceProvider<Economy>)Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
        if (eco != null) {
        	Main.ECON = (Economy)eco.getProvider();
        }
    }
    
    public static Economy getEcon() {
        return Main.ECON;
    }
}

