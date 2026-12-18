package com.bbinverse.legendary;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.*;

public final class SkillManager {
    private final BBINVERSEWeapons plugin;
    private final Map<UUID, Long> skillCooldowns = new HashMap<>();
    private final Map<UUID, Long> ultimateCooldowns = new HashMap<>();
    private final Map<UUID, Integer> selectedSkill = new HashMap<>();

    private static final Map<String, String[]> SKILL_NAMES = Map.ofEntries(
        Map.entry("ice_staff", new String[]{"Băng Thương", "Tuyết Ngục", "Bão Tuyết", "Băng Tinh Hộ Thể"}),
        Map.entry("flame_sword", new String[]{"Hỏa Long Trảm", "Liệt Diệm", "Hỏa Vũ", "Long Hỏa"}),
        Map.entry("thunder_blades", new String[]{"Lôi Tốc", "Song Lôi Trảm", "Lôi Vực", "Thiên Lôi"}),
        Map.entry("ocean_trident", new String[]{"Thủy Long", "Hải Triều", "Thủy Ngục", "Hải Khiên"}),
        Map.entry("divine_sword", new String[]{"Thiên Lôi Trảm", "Phán Quyết", "Thánh Quang", "Thiên Phạt"}),
        Map.entry("holy_blade", new String[]{"Quang Trảm", "Thiên Sứ", "Thánh Vực", "Quang Thuẫn"}),
        Map.entry("sun_moon_bow", new String[]{"Nhật Tiễn", "Nguyệt Tiễn", "Song Quang", "Nguyệt Thực"}),
        Map.entry("immortal_spear", new String[]{"Thần Kích", "Chiến Vực", "Chấn Địa", "Bất Diệt Giáp"}),
        Map.entry("death_scythe", new String[]{"Hồn Trảm", "U Minh", "Linh Ảnh", "Tử Ấn"}),
        Map.entry("blood_moon", new String[]{"Huyết Trảm", "Nguyệt Ảnh", "Huyết Vực", "Hồng Nguyệt"}),
        Map.entry("void_staff", new String[]{"Hố Đen", "Không Gian", "Hư Vô", "Phân Rã"}),
        Map.entry("black_dragon", new String[]{"Ma Long Trảm", "Hắc Long", "Ma Hóa", "Long Khiếu"}),
        Map.entry("shadow_daggers", new String[]{"Ảnh Bộ", "Song Ảnh Trảm", "Hắc Vụ", "Ảnh Phân Thân"}),
        Map.entry("world_destroyer", new String[]{"Địa Chấn", "Phá Giới", "Hủy Diệt", "Ma Vực"}),
        Map.entry("sky_dragon", new String[]{"Thiên Long Kích", "Phong Vân", "Long Quyển", "Thiên Không Vực"}),
        Map.entry("time_staff", new String[]{"Thời Gian", "Không Gian", "Dịch Chuyển", "Thời Không Kết Giới"}),
        Map.entry("soul_sword", new String[]{"Linh Trảm", "Hồn Ấn", "Linh Thể", "Hồn Vệ"}),
        Map.entry("divine_cannon", new String[]{"Tích Năng", "Quang Pháo", "Xung Kích", "Thiên Không Pháo"}),
        Map.entry("dual_god_axes", new String[]{"Song Kích", "Thần Chấn", "Chiến Thần", "Song Thần Hợp Nhất"}),
        Map.entry("genesis_blade", new String[]{"Khởi Nguyên Trảm", "Sáng Thế", "Tinh Hà", "Vạn Vật Quy Nhất"})
    );

    public SkillManager(BBINVERSEWeapons plugin) { this.plugin = plugin; }

    public void nextSkill(Player player) {
        int next = (selectedSkill.getOrDefault(player.getUniqueId(), 0) + 1) % 4;
        selectedSkill.put(player.getUniqueId(), next);
        player.sendMessage(Color.text("&dBBINVERSE &8» &fĐã chọn kỹ năng " + (next + 1) + "/4: &b" + skillName(
                plugin.weapons().getId(player.getInventory().getItemInMainHand()), next)));
    }

