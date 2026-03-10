package me.mercy.starTemps.Placeholders;

import me.mercy.starTemps.Managing.TempValues;
import me.mercy.starTemps.Managing.Temperature;
import me.mercy.starTemps.StarTemps;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class TempPlaceholder extends PlaceholderExpansion {

    private final TempValues values;

    public TempPlaceholder() {
        // Prende TempValues dalla classe main
        this.values = StarTemps.getTempValues();
    }

    @Override
    public boolean persist() {
        return true; // rimane attivo anche dopo reload
    }

    @Override
    public @NotNull String getIdentifier() {
        return "startemps"; // placeholder %startemps_...%
    }

    @Override
    public @NotNull String getAuthor() {
        return "NoMercyPeace";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) return "";

        UUID uuid = player.getUniqueId();
        Temperature temp = values.getTemp(uuid);
        if (temp == null) return "";

        switch (identifier.toLowerCase()) {
            case "temp":
                return String.valueOf(temp.get());
            case "target":
                return String.valueOf(values.getTarget(uuid));
            case "arrow":
                int diff = values.getTarget(uuid) - temp.get();
                if (diff > 0) return "↑";
                if (diff < 0) return "↓";
                return "-";
            case "arrow_int":
                int diff1 = values.getTarget(uuid) - temp.get();
                if (diff1 > 0) return "1";
                if (diff1 < 0) return "2";
                return "0";
            default:
                return null;
        }
    }
}
