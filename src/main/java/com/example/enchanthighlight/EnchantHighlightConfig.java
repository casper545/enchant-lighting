package com.example.enchanthighlight;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Loads config/enchanthighlight.json, a list of enchantment ids whose
 * enchanted books should be tinted orange wherever they are drawn on screen.
 * The file is created with a helpful example the first time the game runs.
 * Edit it, then restart the game to apply changes.
 */
public final class EnchantHighlightConfig {

    public static final Set<ResourceLocation> ENABLED = new HashSet<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Data {
        String _info = "Add the enchantment ids whose enchanted books you want highlighted orange, "
                + "e.g. minecraft:mending, minecraft:sharpness, minecraft:unbreaking. "
                + "One per line in the list below. Restart the game after editing.";
        List<String> enchantments = new ArrayList<>(List.of("minecraft:mending"));
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("enchanthighlight.json");
        try {
            Data data;
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    data = GSON.fromJson(reader, Data.class);
                }
                if (data == null) data = new Data();
            } else {
                data = new Data();
                Files.createDirectories(path.getParent());
                try (Writer writer = Files.newBufferedWriter(path)) {
                    GSON.toJson(data, writer);
                }
            }

            ENABLED.clear();
            if (data.enchantments != null) {
                for (String entry : data.enchantments) {
                    ResourceLocation id = ResourceLocation.tryParse(entry);
                    if (id != null) ENABLED.add(id);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private EnchantHighlightConfig() {}
}
