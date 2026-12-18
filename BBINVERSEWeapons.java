package com.bbinverse.legendary;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public final class BBINVERSEWeapons extends JavaPlugin {
    private WeaponManager weapons;
    private SkillManager skills;
    private PlayerData data;
    private final Map<String, YamlConfiguration> yaml = new HashMap<>();

    @Override
    public void onEnable() {
        if (Runtime.version().feature() < 25) {
            getLogger().severe("Plugin yêu cầu Java 25 trở lên. Plugin sẽ tắt.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        saveDefaultConfig();
        saveResource("weapons.yml", false);
        weapons = new WeaponManager(this);
        data = new PlayerData(this);
        skills = new SkillManager(this);
        getServer().getPluginManager().registerEvents(new WeaponListener(this), this);
        WeaponCommand executor = new WeaponCommand(this);
        getCommand("bwinv").setExecutor(executor);
        getCommand("bwinv").setTabCompleter(executor);
        getLogger().info("BBINVERSE Legendary Weapons v1.0.0 đã bật. Vũ khí: " + weapons.all().size());
    }

    public void reloadAll() {
        reloadConfig();
        yaml.clear();
        weapons.reload();
    }

    public YamlConfiguration getConfigFile(String name) {
        return yaml.computeIfAbsent(name, key -> YamlConfiguration.loadConfiguration(new File(getDataFolder(), key)));
    }
    public WeaponManager weapons() { return weapons; }
    public SkillManager skills() { return skills; }
    public PlayerData data() { return data; }
}
