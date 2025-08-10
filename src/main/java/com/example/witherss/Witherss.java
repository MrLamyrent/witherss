package com.example.witherss;

import com.example.witherss.commands.WitherssCommand;
import com.example.witherss.gui.GUIListener;
import com.example.witherss.listeners.PlayerEffectManager;
import org.bukkit.plugin.java.JavaPlugin;

public class Witherss extends JavaPlugin {

    private static Witherss instance;
    private PlayerEffectManager manager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        manager = new PlayerEffectManager(this);
        getCommand("witherss").setExecutor(new WitherssCommand(this));
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        getServer().getPluginManager().registerEvents(manager, this);
        getLogger().info("Witherss 2.1 enabled");
    }

    @Override
    public void onDisable() {
        getLogger().info("Witherss 2.1 disabled");
    }

    public static Witherss getInstance() { return instance; }
    public PlayerEffectManager getManager() { return manager; }
}
