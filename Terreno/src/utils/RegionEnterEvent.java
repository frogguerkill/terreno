package utils;

import com.sk89q.worldguard.protection.regions.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;

public class RegionEnterEvent extends Event
{
    private ProtectedRegion from;
    private ProtectedRegion to;
    private Player player;
    private static HandlerList handlers;
    
    public RegionEnterEvent(ProtectedRegion from, ProtectedRegion to, Player player) {
        this.from = from;
        this.to = to;
        this.player = player;
    }
    
    public HandlerList getHandlers() {
        return RegionEnterEvent.handlers;
    }
    
    public static HandlerList getHandlerList() {
        return RegionEnterEvent.handlers;
    }
    
    public ProtectedRegion getFrom() {
        return this.from;
    }
    
    public ProtectedRegion getTo() {
        return this.to;
    }
    
    public Player getPlayer() {
        return this.player;
    }
    
    static {
        handlers = new HandlerList();
    }
}

