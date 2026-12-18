package com.bbinverse.legendary;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public final class WeaponCommand implements CommandExecutor, TabCompleter {
    private final BBINVERSEWeapons plugin;
    public WeaponCommand(BBINVERSEWeapons plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(Color.text("&d&lBBINVERSE LEGENDARY WEAPONS"));
            sender.sendMessage(Color.text("&f/bwinv weapons &7- Danh sách vũ khí"));
            sender.sendMessage(Color.text("&f/bwinv give <player> <id> &7- Cấp vũ khí"));
            sender.sendMessage(Color.text("&f/bwinv awaken &7- Thức tỉnh"));
            sender.sendMessage(Color.text("&f/bwinv transform &7- Biến hình"));
            sender.sendMessage(Color.text("&f/bwinv ultimate &7- Ultimate"));
            sender.sendMessage(Color.text("&f/bwinv mastery &7- Xem mastery"));
            sender.sendMessage(Color.text("&f/bwinv reload &7- Tải lại cấu hình"));
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("bwinv.admin")) return noPerm(sender);
            plugin.reloadAll();
            sender.sendMessage(Color.text("&aĐã tải lại BBINVERSE Legendary Weapons."));
            return true;
        }
        if (args[0].equalsIgnoreCase("weapons")) {
            for (Weapon w : plugin.weapons().all())
                sender.sendMessage(Color.text("&7- &f" + w.id() + " &8| " + w.name() + " &8| &e" + w.rarity()));
            return true;
        }
        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("bwinv.admin")) return noPerm(sender);
            if (args.length < 3) return false;
            Player target = Bukkit.getPlayerExact(args[1]);
            Weapon weapon = plugin.weapons().get(args[2]);
            if (target == null || weapon == null) {
                sender.sendMessage(Color.text("&cKhông tìm thấy người chơi hoặc ID vũ khí."));
                return true;
            }
            ItemStack item = plugin.weapons().createItem(weapon);
            target.getInventory().addItem(item).values().forEach(drop -> target.getWorld().dropItemNaturally(target.getLocation(), drop));
            target.sendMessage(Color.text("&aBạn nhận được " + weapon.name()));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Lệnh này chỉ dành cho người chơi."); return true;
        }
        String id = plugin.weapons().getId(player.getInventory().getItemInMainHand());
        Weapon weapon = id == null ? null : plugin.weapons().get(id);
        if (weapon == null) {
            player.sendMessage(Color.text("&cHãy cầm một vũ khí BBINVERSE trên tay chính."));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "awaken" -> plugin.skills().awaken(player, weapon);
            case "transform" -> plugin.skills().transform(player, weapon);
            case "ultimate" -> plugin.skills().ultimate(player, weapon);
            case "mastery" -> player.sendMessage(Color.text("&dMastery: &f" + plugin.data().mastery(player.getUniqueId(), id) + "/500"));
            default -> player.sendMessage(Color.text("&cLệnh không hợp lệ. Dùng /bwinv help."));
        }
        return true;
    }

    private boolean noPerm(CommandSender sender) {
        sender.sendMessage(Color.text("&cBạn không có quyền."));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("help", "weapons", "give", "awaken", "transform", "ultimate", "mastery", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("give"))
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        if (args.length == 3 && args[0].equalsIgnoreCase("give"))
            return plugin.weapons().all().stream().map(Weapon::id).collect(Collectors.toList());
        return Collections.emptyList();
    }
}
