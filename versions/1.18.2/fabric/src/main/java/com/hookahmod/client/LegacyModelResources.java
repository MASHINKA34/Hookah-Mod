package com.hookahmod.client;

import com.hookahmod.HookahMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

final class LegacyModelResources {
    private LegacyModelResources() {}

    static BufferedReader open(String name) throws IOException {
        long start = System.nanoTime();
        var manager = Minecraft.getInstance().getResourceManager();
        try (var resource = manager.getResource(new ResourceLocation(name))) {
            byte[] data = resource.getInputStream().readAllBytes();
            HookahMod.LOGGER.debug("Read model resource={} bytes={} durationMs={}", name, data.length,
                    (System.nanoTime() - start) / 1_000_000);
            return new BufferedReader(new StringReader(new String(data, StandardCharsets.UTF_8)));
        } catch (IOException | RuntimeException error) {
            HookahMod.LOGGER.error("Cannot read model resource={}", name, error);
            throw error;
        }
    }
}
