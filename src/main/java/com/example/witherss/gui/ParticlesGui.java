package com.example.witherss.gui;

import com.example.witherss.Witherss;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ParticlesGui {
    private final Witherss plugin;
    public ParticlesGui(Witherss plugin){ this.plugin = plugin; }

    public void open(Player p, int page){
        int size = 54;
        Inventory inv = Bukkit.createInventory(null, size, "Выбор Частиц — Стр " + page);
        Particle[] parts = Particle.values();
        int perPage = 45;
        int start = Math.max(0, (page-1))*perPage;
        int slot = 0;
        for (int idx = start; idx < Math.min(parts.length, start + perPage); idx++) {
            Particle part = parts[idx];
            ItemStack it = new ItemStack(Material.FIRE_CHARGE);
            ItemMeta m = it.getItemMeta();
            m.setDisplayName("§a" + part.name());
            m.setLore(java.util.Arrays.asList("§7ЛКМ — предпросмотр (закроет GUI)", "§7ПКМ — применить к выбранному эффекту"));
            it.setItemMeta(m);
            inv.setItem(slot++, it);
        }
        // navigation
        ItemStack prev = new ItemStack(Material.ARROW);
        ItemMeta pm = prev.getItemMeta();
        pm.setDisplayName("§b« Назад");
        prev.setItemMeta(pm);
        ItemStack next = new ItemStack(Material.ARROW);
        ItemMeta nm = next.getItemMeta();
        nm.setDisplayName("§bВперёд »");
        next.setItemMeta(nm);
        inv.setItem(45, prev);
        inv.setItem(53, next);
        p.openInventory(inv);
    }
}
