package com.example.witherss.gui;

import com.example.witherss.Witherss;
import org.bukkit.ChatColor;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GUIListener implements Listener {

    private final Witherss plugin;
    private final ParticlesGui particlesGui;
    private final MusicGui musicGui;
    // player -> context (blockName, index)
    private final Map<UUID, EditContext> editingContext = new HashMap<>();

    public GUIListener(Witherss plugin) {
        this.plugin = plugin;
        this.particlesGui = new ParticlesGui(plugin);
        this.musicGui = new MusicGui(plugin);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        String title = e.getView().getTitle();
        if (title == null) return;

        // Particles menu
        if (title.startsWith("Выбор Частиц")) {
            e.setCancelled(true);
            if (e.getCurrentItem() == null || !e.getCurrentItem().hasItemMeta()) return;
            String name = ChatColor.stripColor(e.getCurrentItem().getItemMeta().getDisplayName());
            if (name.equals("« Назад") || name.equals("Вперёд »")) {
                int page = parsePage(title);
                if (name.equals("« Назад")) page = Math.max(1, page - 1);
                else page = page + 1;
                particlesGui.open(p, page);
                return;
            }
            ClickType click = e.getClick();
            try {
                Particle part = Particle.valueOf(name);
                if (click == ClickType.LEFT) {
                    // preview: close GUI and spawn particle (visible to nearby players)
                    p.closeInventory();
                    p.getWorld().spawnParticle(part, p.getLocation().add(0,1,0), plugin.getConfig().getInt("default.particle_count", 10),
                            plugin.getConfig().getDouble("default.particle_offset_x", 0.3),
                            plugin.getConfig().getDouble("default.particle_offset_y", 0.5),
                            plugin.getConfig().getDouble("default.particle_offset_z", 0.3),
                            plugin.getConfig().getDouble("default.particle_speed", 0.01));
                } else if (click == ClickType.RIGHT) {
                    // apply to context
                    EditContext ctx = editingContext.get(p.getUniqueId());
                    if (ctx == null) { p.sendMessage("§cНечего применять — откройте эффект в меню сначала."); return; }
                    List<Map<?,?>> list = plugin.getConfig().getMapList("blocks." + ctx.blockName);
                    if (ctx.index < 0 || ctx.index >= list.size()) { p.sendMessage("§cКонтекст устарел."); return; }
                    Map map = list.get(ctx.index);
                    map.put("particle", name);
                    list.set(ctx.index, map);
                    plugin.getConfig().set("blocks." + ctx.blockName, list);
                    plugin.saveConfig();
                    p.sendMessage("§aЧастицы " + name + " применены к " + ctx.blockName + " -> " + map.get("effectName"));
                    editingContext.remove(p.getUniqueId());
                    p.closeInventory();
                }
            } catch (IllegalArgumentException ex) {
                p.sendMessage("§cЧастицы не поддерживаются: " + name);
            }
            return;
        }

        // Music menu
        if (title.startsWith("Выбор Звуков")) {
            e.setCancelled(true);
            if (e.getCurrentItem() == null || !e.getCurrentItem().hasItemMeta()) return;
            String name = ChatColor.stripColor(e.getCurrentItem().getItemMeta().getDisplayName());
            if (name.equals("« Назад") || name.equals("Вперёд »")) {
                int page = parsePage(title);
                if (name.equals("« Назад")) page = Math.max(1, page - 1);
                else page = page + 1;
                musicGui.open(p, page);
                return;
            }
            ClickType click = e.getClick();
            try {
                Sound s = Sound.valueOf(name);
                if (click == ClickType.LEFT) {
                    // play sound only to player
                    p.closeInventory();
                    p.playSound(p.getLocation(), s, (float)plugin.getConfig().getDouble("default.sound_volume",0.5), (float)plugin.getConfig().getDouble("default.sound_pitch",1.0));
                } else if (click == ClickType.RIGHT) {
                    EditContext ctx = editingContext.get(p.getUniqueId());
                    if (ctx == null) { p.sendMessage("§cНечего применять — откройте эффект в меню сначала."); return; }
                    List<Map<?,?>> list = plugin.getConfig().getMapList("blocks." + ctx.blockName);
                    if (ctx.index < 0 || ctx.index >= list.size()) { p.sendMessage("§cКонтекст устарел."); return; }
                    Map map = list.get(ctx.index);
                    map.put("sound", name);
                    list.set(ctx.index, map);
                    plugin.getConfig().set("blocks." + ctx.blockName, list);
                    plugin.saveConfig();
                    p.sendMessage("§aЗвук " + name + " применён к " + ctx.blockName + " -> " + map.get("effectName"));
                    editingContext.remove(p.getUniqueId());
                    p.closeInventory();
                }
            } catch (IllegalArgumentException ex) {
                p.sendMessage("§cЗвук не поддерживается: " + name);
            }
            return;
        }

        // Main effects GUI
        if (title.startsWith("Witherss Эффекты")) {
            e.setCancelled(true);
            if (e.getCurrentItem() == null || !e.getCurrentItem().hasItemMeta()) return;
            String name = ChatColor.stripColor(e.getCurrentItem().getItemMeta().getDisplayName());
            ClickType click = e.getClick();

            // If clicked the unified settings button - show instruction
            if (name.equals("Настройки (ЛКМ — Частицы, ПКМ — Звуки)")) {
                p.sendMessage("§eИспользуйте ЛКМ/ПКМ по конкретному эффекту, чтобы открыть настройки частиц/звуков для него."); 
                return;
            }

            if (name.contains(" -> ")) {
                String[] parts = name.split(" -> ");
                if (parts.length != 2) return;
                String block = parts[0].trim();
                String effect = parts[1].trim();
                // find index
                List<Map<?,?>> list = plugin.getConfig().getMapList("blocks." + block);
                int idx = -1;
                for (int i = 0; i < list.size(); i++) {
                    Object en = list.get(i).get("effectName"); if (en == null) en = list.get(i).get("effect"); 
                    if (effect.equalsIgnoreCase(String.valueOf(en))) { idx = i; break; }
                }
                if (idx == -1) { p.sendMessage("§cНе удалось найти эффект в конфиге."); return; }
                // store context
                editingContext.put(p.getUniqueId(), new EditContext(block, idx));
                if (click == ClickType.LEFT) {
                    particlesGui.open(p, 1);
                } else if (click == ClickType.RIGHT) {
                    musicGui.open(p, 1);
                }
                return;
            }
        }
    }

    private int parsePage(String title) {
        try {
            String[] parts = title.split("Стр");
            if (parts.length >= 2) {
                String num = parts[1].trim();
                return Integer.parseInt(num);
            }
        } catch (Exception ignored) {}
        return 1;
    }

    private static class EditContext {
        public final String blockName;
        public final int index;
        public EditContext(String blockName, int index) { this.blockName = blockName; this.index = index; }
    }
}
