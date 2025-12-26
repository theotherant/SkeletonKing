package me.theotherant.skeletonKing;

import me.theotherant.skeletonKing.listeners.BlockPlaceListener;
import me.theotherant.skeletonKing.listeners.EntityDeathListener;
import me.theotherant.skeletonKing.listeners.ExplosionImmunityListener;
import me.theotherant.skeletonKing.listeners.ProjectileHitListener;
import me.theotherant.skeletonKing.managers.HelmManager;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class SkeletonKing extends JavaPlugin implements Listener {

    private final HelmManager helmManager = new HelmManager();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new BlockPlaceListener(this),this);
        getServer().getPluginManager().registerEvents(new EntityDeathListener(this),this);
        getServer().getPluginManager().registerEvents(new ProjectileHitListener(),this);
        getServer().getPluginManager().registerEvents(new ExplosionImmunityListener(), this);
        getLogger().info("Skeleton King Plugin Enabled!");
    }

    public HelmManager getHelmManager() {
        return helmManager;
    }
}