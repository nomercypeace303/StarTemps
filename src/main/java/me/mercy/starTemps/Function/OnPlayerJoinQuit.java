package me.mercy.starTemps.Function;


import me.mercy.starTemps.Managing.TempValues;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class OnPlayerJoinQuit implements Listener {

    private final TempValues values;

    public OnPlayerJoinQuit(TempValues values) {
        this.values = values;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        values.add(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        values.remove(e.getPlayer().getUniqueId());
    }
}
