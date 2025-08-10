package com.example.witherss.gui;

import com.example.witherss.Witherss;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

public class EffectsGui {

    private final Witherss plugin;

    public EffectsGui(Witherss plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int page) {
        int size = 54;
        Inventory inv = Bukkit.createInventory(null, size, "Witherss Эффекты — Стр " + page);
        int slot = 0;
        if (plugin.getConfig().isConfigurationSection("blocks")) {
            for (String block : plugin.getConfig().getConfigurationSection("blocks").getKeys(false)) {
                List<?> list = plugin.getConfig().getList("blocks." + block);
                if (list == null) continue;
                for (Object o : list) {
                    if (!(o instanceof Map)) continue;
                    Map map = (Map)o;
                    String effect = String.valueOf(((map.containsKey("effectName")) ? map.get("effectName") : (map.get("effect"))));
                    ItemStack it = new ItemStack(Material.POTION);
                    ItemMeta m = it.getItemMeta();
                    m.setDisplayName("§a" + block + " -> " + effect);
                    m.setLore(java.util.Arrays.asList("§7ЛКМ — редактировать частицы", "§7ПКМ — редактировать звуки"));
                    it.setItemMeta(m);
                    if (slot < size - 9) inv.setItem(slot++, it);
                }
            }
        }
        // unified settings button
        ItemStack settings = new ItemStack(Material.COMPARATOR);
        ItemMeta sm = settings.getItemMeta();
        sm.setDisplayName("§bНастройки (ЛКМ — Частицы, ПКМ — Звуки)"); 
        sm.setLore(java.util.Arrays.asList("§7Откроет меню частиц или звуков для выбранного эффекта"));
        settings.setItemMeta(sm);
        inv.setItem(size - 5, settings);

        player.openInventory(inv);
    }
}
