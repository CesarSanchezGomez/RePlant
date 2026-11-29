package com.cesarcosmico.replant.model;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CropTest {

    @Test
    void eachCropBlockGivesItsCrop() {
        assertEquals(Optional.of(Crop.WHEAT), Crop.byBlock(Material.WHEAT));
        assertEquals(Optional.of(Crop.CARROTS), Crop.byBlock(Material.CARROTS));
        assertEquals(Optional.of(Crop.POTATOES), Crop.byBlock(Material.POTATOES));
        assertEquals(Optional.of(Crop.BEETROOTS), Crop.byBlock(Material.BEETROOTS));
        assertEquals(Optional.of(Crop.NETHER_WART), Crop.byBlock(Material.NETHER_WART));
        assertEquals(Optional.of(Crop.COCOA), Crop.byBlock(Material.COCOA));
        assertEquals(Optional.of(Crop.PITCHER), Crop.byBlock(Material.PITCHER_CROP));
    }

    @Test
    void bothBlocksOfTheTorchflowerAndOfEachStemGiveTheirCrop() {
        assertEquals(Optional.of(Crop.TORCHFLOWER), Crop.byBlock(Material.TORCHFLOWER_CROP));
        assertEquals(Optional.of(Crop.TORCHFLOWER), Crop.byBlock(Material.TORCHFLOWER));
        assertEquals(Optional.of(Crop.PUMPKIN_STEM), Crop.byBlock(Material.PUMPKIN_STEM));
        assertEquals(Optional.of(Crop.PUMPKIN_STEM), Crop.byBlock(Material.ATTACHED_PUMPKIN_STEM));
        assertEquals(Optional.of(Crop.MELON_STEM), Crop.byBlock(Material.MELON_STEM));
        assertEquals(Optional.of(Crop.MELON_STEM), Crop.byBlock(Material.ATTACHED_MELON_STEM));
    }

    @Test
    void aBlockThatIsNoCropGivesNone() {
        assertEquals(Optional.empty(), Crop.byBlock(Material.STONE));
        assertEquals(Optional.empty(), Crop.byBlock(Material.PITCHER_PLANT));
        assertEquals(Optional.empty(), Crop.byBlock(Material.PUMPKIN));
    }

    @Test
    void stemsAreNeverReplantedAndOnlyTheTorchflowerNeedsFarmland() {
        for (Crop crop : Crop.values()) {
            boolean stem = crop == Crop.PUMPKIN_STEM || crop == Crop.MELON_STEM;
            assertEquals(!stem, crop.replants(), crop.name());
            assertEquals(crop == Crop.TORCHFLOWER, crop.needsFarmland(), crop.name());
        }
    }
}
