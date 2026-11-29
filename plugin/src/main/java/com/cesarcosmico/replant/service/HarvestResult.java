package com.cesarcosmico.replant.service;

import org.bukkit.Material;

public sealed interface HarvestResult {

    HarvestResult NOT_HANDLED = new NotHandled();
    HarvestResult REPLANTED = new Replanted();

    record NotHandled() implements HarvestResult {
    }

    record Replanted() implements HarvestResult {
    }

    record NoSeed(Material seed) implements HarvestResult {
    }
}
