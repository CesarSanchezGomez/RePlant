package com.cesarcosmico.replant.item;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public record Keys(NamespacedKey harvestDisabled) {

    public static Keys create(Plugin plugin) {
        // Saved in each player's data: a new name would lose every preference already saved.
        return new Keys(new NamespacedKey(plugin, "harvest-disabled"));
    }
}
