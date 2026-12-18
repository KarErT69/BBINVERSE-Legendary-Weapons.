package com.bbinverse.legendary;

import org.bukkit.Material;

public record Weapon(String id, String name, Material material, double damage, String rarity, String element) {}
