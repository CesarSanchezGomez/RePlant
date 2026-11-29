package com.cesarcosmico.replant.listener;

import com.cesarcosmico.replant.service.HarvestResult;
import com.cesarcosmico.replant.service.HarvestService;
import com.cesarcosmico.replant.text.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;

import java.util.function.Supplier;

public final class HarvestListener implements Listener {

    private final HarvestService harvest;
    private final Supplier<Messages> messages;

    public HarvestListener(HarvestService harvest, Supplier<Messages> messages) {
        this.harvest = harvest;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (harvest.shouldProtect(event.getPlayer(), event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrops(BlockDropItemEvent event) {
        harvest.takeSeedFromDrops(event.getPlayer(), event.getBlockState(), event.getItems());
    }

    // Planted only once the drops went through: if a plugin cancels them, the seed taken from them never drops either.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDropped(BlockDropItemEvent event) {
        switch (harvest.replant(event.getBlockState(), event.getPlayer())) {
            case HarvestResult.NoSeed(Material seed) -> event.getPlayer().sendActionBar(messages.get().get(
                    "harvest.no-seed", Placeholder.component("seed", Component.translatable(seed))));
            case HarvestResult.NotHandled _, HarvestResult.Replanted _ -> {
            }
        }
    }
}