    public void useSkill(Player player, Weapon weapon) {
        long now = System.currentTimeMillis();
        long until = skillCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now < until) {
            player.sendMessage(Color.text("&cKỹ năng đang hồi: " + ((until - now + 999) / 1000) + " giây."));
            return;
        }
        skillCooldowns.put(player.getUniqueId(), now + plugin.getConfig().getInt("cooldowns.skill-seconds", 8) * 1000L);
        plugin.data().addMastery(player.getUniqueId(), weapon.id(), plugin.getConfig().getInt("mastery.xp-per-skill", 8));
        cast(player, weapon, selectedSkill.getOrDefault(player.getUniqueId(), 0), false);
    }

    public void ultimate(Player player, Weapon weapon) {
        int required = plugin.getConfig().getInt("mastery.ultimate-level", 400);
        if (plugin.data().mastery(player.getUniqueId(), weapon.id()) < required) {
            player.sendMessage(Color.text("&cCần Mastery cấp " + required + " để dùng Ultimate."));
            return;
        }
        long now = System.currentTimeMillis();
        long until = ultimateCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now < until) {
            player.sendMessage(Color.text("&cUltimate đang hồi: " + ((until - now + 999) / 1000) + " giây."));
            return;
        }
        ultimateCooldowns.put(player.getUniqueId(), now + plugin.getConfig().getInt("cooldowns.ultimate-seconds", 100) * 1000L);
        cast(player, weapon, 4, true);
    }

    public void awaken(Player player, Weapon weapon) {
        int required = plugin.getConfig().getInt("mastery.awaken-level", 250);
        if (plugin.data().mastery(player.getUniqueId(), weapon.id()) < required) {
            player.sendMessage(Color.text("&cCần Mastery cấp " + required + " để thức tỉnh."));
            return;
        }
        if (plugin.data().awakened(player.getUniqueId(), weapon.id())) {
            player.sendMessage(Color.text("&eVũ khí này đã thức tỉnh."));
            return;
        }
        plugin.data().setAwakened(player.getUniqueId(), weapon.id(), true);
        Location loc = player.getLocation().add(0, 1, 0);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 70, 1.1, 1.2, 1.1, 0.15);
        player.getWorld().spawnParticle(Particle.END_ROD, loc, 35, .8, 1, .8, .05);
        player.getWorld().playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, .8f);
        player.sendTitle(Color.text("&d&lTHỨC TỈNH"), Color.text("&f" + weapon.name()), 10, 45, 15);
        player.sendMessage(Color.text("&d&lTHỨC TỈNH THÀNH CÔNG! &f" + weapon.name()));
    }

    public void transform(Player player, Weapon weapon) {
        if (!plugin.data().awakened(player.getUniqueId(), weapon.id())) {
            player.sendMessage(Color.text("&cHãy thức tỉnh vũ khí trước."));
            return;
        }
        long duration = plugin.getConfig().getLong("cooldowns.transform-seconds", 20) * 1000L;
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, (int)(duration / 50), 0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, (int)(duration / 50), 0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, (int)(duration / 50), 0));
        Location loc = player.getLocation().add(0, 1, 0);
        player.getWorld().spawnParticle(Particle.REVERSE_PORTAL, loc, 55, 1, 1, 1, .08);
        player.getWorld().spawnParticle(Particle.END_ROD, loc, 25, .6, 1, .6, .04);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, .8f, 1.3f);
        player.sendTitle(Color.text("&5&lAWAKENED FORM"), Color.text("&d" + weapon.name()), 5, 35, 10);
        player.sendMessage(Color.text("&d&lBIẾN HÌNH! &fHiệu lực " + (duration / 1000) + " giây."));
    }

    private String skillName(String id, int index) {
        String[] names = SKILL_NAMES.get(id);
        return names == null ? "Kỹ năng " + (index + 1) : names[index];
    }

    private Particle particleFor(String element) {
        return switch (element.toUpperCase(Locale.ROOT)) {
            case "ICE" -> Particle.SNOWFLAKE;
            case "FIRE", "BLOOD" -> Particle.FLAME;
            case "LIGHTNING", "ENERGY" -> Particle.ELECTRIC_SPARK;
            case "WATER" -> Particle.SPLASH;
            case "HOLY", "DIVINE", "CELESTIAL", "GENESIS" -> Particle.END_ROD;
            case "SHADOW", "VOID" -> Particle.REVERSE_PORTAL;
            case "TIME" -> Particle.ENCHANT;
            case "SOUL" -> Particle.SOUL;
            case "WIND" -> Particle.CLOUD;
            default -> Particle.CRIT;
        };
    }

    private void cast(Player player, Weapon weapon, int skill, boolean ultimate) {
        World world = player.getWorld();
        Location origin = player.getLocation().add(0, 1, 0);
        Vector direction = player.getLocation().getDirection().normalize();
        Location center = origin.clone().add(direction.clone().multiply(ultimate ? 4 : 2.5));
        Particle particle = particleFor(weapon.element());
        int particleCap = plugin.getConfig().getInt("combat.max-particles-per-skill", 45);
        int count = Math.min(particleCap, ultimate ? 90 : 35);
        double radius = ultimate ? 5.0 : (skill == 1 ? 3.0 : 4.0);

        // Different visual patterns for the four skills; all effects are server-side particles.
        switch (skill) {
            case 0 -> line(world, origin, direction, particle, ultimate ? 18 : 10);
            case 1 -> ring(world, center, particle, ultimate ? 48 : 28, ultimate ? 4.0 : 2.5);
            case 2 -> spiral(world, center, particle, ultimate ? 55 : 32);
            case 3 -> {
                ring(world, origin, Particle.END_ROD, 28, 2.0);
                world.spawnParticle(particle, origin, count, 1.0, 1.0, 1.0, .12);
            }
            default -> {
                ring(world, center, particle, 64, 5.0);
                spiral(world, center, particle, 60);
            }
        }
        world.playSound(center, ultimate ? Sound.ENTITY_LIGHTNING_BOLT_THUNDER : Sound.ENTITY_PLAYER_ATTACK_SWEEP,
                .8f, ultimate ? .65f : 1.15f);

        double base = weapon.damage() * (ultimate ? 3.0 : 1.0 + skill * .22);
        int maxTargets = plugin.getConfig().getInt("combat.max-skill-targets", 8);
        int hit = 0;
        for (Entity entity : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity target) || target.equals(player) || target instanceof ArmorStand) continue;
            if (target instanceof Player victim && (victim.getGameMode() == GameMode.SPECTATOR ||
                    victim.equals(player) || !player.canSee(victim))) continue;
            double multiplier = target instanceof Player
                    ? plugin.getConfig().getDouble("combat.player-damage-multiplier", .65)
                    : plugin.getConfig().getDouble("combat.mob-damage-multiplier", 1.0);
            if (!(target instanceof Player) && target.getScoreboardTags().contains("bwinv_boss"))
                multiplier *= plugin.getConfig().getDouble("combat.boss-damage-multiplier", .90);
            target.damage(base * multiplier, player);

            String element = weapon.element().toUpperCase(Locale.ROOT);
            if (element.equals("ICE")) target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 35, 0));
            if (element.equals("FIRE")) target.setFireTicks(Math.max(target.getFireTicks(), 40));
            if (element.equals("LIGHTNING")) target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 30, 0));
            if (element.equals("WATER")) target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 25, 0));
            hit++;
            if (hit >= maxTargets) break;
        }
        player.sendMessage(Color.text(ultimate
                ? "&6&lULTIMATE! &f" + weapon.name()
                : "&d" + skillName(weapon.id(), skill) + " &8» &f" + weapon.name()));
    }

    private void line(World world, Location start, Vector direction, Particle particle, int steps) {
        for (int i = 1; i <= steps; i++) {
            Location point = start.clone().add(direction.clone().multiply(i * .55));
            world.spawnParticle(particle, point, 3, .12, .12, .12, .01);
        }
    }

    private void ring(World world, Location center, Particle particle, int points, double radius) {
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2 * i) / points;
            Location point = center.clone().add(Math.cos(angle) * radius, .15, Math.sin(angle) * radius);
            world.spawnParticle(particle, point, 2, .04, .08, .04, .01);
        }
    }

    private void spiral(World world, Location center, Particle particle, int points) {
        for (int i = 0; i < points; i++) {
            double angle = i * .28;
            double radius = .25 + i * .035;
            Location point = center.clone().add(Math.cos(angle) * radius, (i % 12) * .12, Math.sin(angle) * radius);
            world.spawnParticle(particle, point, 2, .03, .04, .03, .01);
        }
    }

    public void addHitMastery(Player player, Weapon weapon) {
        plugin.data().addMastery(player.getUniqueId(), weapon.id(),
                plugin.getConfig().getInt("mastery.xp-per-hit", 2));
    }
}
