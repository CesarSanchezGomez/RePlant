package com.cesarcosmico.replant.config;

public record RePlantSettings(String language) {

    public static RePlantSettings parse(ConfigReader config) {
        String language = config.string("language", "en_US");
        if (language.isBlank()) {
            config.warn("language", "empty, using en_US");
            language = "en_US";
        }
        return new RePlantSettings(language);
    }
}
