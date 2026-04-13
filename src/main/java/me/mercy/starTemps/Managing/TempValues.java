package me.mercy.starTemps.Managing;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TempValues {

    private final Map<UUID, Temperature> temps = new HashMap<>();
    private final Map<UUID, Integer> targets = new HashMap<>();

    public void add(UUID uuid, int temp) {
        temps.put(uuid, new Temperature());
        targets.put(uuid, temp);
    }

    public void remove(UUID uuid) {
        temps.remove(uuid);
        targets.remove(uuid);
    }

    public void setTemp(UUID uuid, int temp) {
        Temperature temperature = new Temperature(temp);
        temps.replace(uuid, temperature);
    }

    public Temperature getTemp(UUID uuid) {
        return temps.get(uuid);
    }

    public void setTarget(UUID uuid, int target) {
        targets.put(uuid, target);
    }

    public int getTarget(UUID uuid) {
        return targets.getOrDefault(uuid, 15);
    }

    public Map<UUID, Temperature> getAllTemps() {
        return temps;
    }

    public void clear() {
        temps.clear();
        targets.clear();
    }
}
