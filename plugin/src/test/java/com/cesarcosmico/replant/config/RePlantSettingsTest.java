package com.cesarcosmico.replant.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RePlantSettingsTest {

    private final List<String> warnings = new ArrayList<>();

    private RePlantSettings parse(String text) throws Exception {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(text);
        return RePlantSettings.parse(new ConfigReader(yaml, "config.yml", warnings::add));
    }

    @Test
    void theLanguageDefaultsToEnglishSilently() throws Exception {
        assertEquals("en_US", parse("").language());
        assertEquals(List.of(), warnings);
    }

    @Test
    void aBlankLanguageWarnsAndFallsBackToEnglish() throws Exception {
        assertEquals("en_US", parse("language: ''\n").language());
        assertEquals(List.of("config.yml > language: empty, using en_US"), warnings);
    }
}
