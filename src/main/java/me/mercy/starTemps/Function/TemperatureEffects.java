package me.mercy.starTemps.Function;

import me.mercy.starTemps.Managing.Yml;
import me.mercy.starTemps.StarTemps;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TemperatureEffects {

    private static Yml config = StarTemps.getConfiguration();

    public static void apply(Player player, int temp) {

        int maxTempEffect = config.getInt("Settings.MaxTempEffect", 30);
        int minTempEffect = config.getInt("Settings.MinTempEffect", 5);

        // pulizia effetti precedenti
        remove(player);

        // ❄️ FREDDO
        if (temp <= minTempEffect-10) {
            player.spawnParticle(Particle.SNOWFLAKE,player.getLocation(),3);
            player.damage(1.0);
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOWNESS, 120, 1, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.MINING_FATIGUE, 120, 0, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HUNGER, 120, 0, true, false));
        }
        else if (temp <= minTempEffect-5) {
            player.spawnParticle(Particle.SNOWFLAKE,player.getLocation(),3);
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOWNESS, 120, 1, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.MINING_FATIGUE, 120, 0, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HUNGER, 120, 0, true, false));
        }
        else if (temp <= minTempEffect) {
            player.spawnParticle(Particle.SNOWFLAKE,player.getLocation(),3);
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOWNESS, 120, 0, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HUNGER, 120, 0, true, false));
        }

        // 🔥 CALDO
        if (temp >= maxTempEffect+10) {
            player.spawnParticle(Particle.DRIPPING_WATER,player.getLocation(),6);
            player.damage(1.0);
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.WEAKNESS, 120, 0, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOWNESS, 120, 0, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HUNGER, 120, 0, true, false));
        }
        else if (temp >= maxTempEffect+5) {
            player.spawnParticle(Particle.DRIPPING_WATER,player.getLocation(),6);
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.WEAKNESS, 120, 0, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOWNESS, 120, 0, true, false));
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HUNGER, 120, 0, true, false));
        }
        else if (temp >= maxTempEffect) {
            player.spawnParticle(Particle.DRIPPING_WATER,player.getLocation(),6);
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HUNGER, 120, 0, true, false));
        }
    }

    private static void remove(Player player) {
        player.removePotionEffect(PotionEffectType.SLOWNESS);
        player.removePotionEffect(PotionEffectType.MINING_FATIGUE);
        player.removePotionEffect(PotionEffectType.WEAKNESS);
        player.removePotionEffect(PotionEffectType.HUNGER);
    }
}
