package me.theotherant.skeletonKing.managers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class HelmManager {

    //FIELDS - Global class variables
    private ItemStack skeletonKingHelmet; // For dropping later

    //CONSTRUCTORS - How other classes will interact with this manager
    public HelmManager() {
        createHelm();
    }
    //METHODS - Functional uses
    public ItemStack getSkeletonKingHelmet() {
        return skeletonKingHelmet;
    }
    private void createHelm() {
        // HELMET with name, lore, and enchantments
        ItemStack helmet = new ItemStack(Material.GOLDEN_HELMET);
        ItemMeta helmetMeta = helmet.getItemMeta();
        if (helmetMeta != null) {
            helmetMeta.setDisplayName(ChatColor.GOLD + "Helm Of The Skeleton King");
            helmetMeta.setLore(Arrays.asList(ChatColor.DARK_RED + "Gather the rest..."));
            helmetMeta.addEnchant(Enchantment.UNBREAKING, 10, true);
            helmetMeta.addEnchant(Enchantment.PROTECTION, 4, true);
            helmetMeta.setUnbreakable(true);
            helmetMeta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
            helmet.setItemMeta(helmetMeta);
        }
        skeletonKingHelmet = helmet;
    }
}
