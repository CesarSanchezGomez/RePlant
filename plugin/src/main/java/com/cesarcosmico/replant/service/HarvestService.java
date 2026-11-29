package com.cesarcosmico.replant.service;

import com.cesarcosmico.replant.config.RePlantSettings;
import com.cesarcosmico.replant.item.HarvestToggleCodec;
import com.cesarcosmico.replant.model.Crop;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.Server;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Harvesting with a hoe. A ripe crop is planted again in two steps of the same break: {@link #takeSeedFromDrops} while
 * the drops can still change, and {@link #replant} once they went through.
 */
public final class HarvestService {

    private static final String HARVEST_PERMISSION = "replant.harvest";

    private record BlockPosition(UUID world, int x, int y, int z) {

        static BlockPosition of(BlockState state) {
            return new BlockPosition(state.getWorld().getUID(), state.getX(), state.getY(), state.getZ());
        }
    }

    private record Prepared(Crop crop, boolean seedFromDrops) {
    }

    private final Supplier<RePlantSettings> settings;
    private final HarvestToggleCodec toggles;
    private final Server server;
    private final Registry<ItemType> items = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM);
    // Both steps of a break run in the same tick: whatever is left from an earlier tick belongs to a break whose drops
    // a plugin cancelled after the first step.
    private final Map<BlockPosition, Prepared> prepared = new HashMap<>();
    private int preparedTick;

    public HarvestService(Supplier<RePlantSettings> settings, HarvestToggleCodec toggles, Server server) {
        this.settings = settings;
        this.toggles = toggles;
        this.server = server;
    }

    public boolean shouldProtect(Player player, Block block) {
        return Crop.byBlock(block.getType())
                .filter(crop -> appliesTo(player, crop) && !isRipe(crop, block.getBlockData()))
                .isPresent();
    }

    public void takeSeedFromDrops(Player player, BlockState broken, List<Item> drops) {
        int tick = server.getCurrentTick();
        if (tick != preparedTick) {
            prepared.clear();
            preparedTick = tick;
        }
        Optional<Crop> crop = Crop.byBlock(broken.getType())
                .filter(found -> appliesTo(player, found) && isRipe(found, broken.getBlockData()))
                .filter(found -> canPlantAt(found, target(broken)));
        BlockPosition position = BlockPosition.of(broken);
        if (crop.isPresent()) {
            boolean seedFromDrops = removeOneSeed(drops, crop.get().seed());
            prepared.put(position, new Prepared(crop.get(), seedFromDrops));
        } else {
            prepared.remove(position);
        }
    }

    public HarvestResult replant(BlockState broken, Player player) {
        Prepared ready = takePrepared(broken);
        if (ready == null) {
            return HarvestResult.NOT_HANDLED;
        }
        Block target = target(broken);
        // Another plugin can place a block there between the two steps.
        if (!target.getType().isAir()) {
            return HarvestResult.NOT_HANDLED;
        }
        Material seed = ready.crop().seed();
        if (!ready.seedFromDrops() && !removeOneSeed(player, seed)) {
            return new HarvestResult.NoSeed(seed);
        }
        BlockData planted = ready.crop().planted().createBlockData();
        // Only cocoa plants a directional block, and what broke is that same cocoa.
        if (planted instanceof Directional facing) {
            facing.setFacing(((Directional) broken.getBlockData()).getFacing());
        }
        target.setBlockData(planted);
        return HarvestResult.REPLANTED;
    }

    /** Turns RePlant on or off for the player, and says whether it is on now. */
    public boolean toggle(Player player) {
        boolean enabled = !toggles.isEnabled(player);
        toggles.setEnabled(player, enabled);
        return enabled;
    }

    private boolean appliesTo(Player player, Crop crop) {
        if (!settings.get().crops().contains(crop) || player.getGameMode() == GameMode.CREATIVE) {
            return false;
        }
        return holdsHoe(player) && player.hasPermission(HARVEST_PERMISSION) && toggles.isEnabled(player);
    }

    private boolean holdsHoe(Player player) {
        Material held = player.getInventory().getItemInMainHand().getType();
        // Not kept between breaks: datapacks define the tag.
        return items.getTag(ItemTypeTagKeys.HOES).contains(TypedKey.create(RegistryKey.ITEM, held.getKey()));
    }

    private static boolean isRipe(Crop crop, BlockData data) {
        if (!crop.replants() || data.getMaterial() != crop.grown()) {
            return false;
        }
        return !(data instanceof Ageable ageable) || ageable.getAge() == ageable.getMaximumAge();
    }

    // A pitcher crop grows from its lower half, whichever half broke.
    private static Block target(BlockState broken) {
        Block block = broken.getBlock();
        return broken.getBlockData() instanceof Bisected half && half.getHalf() == Bisected.Half.TOP
                ? block.getRelative(BlockFace.DOWN)
                : block;
    }

    private static boolean canPlantAt(Crop crop, Block target) {
        if (!target.getType().isAir()) {
            return false;
        }
        return !crop.needsFarmland() || target.getRelative(BlockFace.DOWN).getType() == Material.FARMLAND;
    }

    private @Nullable Prepared takePrepared(BlockState broken) {
        Prepared ready = prepared.remove(BlockPosition.of(broken));
        return server.getCurrentTick() == preparedTick ? ready : null;
    }

    private static boolean removeOneSeed(List<Item> drops, Material seed) {
        ItemStack plainSeed = ItemStack.of(seed);
        for (Iterator<Item> it = drops.iterator(); it.hasNext(); ) {
            Item drop = it.next();
            ItemStack stack = drop.getItemStack();
            if (stack.isSimilar(plainSeed)) {
                if (stack.getAmount() == 1) {
                    it.remove();
                } else {
                    drop.setItemStack(stack.subtract());
                }
                return true;
            }
        }
        return false;
    }

    // removeItem would skip the off hand.
    private static boolean removeOneSeed(Player player, Material seed) {
        return player.getInventory().removeItemAnySlot(ItemStack.of(seed)).isEmpty();
    }
}
