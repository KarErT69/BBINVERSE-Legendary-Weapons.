package com.bbinverse.legendary;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public final class WeaponManager {
    private final BBINVERSEWeapons plugin;
    private final NamespacedKey weaponKey;
    private final Map<String, Weapon> weapons = new LinkedHashMap<>();

    public WeaponManager(BBINVERSEWeapons plugin) {
        this.plugin = plugin;
        this.weaponKey = new NamespacedKey(plugin, "weapon_id");
        reload();
    }

    public void reload() {
        weapons.clear();
        ConfigurationSection section = plugin.getConfigFile("weapons.yml").getConfigurationSection("weapons");
        if (section == null) return;
        for (String id : section.getKeys(false)) {
            ConfigurationSection w = section.getConfigurationSection(id);
            if (w == null) continue;
            Material material = Material.matchMaterial(w.getString("material", "IRON_SWORD"));
            if (material == null || !material.isItem()) material = Material.IRON_SWORD;
            weapons.put(id, new Weapon(id, w.getString("name", id), material,
                    w.getDouble("damage", 8), w.getString("rarity", "LEGENDARY"),
                    w.getString("element", "ARCANE")));
        }
    }

    public Collection<Weapon> all() { return Collections.unmodifiableCollection(weapons.values()); }
    public Weapon get(String id) { return weapons.get(id.toLowerCase(Locale.ROOT)); }

    public ItemStack createItem(Weapon weapon) {
        ItemStack item = new ItemStack(weapon.material());
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(Color.text(weapon.name()));
        meta.setLore(List.of(
                Color.text("&8BBINVERSE LEGENDARY WEAPON"),
                Color.text("&7Độ hiếm: " + weapon.rarity()),
                Color.text("&7Nguyên tố: " + weapon.element()),
                Color.text("&cSát thương cơ sở: " + weapon.damage()),
                Color.text("&eChuột phải: sử dụng kỹ năng"),
                Color.text("&bShift + chuột phải: kỹ năng tiếp theo"),
                Color.text("&dThức tỉnh: /bwinv awaken"),
                Color.text("&6Ultimate: /bwinv ultimate")
        ));
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, weapon.id());
        item.setItemMeta(meta);
        return item;
    }

    public String getId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
    }
}
