package com.example.enchanthighlight;

import net.fabricmc.api.ClientModInitializer;

public class EnchantHighlightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EnchantHighlightConfig.load();
    }
}
