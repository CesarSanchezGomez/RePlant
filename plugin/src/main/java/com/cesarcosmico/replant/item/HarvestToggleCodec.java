package com.cesarcosmico.replant.item;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

/** Whether a player has RePlant on. Only "off" is saved, so a player who never turned it off has nothing stored. */
public final class HarvestToggleCodec {

    private final NamespacedKey key;

    public HarvestToggleCodec(Keys keys) {
        this.key = keys.harvestDisabled();
    }

    public boolean isEnabled(Player player) {
        return !player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.BOOLEAN, false);
    }

    public void setEnabled(Player player, boolean enabled) {
        if (enabled) {
            player.getPersistentDataContainer().remove(key);
        } else {
            player.getPersistentDataContainer().set(key, PersistentDataType.BOOLEAN, true);
        }
    }
}
