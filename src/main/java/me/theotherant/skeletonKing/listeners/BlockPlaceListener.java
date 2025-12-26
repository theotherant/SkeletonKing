package me.theotherant.skeletonKing.listeners;

import me.theotherant.skeletonKing.SkeletonKing;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;

public class BlockPlaceListener implements Listener {

    private final SkeletonKing plugin;

    public BlockPlaceListener(SkeletonKing plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.getBlockPlaced().getType() == Material.SKELETON_SKULL) {
            Location headLoc = event.getBlockPlaced().getLocation();
            Location base1 = headLoc.clone().subtract(0, 1, 0);
            Location base2 = headLoc.clone().subtract(0, 2, 0);

            if (base1.getBlock().getType() == Material.BONE_BLOCK &&
                    base2.getBlock().getType() == Material.BONE_BLOCK) {

                // Summon the Skeleton King
                Location spawnLoc = headLoc.clone().add(0.5, 0, 0.5);
                Stray skeletonKing = (Stray) headLoc.getWorld().spawnEntity(spawnLoc, EntityType.STRAY);
                Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
                Team skeletonTeam = scoreboard.getTeam("SkeletonKingTeam");
                if (skeletonTeam == null) {
                    skeletonTeam = scoreboard.registerNewTeam("SkeletonKingTeam");
                    skeletonTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
                    skeletonTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
                    skeletonTeam.setAllowFriendlyFire(false);
                }
                skeletonTeam.addEntry(skeletonKing.getUniqueId().toString());

                skeletonKing.setCustomName("§3Skeleton King");
                skeletonKing.setCustomNameVisible(true);
                skeletonKing.setPersistent(false);

                // Play wither spawn sound globally
                for (Player player : Bukkit.getOnlinePlayers()) {
                    player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, SoundCategory.MASTER, 1.0f, 1.0f);
                }

                // Other gear
                ItemStack chestplate = new ItemStack(Material.NETHERITE_CHESTPLATE);
                chestplate.addEnchantment(Enchantment.PROTECTION, 4);
                chestplate.addEnchantment(Enchantment.UNBREAKING, 3);

                ItemStack leggings = new ItemStack(Material.NETHERITE_LEGGINGS);
                leggings.addEnchantment(Enchantment.PROTECTION, 4);
                leggings.addEnchantment(Enchantment.UNBREAKING, 3);

                ItemStack boots = new ItemStack(Material.NETHERITE_BOOTS);
                boots.addEnchantment(Enchantment.PROTECTION, 4);
                boots.addEnchantment(Enchantment.UNBREAKING, 3);
                boots.addEnchantment(Enchantment.FROST_WALKER, 2);
                boots.addEnchantment(Enchantment.FEATHER_FALLING, 3);

                ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
                sword.addEnchantment(Enchantment.UNBREAKING, 3);
                sword.addEnchantment(Enchantment.SHARPNESS, 5);
                sword.addEnchantment(Enchantment.KNOCKBACK, 1);

                ItemStack cbow = new ItemStack(Material.CROSSBOW);
                cbow.addEnchantment(Enchantment.UNBREAKING, 3);

                // Equip the boss
                EntityEquipment equipment = skeletonKing.getEquipment();
                equipment.setHelmet(plugin.getHelmManager().getSkeletonKingHelmet());
                equipment.setChestplate(chestplate);
                equipment.setLeggings(leggings);
                equipment.setBoots(boots);
                equipment.setItemInMainHand(sword);
                equipment.setItemInOffHand(cbow);

                // Boost stats
                skeletonKing.getAttribute(Attribute.MAX_HEALTH).setBaseValue(150.0);
                skeletonKing.setHealth(150.0);
                skeletonKing.getAttribute(Attribute.ATTACK_DAMAGE).setBaseValue(5.0);
                skeletonKing.getAttribute(Attribute.FOLLOW_RANGE).setBaseValue(100.0); // Default is 35.0
                skeletonKing.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3));
                skeletonKing.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 100,1));

                // Prevent Skeleton King from staying in a boat or vehicle
                Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                    if (!skeletonKing.isValid()) return;
                    if (skeletonKing.getVehicle() != null) {
                        skeletonKing.leaveVehicle();
                    }
                }, 0L, 200L);

                // Boss bar
                BossBar bossBar = Bukkit.createBossBar("§3Skeleton King", BarColor.BLUE, BarStyle.SEGMENTED_10);
                bossBar.setProgress(1.0);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    bossBar.addPlayer(p);
                }

                // Update bar
                Team finalSkeletonTeam = skeletonTeam;
                Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                    if (!skeletonKing.isValid()) {
                        bossBar.removeAll();
                        return;
                    }
                    double progress = skeletonKing.getHealth() / skeletonKing.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
                    bossBar.setProgress(Math.max(0.0, Math.min(1.0, progress)));

                    // Summon reinforcements at half health
                    if (progress <= 0.5 && !skeletonKing.hasMetadata("Phase2")) {
                        skeletonKing.setMetadata("Phase2", new FixedMetadataValue(plugin, true));

                        for (int i = 0; i < 6; i++) {
                            Location guardSpawnLoc = skeletonKing.getLocation().add(Math.random() * 10 - 2, 3, Math.random() * 4 - 2);
                            Skeleton guard = (Skeleton) skeletonKing.getWorld().spawnEntity(guardSpawnLoc, EntityType.SKELETON);
                            finalSkeletonTeam.addEntry(guard.getUniqueId().toString());
                            guard.setCustomName("§7King's Guard");
                            guard.setCustomNameVisible(true);
                            guard.setPersistent(false);

                            // Equip guard with iron armor
                            EntityEquipment sguardequipment = guard.getEquipment();
                            sguardequipment.setHelmet(new ItemStack(Material.IRON_HELMET));
                            sguardequipment.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
                            sguardequipment.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
                            sguardequipment.setBoots(new ItemStack(Material.IRON_BOOTS));
                            sguardequipment.setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));

                            // Buff guards
                            guard.getAttribute(Attribute.MAX_HEALTH).setBaseValue(40.0);
                            guard.setHealth(40.0);
                            guard.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
                            guard.addPotionEffect(new PotionEffect(PotionEffectType.INFESTED, Integer.MAX_VALUE,3));
                        }
                        // PHASE-2 ▶ Levitate the boss for 10 seconds
                        skeletonKing.addPotionEffect(
                                new PotionEffect(PotionEffectType.LEVITATION,100, 0,false, true)
                        );
                        // PHASE-2 ▶ Play a lightning‐thunder sound to nearby players
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            if (p.getLocation().distance(skeletonKing.getLocation()) <= 30) {
                                p.playSound(
                                        skeletonKing.getLocation(),
                                        Sound.ENTITY_LIGHTNING_BOLT_THUNDER,
                                        1.0f, 1.0f
                                );
                            }
                        }
                        // PHASE-2 ▶ Spawn particle aura around the boss
                        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                            if (!skeletonKing.isValid()
                                    || !skeletonKing.hasMetadata("Phase2")) return;
                            skeletonKing.getWorld().spawnParticle(
                                    Particle.WARPED_SPORE,
                                    skeletonKing.getLocation().add(0, 1, 0),
                                    100, 1, 1, 1, 0.05
                            );
                        }, 0L, 10L);
                        // PHASE-2 ▶ Ground-slam every 15 seconds
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (!skeletonKing.isValid()
                                        || !skeletonKing.hasMetadata("Phase2")) {
                                    this.cancel();
                                    return;
                                }
                                // Slam sound & particles
                                skeletonKing.getWorld().playSound(
                                        skeletonKing.getLocation(),
                                        Sound.ENTITY_IRON_GOLEM_ATTACK,
                                        2f, 0.8f
                                );
                                skeletonKing.getWorld().spawnParticle(
                                        Particle.EXPLOSION,
                                        skeletonKing.getLocation(),
                                        50, 2, 0.1, 2, 0.1
                                );
                                // Knockback & damage nearby players
                                for (Player p : Bukkit.getOnlinePlayers()) {
                                    if (p.getLocation().distance(skeletonKing.getLocation()) <= 5) {
                                        Vector knock = p.getLocation().toVector()
                                                .subtract(skeletonKing.getLocation().toVector())
                                                .normalize().setY(0.5);
                                        p.setVelocity(knock.multiply(3));
                                        p.damage(4.0, skeletonKing);
                                    }
                                }
                            }
                        }.runTaskTimer(plugin, 0L, 15 * 20L);
                    }
                    // ───── LAST STAND PHASE ─────
                    if (progress <= 0.25 && !skeletonKing.hasMetadata("LastStand")) {          // LAST-STAND ▶
                        skeletonKing.setMetadata("LastStand", new FixedMetadataValue(plugin, true));

                        // LAST-STAND ▶ lightning sound to nearby players
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            if (p.getLocation().distance(skeletonKing.getLocation()) <= 30) {
                                p.playSound(skeletonKing.getLocation(),
                                        Sound.ENTITY_LIGHTNING_BOLT_THUNDER,
                                        3.0f, 1.0f);
                            }
                        }

                        // LAST-STAND ▶ levitate the boss for 5 seconds
                        skeletonKing.addPotionEffect(
                                new PotionEffect(PotionEffectType.LEVITATION, 100, 0, false, true)
                        );

                        // LAST-STAND ▶ summon 6 King's Archers
                        for (int i = 0; i < 6; i++) {
                            Location spawnLoc3 = skeletonKing.getLocation()
                                    .add(Math.random() * 4 - 2, 0, Math.random() * 4 - 2);
                            Skeleton guard = (Skeleton) skeletonKing.getWorld()
                                    .spawnEntity(spawnLoc3, EntityType.SKELETON);
                            guard.setCustomName("§7King's Archer");
                            guard.setCustomNameVisible(true);
                            guard.setPersistent(false);
                            finalSkeletonTeam.addEntry(guard.getUniqueId().toString());

                            EntityEquipment eq = guard.getEquipment();
                            eq.setHelmet(new ItemStack(Material.IRON_HELMET));
                            eq.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
                            eq.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
                            eq.setBoots(new ItemStack(Material.IRON_BOOTS));
                            ItemStack bow = new ItemStack(Material.BOW);
                            eq.setItemInMainHand(bow);

                            // Optional: buff guards a little
                            guard.getAttribute(Attribute.MAX_HEALTH).setBaseValue(40.0);
                            guard.setHealth(40.0);
                            guard.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
                            guard.addPotionEffect(new PotionEffect(PotionEffectType.INFESTED, Integer.MAX_VALUE, 3));
                        }
                    }
                }, 0L, 10L);

                // ⚡ Lightning Arrow Attack
                Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                    if (!skeletonKing.isValid()) return;

                    Player target = null;
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        double distance = p.getLocation().distance(skeletonKing.getLocation());
                        if (distance <= 30) {
                            target = p;
                            break;
                            //make list of players in range, pick one randomly?
                        }
                    }

                    if (target != null) {
                        Location shootFrom = skeletonKing.getEyeLocation();
                        Vector direction = target.getEyeLocation().toVector().subtract(shootFrom.toVector()).normalize();

                        Arrow arrow = skeletonKing.launchProjectile(Arrow.class);
                        arrow.setVelocity(direction.multiply(3));
                        arrow.setShooter(skeletonKing);
                        arrow.setCritical(true);
                        arrow.setCustomName("Lightning Arrow");
                        arrow.setMetadata("LightningArrow", new FixedMetadataValue(plugin, true));
                    }
                }, 100L, 500L); // Every 25 seconds (500 ticks)

                // Clear summoning structure
                headLoc.getBlock().setType(Material.AIR);
                base1.getBlock().setType(Material.AIR);
                base2.getBlock().setType(Material.AIR);
            }
        }
    }
}
