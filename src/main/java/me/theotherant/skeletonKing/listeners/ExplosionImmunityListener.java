package me.theotherant.skeletonKing.listeners;

import org.bukkit.entity.Skeleton;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

public class ExplosionImmunityListener implements Listener {

    @EventHandler
    public void onBossExplosionDamage(EntityDamageEvent event) {
        DamageCause cause = event.getCause();
        if (cause != DamageCause.BLOCK_EXPLOSION &&
                cause != DamageCause.ENTITY_EXPLOSION) {
            return;
        }

        if (!(event.getEntity() instanceof Skeleton)) return;
        Skeleton z = (Skeleton) event.getEntity();
        if (!z.isCustomNameVisible()) return;
        if (!"§3Skeleton King".equals(z.getCustomName())) return;

        event.setCancelled(true);
    }
}
