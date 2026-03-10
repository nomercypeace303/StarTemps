package me.mercy.starTemps.Function;

import me.mercy.starTemps.Managing.TempValues;
import me.mercy.starTemps.Managing.Temperature;
import me.mercy.starTemps.Managing.Yml;
import me.mercy.starTemps.StarTemps;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TemperatureUpdater {

    private final StarTemps plugin;
    private final TempValues values;
    private final Yml config = StarTemps.getConfiguration();
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    private BukkitTask calcTask;
    private BukkitTask uiTask;

    public TemperatureUpdater(StarTemps plugin, TempValues values) {
        this.plugin = plugin;
        this.values = values;
    }

    public void start() {

        /* ============================
           CALCOLO TEMPERATURA
           ============================ */
        calcTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                UUID uuid = player.getUniqueId();
                Temperature temp = values.getTemp(uuid);
                if (temp == null) continue;

                int target = TargetTemperatureCalculator.calculate(player);
                values.setTarget(uuid, target);

                int current = temp.get();
                int diff = target - current;

                if (diff != 0) {
                    int step = Math.min(Math.abs(diff), ThreadLocalRandom.current().nextInt(1, 3));
                    if (diff > 0) temp.increase(step);
                    else temp.decrease(step);
                }

                temp.clamp(config.getInt("Settings.MinTemp", -25), config.getInt("Settings.MaxTemp", 60));

                // ⚠️ EFFETTI COLLATERALI
                TemperatureEffects.apply(player, temp.get());
            }
        }, 0L, config.getInt("Settings.TemperatureUpdate", 100));


        /* ============================
           UI / ACTIONBAR
           ============================ */
        if (config.getBoolean("Settings.DoActionBar", true)) {
            uiTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    UUID uuid = player.getUniqueId();
                    Temperature temp = values.getTemp(uuid);
                    if (temp == null) continue;

                    int current = temp.get();
                    int target = values.getTarget(uuid);

                    // freccia ↑ ↓ -
                    String arrow;
                    if (current < target) arrow = "↑";
                    else if (current > target) arrow = "↓";
                    else arrow = "-";

                    String color = getColorFromConfig(current);
                    String biome = player.getLocation().getBlock().getBiome().toString().replace("_", " ");

                    String format = config.getString("Settings.ActionBarFormat",
                            "<yellow>🌡</yellow> <{color}>{temp}°C</{color}> {arrow} | <aqua>{biome}</aqua> ({target}°C)");

                    format = format.replace("{temp}", String.valueOf(current))
                            .replace("{target}", String.valueOf(target))
                            .replace("{color}", color)
                            .replace("{arrow}", arrow)
                            .replace("{biome}", biome);

                    Component comp = miniMessage.deserialize(format);
                    player.sendActionBar(comp);
                }
            }, 0L, 40L);
        }
    }

    public void stop() {
        if (calcTask != null) calcTask.cancel();
        if (uiTask != null) uiTask.cancel();
    }

    /* ============================
       COLORI DINAMICI
       ============================ */
    private String getColorFromConfig(int temp) {
        ConfigurationSection section = config.getSection("Settings.TemperatureColors");
        if (section == null) return "#FFFFFF";

        String selected = "#FFFFFF";
        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            if (entry == null) continue;

            int threshold = entry.getInt("threshold", Integer.MIN_VALUE);
            String color = entry.getString("color", "#FFFFFF");

            if (temp >= threshold) selected = color;
        }
        return selected;
    }
}
