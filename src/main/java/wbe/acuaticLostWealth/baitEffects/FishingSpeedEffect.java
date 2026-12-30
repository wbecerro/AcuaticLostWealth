package wbe.acuaticLostWealth.baitEffects;

import org.bukkit.entity.FishHook;

public class FishingSpeedEffect extends BaitEffect {

    public FishingSpeedEffect(double value, String lore) {
        super(value, lore);
    }

    public void activateEffect(FishHook hook) {
        int minWaitTime = (int) (hook.getMinWaitTime() * (1 - value));
        int maxWaitTime = (int) (hook.getMaxWaitTime() * (1 - value));
        int minLureTime = (int) (hook.getMinLureTime() * (1 - value));
        int maxLureTime = (int) (hook.getMaxLureTime() * (1 - value));

        hook.setMinWaitTime(minWaitTime);
        hook.setMaxWaitTime(maxWaitTime);
        hook.setMinLureTime(minLureTime);
        hook.setMaxLureTime(maxLureTime);
    }

    public String calculateLore() {
        return lore.replace("%value%", String.format("%.1f", value * 100));
    }
}
