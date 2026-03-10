package me.mercy.starTemps.Placeholders;

import me.mercy.starTemps.StarTemps;
import org.bukkit.Bukkit;

public class PAPIHook {

    public static void register() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new TempPlaceholder().register();
            StarTemps.getPlugin().getLogger().info("PlaceholderAPI hooked successfully!");
        } else {
            StarTemps.getPlugin().getLogger().info("PlaceholderAPI not found, skipping placeholders.");
        }
    }
}
