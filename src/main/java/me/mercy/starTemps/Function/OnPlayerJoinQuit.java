package me.mercy.starTemps.Function;


import me.mercy.starTemps.Managing.TempValues;
import me.mercy.starTemps.Managing.Yml;
import me.mercy.starTemps.StarTemps;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class OnPlayerJoinQuit implements Listener {

    private final TempValues values;
    private final Yml config = StarTemps.getConfiguration();

    public OnPlayerJoinQuit(TempValues values) {
        this.values = values;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        values.add(e.getPlayer().getUniqueId(),config.getInt("Setting.BaseTemp"));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        values.remove(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e){
        Player player = e.getPlayer();
        values.setTemp(player.getUniqueId(),config.getInt("Setting.BaseTemp"));
    }
}
