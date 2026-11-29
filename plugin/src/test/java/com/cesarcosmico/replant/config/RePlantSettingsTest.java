package com.cesarcosmico.replant.config;

import com.cesarcosmico.replant.model.Crop;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RePlantSettingsTest {

    private final List<String> warnings = new ArrayList<>();

    private RePlantSettings parse(String text) throws Exception {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(text);
        return RePlantSettings.parse(new ConfigReader(yaml, "config.yml", warnings::add));
    }

    @Test
    void theDefaultsAreEnglishAndEveryCropSilently() throws Exception {
        RePlantSettings settings = parse("");
        assertEquals("en_US", settings.language());
        assertEquals(EnumSet.allOf(Crop.class), settings.crops());
        assertEquals(List.of(), warnings);
    }

    @Test
    void aBlankLanguageWarnsAndFallsBackToEnglish() throws Exception {
        assertEquals("en_US", parse("language: ''\n").language());
        assertEquals(List.of("config.yml > language: empty, using en_US"), warnings);
    }

    @Test
    void cropsAreReadInKebabCase() throws Exception {
        assertEquals(Set.of(Crop.NETHER_WART, Crop.PUMPKIN_STEM),
                parse("crops:\n  - nether-wart\n  - pumpkin-stem\n").crops());
        assertEquals(List.of(), warnings);
    }

    @Test
    void anUnknownCropWarnsAndIsIgnored() throws Exception {
        assertEquals(Set.of(Crop.WHEAT), parse("crops:\n  - wheat\n  - corn\n").crops());
        assertEquals(List.of("config.yml > crops: unknown value 'corn', ignored"), warnings);
    }

    @Test
    void anEmptyListWarnsAndTurnsEveryCropOn() throws Exception {
        assertEquals(EnumSet.allOf(Crop.class), parse("crops: []\n").crops());
        assertEquals(List.of("config.yml > crops: no valid values, using [WHEAT, CARROTS, POTATOES, BEETROOTS, "
                + "NETHER_WART, COCOA, TORCHFLOWER, PITCHER, PUMPKIN_STEM, MELON_STEM]"), warnings);
    }
}
