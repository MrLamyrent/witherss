package com.example.witherss.commands;

import com.example.witherss.Witherss;
import com.example.witherss.gui.EffectsGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

public class WitherssCommand implements CommandExecutor {

    private final Witherss plugin;

    public WitherssCommand(Witherss plugin) { this.plugin = plugin; }

    @SuppressWarnings("unchecked")
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender,1);
            return true;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "help":
                int page = 1;
                if (args.length >= 2) {
                    try { page = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
                }
                sendHelp(sender, page);
                return true;
            case "block": {
                if (args.length < 2) {
                    sender.sendMessage("§cИспользование: /witherss block <add|remove|list|gui>"); return true;
                }
                String cmd = args[1].toLowerCase();
                if (cmd.equals("gui")) {
                    if (!(sender instanceof Player)) { sender.sendMessage("§cТолько игрок может открыть GUI."); return true; }
                    new EffectsGui(plugin).open((Player)sender, 1);
                    return true;
                }
                if (cmd.equals("list")) {
                    if (!plugin.getConfig().isConfigurationSection("blocks")) {
                        sender.sendMessage("§eСписок блоков пуст."); return true;
                    }
                    sender.sendMessage("§6Список блоков и эффектов:" );
                    for (String block : plugin.getConfig().getConfigurationSection("blocks").getKeys(false)) {
                        sender.sendMessage("§a" + block + ":");
                        List<?> listRaw = plugin.getConfig().getList("blocks." + block);
                        if (listRaw == null || listRaw.isEmpty()) { sender.sendMessage("  §7(нет эффектов)"); continue; }
                        for (Object o : listRaw) {
                            if (!(o instanceof Map)) continue;
                            Map<?,?> map = (Map<?,?>) o;
                            String en = String.valueOf(((map.containsKey("effectName")) ? map.get("effectName") : (map.get("effect"))));
                            Object dur = ((map.containsKey("duration")) ? map.get("duration") : (-1));
                            Object amp = ((map.containsKey("amplifier")) ? map.get("amplifier") : (0));
                            Object only = ((map.containsKey("onlyOnBlock")) ? map.get("onlyOnBlock") : (false));
                            Object part = ((map.containsKey("particle")) ? map.get("particle") : ("none"));
                            Object sound = ((map.containsKey("sound")) ? map.get("sound") : ("none"));
                            sender.sendMessage("  §7- " + en + " (dur: " + dur + "s, lvl: " + amp + ", onlyOnBlock: " + only + ", particle: " + part + ", sound: " + sound + ")");
                        }
                    }
                    return true;
                }
                
                if (cmd.equals("add")) {
                    if (args.length != 7) { sender.sendMessage("§cИспользование: /witherss block add <блок> <эффект> <длительность|infinite> <уровень> <true|false>"); return true; }
                    String block = args[2].toUpperCase();
                    String effect = args[3].toUpperCase();
                    int duration;
                    if (args[4].equalsIgnoreCase("infinite")) duration = -1;
                    else {
                        try { duration = Integer.parseInt(args[4]); } catch (NumberFormatException e) { sender.sendMessage("§cНеверная длительность!"); return true; }
                    }
                    int amplifier;
                    try { amplifier = Integer.parseInt(args[5]); } catch (NumberFormatException e) { sender.sendMessage("§cНеверный уровень!"); return true; }
                    boolean onlyOnBlock = Boolean.parseBoolean(args[6]);

                    // Получаем сырые данные из конфига и приводим каждую карту к Map<String,Object>
                    List<?> raw = plugin.getConfig().getList("blocks." + block);
                    java.util.List<java.util.Map<String,Object>> list = new java.util.ArrayList<>();
                    if (raw != null) {
                        for (Object o : raw) {
                            if (o instanceof java.util.Map) {
                                @SuppressWarnings("unchecked")
                                java.util.Map<String,Object> map = (java.util.Map<String,Object>)(Object)o;
                                list.add(map);
                            }
                        }
                    }

                    java.util.Map<String,Object> entry = new java.util.HashMap<>();
                    entry.put("effectName", effect);
                    entry.put("duration", duration);
                    entry.put("amplifier", amplifier);
                    entry.put("onlyOnBlock", onlyOnBlock);
                    entry.put("particle", null);
                    entry.put("sound", null);
                    list.add(entry);
                    plugin.getConfig().set("blocks." + block, list);
                    plugin.saveConfig();
                    sender.sendMessage("§aДобавлен эффект " + effect + " для блока " + block);
                    return true;
                }
                if (cmd.equals("remove")) {
                    if (args.length != 4) { sender.sendMessage("§cИспользование: /witherss block remove <блок> <эффект>"); return true; }
                    String block = args[2].toUpperCase();
                    String effect = args[3].toUpperCase();
                    List<?> raw = plugin.getConfig().getList("blocks." + block);
                    if (raw == null || raw.isEmpty()) { sender.sendMessage("§cНет эффектов для этого блока."); return true; }
                    java.util.List<java.util.Map<String,Object>> list = new java.util.ArrayList<>();
                    for (Object o : raw) {
                        if (!(o instanceof java.util.Map)) continue;
                        @SuppressWarnings("unchecked")
                        java.util.Map<String,Object> m = (java.util.Map<String,Object>)(Object)o;
                        list.add(m);
                    }
                    boolean removed = list.removeIf(m -> effect.equalsIgnoreCase(String.valueOf(m.get("effectName"))));
                    if (removed) {
                        if (list.isEmpty()) plugin.getConfig().set("blocks." + block, null);
                        else plugin.getConfig().set("blocks." + block, list);
                        plugin.saveConfig();
                        sender.sendMessage("§aЭффект " + effect + " удалён с блока " + block);
                    } else {
                        sender.sendMessage("§cЭффект не найден.");
                    }
                    return true;
                }
sender.sendMessage("§cНеизвестная подкоманда /witherss block " + cmd);
                return true;
            }
            default:
                sender.sendMessage("§cНеизвестная подкоманда. Используйте /witherss help");
                return true;
        }
    }

    private void sendHelp(org.bukkit.command.CommandSender sender, int page) {
        String[] pages = new String[] {
                "§6==== Witherss Help — Страница 1/2 ====" + "\n" +
                        "Команды:\n" +
                        "/witherss help [страница] - показать помощь\n" +
                        "/witherss block gui - открыть GUI с эффектами и настройками\n" +
                        "/witherss block add <блок> <эффект> <длительность|infinite> <уровень> <true|false> - добавить эффект\n" +
                        "/witherss block remove <блок> <эффект> - удалить эффект\n" +
                        "/witherss block list - показать все эффекты",

                "§6==== Witherss Help — Страница 2/2 ====" + "\n" +
                        "Параметры:\n" +
                        "блок - название блока (например, STONE)\n" +
                        "эффект - название эффекта (например, SPEED)\n" +
                        "длительность - в секундах, infinite = бесконечно\n" +
                        "уровень - уровень эффекта (0 = первый)\n" +
                        "true|false - onlyOnBlock: эффект только если игрок стоит на блоке\n" +
                        "В GUI: ЛКМ - предпросмотр (закроет GUI), ПКМ - применить к выбранному эффекту\n"
        };
        if (page < 1) page = 1;
        if (page > pages.length) page = pages.length;
        sender.sendMessage(pages[page-1]);
    }
}
