package com.bbinverse.legendary;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class PlayerData {
    private final BBINVERSEWeapons plugin;
    private final File folder;

    public PlayerData(BBINVERSEWeapons plugin) {
        this.plugin = plugin;
        folder = new File(plugin.getDataFolder(), "players");
        if (!folder.exists()) folder.mkdirs();
    }

    private YamlConfiguration file(UUID uuid) {
        return YamlConfiguration.loadConfiguration(new File(folder, uuid + ".yml"));
    }
    public int mastery(UUID uuid, String id) { return file(uuid).getInt("weapons." + id + ".mastery", 1); }
    public void addMastery(UUID uuid, String id, int amount) {
        YamlConfiguration y = file(uuid);
        String path = "weapons." + id + ".mastery";
        int max = plugin.getConfig().getInt("mastery.max-level", 500);
        y.set(path, Math.min(max, y.getInt(path, 1) + amount));
        save(uuid, y);
    }
    public boolean awakened(UUID uuid, String id) { return file(uuid).getBoolean("weapons." + id + ".awakened", false); }
    public void setAwakened(UUID uuid, String id, boolean value) {
        YamlConfiguration y = file(uuid); y.set("weapons." + id + ".awakened", value); save(uuid, y);
    }
    private void save(UUID uuid, YamlConfiguration y) {
        try { y.save(new File(folder, uuid + ".yml")); }
        catch (IOException ex) { plugin.getLogger().severe("Không thể lưu dữ liệu " + uuid + ": " + ex.getMessage()); }
    }
}
