package me.theotherant.skeletonKing.listeners;

import me.theotherant.skeletonKing.SkeletonKing;
import me.theotherant.skeletonKing.managers.HelmManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Stray;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public class EntityDeathListener implements Listener {

    private final HelmManager helmManager = new HelmManager();

    public EntityDeathListener(SkeletonKing plugin) {
    }
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();

        if (entity instanceof Stray && entity.getCustomName() != null &&
                entity.getCustomName().equals("§3Skeleton King")) {

            event.getDrops().clear();
            event.getDrops().add(helmManager.getSkeletonKingHelmet());
            event.getDrops().add(new ItemStack(Material.TOTEM_OF_UNDYING));

            // Play achievement sound to nearby players
            Location deathLoc = entity.getLocation();
            Collection<Entity> nearby = deathLoc.getWorld()
                    .getNearbyEntities(deathLoc, 20, 20, 20);
            for (Entity e : nearby) {
                if (e instanceof Player) {
                    ((Player) e).playSound(
                            deathLoc,
                            Sound.UI_TOAST_CHALLENGE_COMPLETE,
                            SoundCategory.MASTER,
                            1.0f,
                            1.0f
                    );
                }
            }
        }
    }
}
