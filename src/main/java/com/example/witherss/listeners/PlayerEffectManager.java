package com.example.witherss.listeners;

import com.example.witherss.Witherss;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

public class PlayerEffectManager implements Listener {

    private final Witherss plugin;
    private final java.util.Map<UUID, CachedBlock> cache = new HashMap<>();
    private static final int CACHE_TICKS = 10;

    public PlayerEffectManager(Witherss plugin) {
        this.plugin = plugin;
        startTask();
    }

    private void startTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!plugin.getConfig().getBoolean("working", true)) return;
                for (Player player : Bukkit.getOnlinePlayers()) {
                    UUID id = player.getUniqueId();
                    CachedBlock cb = cache.get(id);
                    if (cb == null || cb.ticksSinceUpdate >= CACHE_TICKS) {
                        Block under = player.getLocation().clone().subtract(0,1,0).getBlock();
                        Block inside = player.getLocation().getBlock();
                        cb = new CachedBlock(under, inside, 0);
                        cache.put(id, cb);
                    } else cb.ticksSinceUpdate++;

                    // проверяем два блока: под игроком и внутри игрока
                    String[] blocksToCheck = new String[] { cb.blockUnder.getType().toString(), cb.blockInside.getType().toString() };
                    for (String blockName : blocksToCheck) {
                        List<?> rawList = plugin.getConfig().getList("blocks." + blockName);
                        if (rawList == null) continue;
                        for (Object o : rawList) {
                            if (!(o instanceof Map)) continue;
                            @SuppressWarnings("unchecked")
                            java.util.Map<String,Object> m = (java.util.Map<String,Object>)(Object)o;
                            String en = String.valueOf(((m.containsKey("effectName")) ? m.get("effectName") : (m.get("effect"))));
                            int duration = m.get("duration") == null ? -1 : Integer.parseInt(String.valueOf(m.get("duration")));
                            int amp = m.get("amplifier") == null ? 0 : Integer.parseInt(String.valueOf(m.get("amplifier")));
                            boolean onlyOnBlock = m.get("onlyOnBlock") == null ? false : Boolean.parseBoolean(String.valueOf(m.get("onlyOnBlock")));
                            String part = m.get("particle") == null ? plugin.getConfig().getString("default.particle") : String.valueOf(m.get("particle"));
                            String sound = m.get("sound") == null ? plugin.getConfig().getString("default.sound") : String.valueOf(m.get("sound"));
                            PotionEffectType type = PotionEffectType.getByName(en.toUpperCase());
                            if (type == null) continue;
                            // onlyOnBlock - apply only if standing on blockUnder (exact match)
                            if (onlyOnBlock && !blockName.equals(cb.blockUnder.getType().toString())) continue;
                            int durTicks = (duration == -1) ? Integer.MAX_VALUE : duration * 20;
                            if (onlyOnBlock) durTicks = 10;
                            player.addPotionEffect(new PotionEffect(type, durTicks, amp, true, false, true));

                            try {
                                if (part != null) player.getWorld().spawnParticle(org.bukkit.Particle.valueOf(part), player.getLocation().add(0,1,0), plugin.getConfig().getInt("default.particle_count",10));
                            } catch (Exception ignored) {}
                            try {
                                if (sound != null) player.playSound(player.getLocation(), org.bukkit.Sound.valueOf(sound), (float)plugin.getConfig().getDouble("default.sound_volume",0.5), (float)plugin.getConfig().getDouble("default.sound_pitch",1.0));
                            } catch (Exception ignored) {}
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    private static class CachedBlock {
        Block blockUnder;
        Block blockInside;
        int ticksSinceUpdate;
        CachedBlock(Block u, Block i, int t){ blockUnder=u; blockInside=i; ticksSinceUpdate=t; }
    }
}
