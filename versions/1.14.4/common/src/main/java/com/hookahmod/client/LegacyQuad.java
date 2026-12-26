package com.hookahmod.client;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Minecraft 1.14 uses seven integers per vertex. The packed normal follows UV0. */
final class LegacyQuad {
    private LegacyQuad() {}

    static BakedQuad quad(Matrix4f rotation, TextureAtlasSprite sprite, float[] normal, float[] vertices) {
        var direction = rotation.transformDirection(new Vector3f(normal)).normalize();
        int packed = (Math.round(direction.x * 127) & 255) | ((Math.round(direction.y * 127) & 255) << 8)
                | ((Math.round(direction.z * 127) & 255) << 16);
        int[] data = new int[28];
        for (int i = 0; i < 4; i++) {
            int offset = 5 * i;
            var point = new Vector3f(vertices[offset], vertices[offset + 1], vertices[offset + 2]);
            rotation.transformPosition(point.sub(.5f, .5f, .5f)).add(.5f, .5f, .5f);
            data[i * 7] = Float.floatToRawIntBits(point.x);
            data[i * 7 + 1] = Float.floatToRawIntBits(point.y);
            data[i * 7 + 2] = Float.floatToRawIntBits(point.z);
            data[i * 7 + 3] = -1;
            data[i * 7 + 4] = Float.floatToRawIntBits(sprite.getU(16.0 * vertices[offset + 3]));
            data[i * 7 + 5] = Float.floatToRawIntBits(sprite.getV(16.0 * vertices[offset + 4]));
            data[i * 7 + 6] = packed;
        }
        return new BakedQuad(data, -1, Direction.getNearest(direction.x, direction.y, direction.z), sprite);
    }
}
