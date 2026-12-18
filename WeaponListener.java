package com.bbinverse.legendary;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class WeaponListener implements Listener {
    private final BBINVERSEWeapons plugin;
    public WeaponListener(BBINVERSEWeapons plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        String id = plugin.weapons().getId(player.getInventory().getItemInMainHand());
        if (id == null) return;
        Weapon weapon = plugin.weapons().get(id);
        if (weapon == null) return;
        event.setCancelled(true);
        if (player.isSneaking()) plugin.skills().nextSkill(player);
        else plugin.skills().useSkill(player, weapon);
    }

    @EventHandler
    public void onWeaponHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        ItemStack hand = player.getInventory().getItemInMainHand();
        String id = plugin.weapons().getId(hand);
        if (id == null) return;
        Weapon weapon = plugin.weapons().get(id);
        if (weapon == null) return;
        event.setDamage(weapon.damage());
        plugin.skills().addHitMastery(player, weapon);
    }
}
