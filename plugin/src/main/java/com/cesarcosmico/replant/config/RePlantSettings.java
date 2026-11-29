package com.cesarcosmico.replant.config;

import com.cesarcosmico.replant.model.Crop;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public record RePlantSettings(String language, Set<Crop> crops) {

    // An EnumSet keeps the order of the crops in the warning that names this default.
    private static final Set<Crop> ALL_CROPS = Collections.unmodifiableSet(EnumSet.allOf(Crop.class));

    public RePlantSettings {
        crops = Set.copyOf(crops);
    }

    public static RePlantSettings parse(ConfigReader config) {
        String language = config.string("language", "en_US");
        if (language.isBlank()) {
            config.warn("language", "empty, using en_US");
            language = "en_US";
        }
        return new RePlantSettings(language, config.enumSet("crops", Crop.class, ALL_CROPS));
    }
}
