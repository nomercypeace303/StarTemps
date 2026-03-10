package me.mercy.starTemps.Function;

import me.mercy.starTemps.StarTemps;
import me.mercy.starTemps.Managing.Yml;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class TargetTemperatureCalculator {

    public static int calculate(Player player) {

        Yml config = StarTemps.getConfiguration();

        BiomeData biomeData = getBiomeData(player, config);
        int base = biomeData.baseTemperature;

        int modifier = 0;

        modifier += getWeatherModifier(player, config);
        modifier += getHeightModifier(player, config);
        modifier += getNearbyBlocksModifier(player, config);
        modifier += getDayNightExcursionModifier(player, biomeData);

        /* CALCOLO FINALE */
        int target = base + modifier;
        target = Math.max(
                config.getInt("Settings.MinTemp", -25),
                Math.min(config.getInt("Settings.MaxTemp", 60), target)
        );

        return target;
    }

    /* =========================
       BIOME DATA
       ========================= */
    private static BiomeData getBiomeData(Player player, Yml config) {

        Biome biome = player.getLocation().getBlock().getBiome();
        ConfigurationSection section =
                config.getSection("TempInfluencers.Biomes." + biome.toString());

        BiomeData data = new BiomeData();
        data.baseTemperature = 15;
        data.temperatureExcursion = 0;

        if (section != null) {
            data.baseTemperature = section.getInt("BaseTemperature", 15);
            data.temperatureExcursion = section.getDouble("TemperatureExcursion", 0);
        }

        return data;
    }

    /* =========================
       WEATHER
       ========================= */
    private static int getWeatherModifier(Player player, Yml config) {

        ConfigurationSection section =
                config.getSection("TempInfluencers.Weather");

        if (section == null) return 0;

        World world = player.getWorld();
        int modifier = 0;

        if (world.hasStorm())
            modifier += section.getInt("RAIN", 0);

        if (world.isThundering())
            modifier += section.getInt("THUNDER", 0);

        return modifier;
    }

    /* =========================
       HEIGHT
       ========================= */
    private static int getHeightModifier(Player player, Yml config) {

        ConfigurationSection section =
                config.getSection("TempInfluencers.Height");

        if (section == null) return 0;

        int y = player.getLocation().getBlockY();
        int bestDiff = 0;

        int closestBelow = Integer.MAX_VALUE;
        int closestAbove = Integer.MIN_VALUE;

        for (String key : section.getKeys(false)) {

            int level;
            try {
                level = Integer.parseInt(key);
            } catch (NumberFormatException ignored) {
                continue;
            }

            String condition = section.getString(key + ".condition");
            int diff = section.getInt(key + ".difference", 0);

            if ("below".equalsIgnoreCase(condition) && y < level && level < closestBelow) {
                closestBelow = level;
                bestDiff = diff;
            }

            if ("above".equalsIgnoreCase(condition) && y > level && level > closestAbove) {
                closestAbove = level;
                bestDiff = diff;
            }
        }

        return bestDiff;
    }

    /* =========================
       NEARBY BLOCKS
       ========================= */
    private static int getNearbyBlocksModifier(Player player, Yml config) {

        ConfigurationSection section =
                config.getSection("TempInfluencers.Blocks");

        if (section == null) return 0;

        int radius = config.getInt("Settings.BlockNearbyRadius", 2);
        int modifier = 0;

        Set<String> found = new HashSet<>();
        Location center = player.getLocation();
        Location check = center.clone();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {

                    check.set(
                            center.getX() + x,
                            center.getY() + y,
                            center.getZ() + z
                    );

                    Material mat = check.getBlock().getType();
                    String name = mat.name();

                    if (section.contains(name) && found.add(name)) {
                        modifier += section.getInt(name);
                    }
                }
            }
        }

        return modifier;
    }

    /* =========================
       DAY/NIGHT CURVE
       ========================= */
    private static int getDayNightExcursionModifier(Player player, BiomeData biomeData) {
        if (biomeData.temperatureExcursion <= 0) return 0;

        World world = player.getWorld();
        long time = world.getTime(); // 0 - 23999

        double base = biomeData.baseTemperature;
        // usare la magnitudine di base per evitare inversione del segno sui biomi con base negativo
        double amplitude = Math.abs(base) * biomeData.temperatureExcursion; // ampiezza dell'escursione (sempre positiva)
        double angle = 2 * Math.PI * time / 24000.0; // sin(6000)=1, sin(18000)=-1
        double sin = Math.sin(angle);

        // baseline = base - amplitude così che per sin=1 il target = base
        // modifier = target - base = amplitude * (sin - 1)
        double modifier = amplitude * (sin - 1.0);

        return (int) Math.round(modifier);
    }


    /* =========================
       BIOME DATA CLASS
       ========================= */
    private static class BiomeData {
        int baseTemperature;
        double temperatureExcursion;
    }
}
