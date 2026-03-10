package me.mercy.starTemps;

import me.mercy.starTemps.Commands.Commands;
import me.mercy.starTemps.Function.OnPlayerJoinQuit;
import me.mercy.starTemps.Function.TemperatureUpdater;
import me.mercy.starTemps.Managing.TempValues;
import me.mercy.starTemps.Managing.Yml;
import me.mercy.starTemps.Placeholders.PAPIHook;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class StarTemps extends JavaPlugin {

    private static Plugin plugin;
    private static Yml config;
    private static Yml language;
    private static TempValues tempValues;

    private TemperatureUpdater updater;

    @Override
    public void onEnable() {
        plugin = this;

        saveDefaultConfig();
        config = new Yml("config.yml");
        language = new Yml("language.yml");

        tempValues = new TempValues();
        updater = new TemperatureUpdater(this, tempValues);
        updater.start();

        getServer().getPluginManager().registerEvents(
                new OnPlayerJoinQuit(tempValues), this
        );

        // Hook PlaceholderAPI
        PAPIHook.register();

        Objects.requireNonNull(getCommand("startemps")).setExecutor(new Commands());

        getLogger().info("StarTemps enabled!");
    }

    @Override
    public void onDisable() {
        updater.stop();
        tempValues.clear();
    }

    // Getter statici
    public static Yml getConfiguration() {
        return config;
    }
    public static Yml getLanguage() {return language;}

    public static Plugin getPlugin() {
        return plugin;
    }

    public static TempValues getTempValues() {
        return tempValues;
    }
}
