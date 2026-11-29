package com.cesarcosmico.replant.model;

import org.bukkit.Material;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * A crop RePlant knows. {@code planted} is the block a seed places and the block while it grows; {@code grown} is the
 * block once ripe, which is the same one except for the torchflower and the stems.
 */
public enum Crop {
    WHEAT(Material.WHEAT, Material.WHEAT_SEEDS),
    CARROTS(Material.CARROTS, Material.CARROT),
    POTATOES(Material.POTATOES, Material.POTATO),
    BEETROOTS(Material.BEETROOTS, Material.BEETROOT_SEEDS),
    NETHER_WART(Material.NETHER_WART, Material.NETHER_WART),
    COCOA(Material.COCOA, Material.COCOA_BEANS),
    // Grown, the crop turns into the flower block, which can also be planted outside farmland as decoration.
    TORCHFLOWER(Material.TORCHFLOWER_CROP, Material.TORCHFLOWER, Material.TORCHFLOWER_SEEDS, Kind.REPLANT_ON_FARMLAND),
    PITCHER(Material.PITCHER_CROP, Material.PITCHER_POD),
    // Harvesting the fruit leaves the stem in place, so there is nothing to plant again.
    PUMPKIN_STEM(Material.PUMPKIN_STEM, Material.ATTACHED_PUMPKIN_STEM, Material.PUMPKIN_SEEDS, Kind.PROTECT),
    MELON_STEM(Material.MELON_STEM, Material.ATTACHED_MELON_STEM, Material.MELON_SEEDS, Kind.PROTECT);

    private enum Kind { REPLANT, REPLANT_ON_FARMLAND, PROTECT }

    private static final Map<Material, Crop> BY_BLOCK = new EnumMap<>(Material.class);

    static {
        for (Crop crop : values()) {
            BY_BLOCK.put(crop.planted, crop);
            BY_BLOCK.put(crop.grown, crop);
        }
    }

    private final Material planted;
    private final Material grown;
    private final Material seed;
    private final Kind kind;

    Crop(Material planted, Material seed) {
        this(planted, planted, seed, Kind.REPLANT);
    }

    Crop(Material planted, Material grown, Material seed, Kind kind) {
        this.planted = planted;
        this.grown = grown;
        this.seed = seed;
        this.kind = kind;
    }

    public static Optional<Crop> byBlock(Material block) {
        return Optional.ofNullable(BY_BLOCK.get(block));
    }

    public Material planted() {
        return planted;
    }

    public Material grown() {
        return grown;
    }

    public Material seed() {
        return seed;
    }

    public boolean replants() {
        return kind != Kind.PROTECT;
    }

    public boolean needsFarmland() {
        return kind == Kind.REPLANT_ON_FARMLAND;
    }
}
