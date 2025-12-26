package me.theotherant.skeletonKing.listeners;

import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;

public class ProjectileHitListener implements Listener {

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Arrow)) return;
        Arrow arrow = (Arrow) event.getEntity();

        if (!arrow.hasMetadata("LightningArrow")) return;

        Location strikeLoc = event.getHitEntity() != null
                ? event.getHitEntity().getLocation()
                : arrow.getLocation();

        strikeLoc.getWorld().strikeLightning(strikeLoc);
        strikeLoc.getWorld().createExplosion(strikeLoc, 2.0f, true, true);
        arrow.remove();
    }
}
