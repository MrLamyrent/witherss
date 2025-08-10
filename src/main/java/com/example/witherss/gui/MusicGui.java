package com.example.witherss.gui;

import com.example.witherss.Witherss;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MusicGui {
    private final Witherss plugin;
    public MusicGui(Witherss plugin){ this.plugin = plugin; }
    public void open(Player p, int page){
        int size = 54;
        Inventory inv = Bukkit.createInventory(null, size, "Выбор Звуков — Стр " + page);
        Sound[] sounds = Sound.values();
        int perPage = 45;
        int start = Math.max(0, (page-1))*perPage;
        int slot = 0;
        for (int idx = start; idx < Math.min(sounds.length, start + perPage); idx++) {
            Sound s = sounds[idx];
            ItemStack it = new ItemStack(Material.NOTE_BLOCK);
            ItemMeta m = it.getItemMeta();
            m.setDisplayName("§a" + s.name());
            m.setLore(java.util.Arrays.asList("§7ЛКМ — прослушать (только вам)", "§7ПКМ — применить к выбранному эффекту"));
            it.setItemMeta(m);
            inv.setItem(slot++, it);
        }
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
