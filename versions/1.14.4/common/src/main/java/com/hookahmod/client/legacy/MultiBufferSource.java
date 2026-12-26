package com.hookahmod.client.legacy;

import com.hookahmod.HookahMod;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

/** One draw per material. Flush before changing textures and restore the caller's OpenGL state. */
public class MultiBufferSource implements AutoCloseable {
    private static final BufferBuilder SHARED = new BufferBuilder(65536);
    private static final BufferUploader UPLOADER = new BufferUploader();
    private static final VertexFormat FORMAT = new VertexFormat()
            .addElement(DefaultVertexFormat.ELEMENT_POSITION)
            .addElement(DefaultVertexFormat.ELEMENT_COLOR)
            .addElement(DefaultVertexFormat.ELEMENT_UV0)
            .addElement(DefaultVertexFormat.ELEMENT_UV1)
            .addElement(DefaultVertexFormat.ELEMENT_NORMAL)
            .addElement(DefaultVertexFormat.ELEMENT_PADDING);
    private final BufferBuilder builder;
    private RenderType current;

    public MultiBufferSource() { this(SHARED); }
    private MultiBufferSource(BufferBuilder builder) { this.builder = builder; }

    public static final class BufferSource extends MultiBufferSource {
        private BufferSource(BufferBuilder builder) { super(builder); }
    }

    public static BufferSource immediate(BufferBuilder builder) { return new BufferSource(builder); }

    public VertexConsumer getBuffer(RenderType type) {
        endBatch();
        boolean lines = type.texture() == null;
        builder.begin(lines ? GL11.GL_LINES : GL11.GL_QUADS, lines ? DefaultVertexFormat.POSITION_COLOR : FORMAT);
        current = type;
        return new VertexConsumer(builder, lines);
    }

    public void endBatch() {
        if (current == null) return;
        RenderType type = current;
        current = null;
        builder.end();
        if (type.texture() != null) Minecraft.getInstance().getTextureManager().bind(type.texture());
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try {
            if (type.texture() == null) {
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glDisable(GL11.GL_LIGHTING);
                GL11.glDepthMask(false);
                GL11.glLineWidth(2);
            }
            if (!type.cull()) GL11.glDisable(GL11.GL_CULL_FACE);
            if (type.translucent()) {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            }
            UPLOADER.end(builder);
        } catch (RuntimeException error) {
            HookahMod.LOGGER.error("Drawing legacy geometry failed material={}", type, error);
            throw error;
        } finally {
            GL11.glPopAttrib();
        }
    }

    @Override public void close() { endBatch(); }
}
