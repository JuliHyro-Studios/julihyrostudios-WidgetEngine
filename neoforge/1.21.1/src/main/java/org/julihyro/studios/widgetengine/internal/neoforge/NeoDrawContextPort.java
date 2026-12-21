package org.julihyro.studios.widgetengine.internal.neoforge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.julihyro.studios.widgetengine.api.DrawContextPort;
import org.julihyro.studios.widgetengine.api.Geometry;
import org.julihyro.studios.widgetengine.api.ScissorStack;

public final class NeoDrawContextPort implements DrawContextPort {
    private final GuiGraphics graphics;
    private final Font font;
    private final ScissorStack scissorStack = new ScissorStack();
    private int activeScissors = 0;

    public NeoDrawContextPort(GuiGraphics graphics, Font font) {
        this.graphics = graphics;
        this.font = font != null ? font : Minecraft.getInstance().font;
    }

    @Override
    public void fillRect(int x, int y, int width, int height, int argb) {
        graphics.fill(x, y, x + width, y + height, argb);
    }

    @Override
    public void drawBorder(int x, int y, int width, int height, int thickness, int argb) {
        int t = Math.max(1, thickness);
        graphics.fill(x, y, x + width, y + t, argb);
        graphics.fill(x, y + height - t, x + width, y + height, argb);
        graphics.fill(x, y + t, x + t, y + height - t, argb);
        graphics.fill(x + width - t, y + t, x + width, y + height - t, argb);
    }

    @Override
    public void fillRoundedRect(int x, int y, int width, int height, int radius, int argb) {
        int r = Math.min(Math.max(0, radius), Math.min(width, height) / 2);
        if (r <= 0) {
            fillRect(x, y, width, height, argb);
            return;
        }
        fillRect(x + r, y, width - r * 2, height, argb);
        fillRect(x, y + r, r, height - r * 2, argb);
        fillRect(x + width - r, y + r, r, height - r * 2, argb);
        for (int i = 0; i < r; i++) {
            int inset = r - i - 1;
            fillRect(x + inset, y + i, width - inset * 2, 1, argb);
            fillRect(x + inset, y + height - 1 - i, width - inset * 2, 1, argb);
        }
    }

    @Override
    public void drawText(String text, int x, int y, int argb, boolean shadow) {
        if (text == null || text.isEmpty()) return;
        graphics.drawString(font, text, x, y, argb, shadow);
    }

    @Override
    public int measureTextWidth(String text) {
        return text == null ? 0 : font.width(text);
    }

    @Override
    public int fontHeight() {
        return font.lineHeight;
    }

    @Override
    public void drawTextureRegion(
            String textureId,
            int destX, int destY, int destWidth, int destHeight,
            int u, int v, int regionWidth, int regionHeight,
            int textureWidth, int textureHeight
    ) {
        ResourceLocation loc = ResourceLocation.tryParse(textureId);
        if (loc == null) return;
        graphics.blit(loc, destX, destY, destWidth, destHeight, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
    }

    @Override
    public void drawItemIcon(String itemId, int count, int x, int y) {
        if (itemId == null || itemId.isEmpty()) return;
        ResourceLocation loc = ResourceLocation.tryParse(itemId);
        if (loc == null) return;
        Item item = BuiltInRegistries.ITEM.get(loc);
        ItemStack stack = new ItemStack(item, Math.max(1, count));
        if (!stack.isEmpty()) {
            graphics.renderItem(stack, x, y);
            if (count > 1) {
                graphics.renderItemDecorations(font, stack, x, y);
            }
        }
    }

    @Override
    public void drawTooltip(String text, int mouseX, int mouseY) {
        if (text == null || text.isEmpty()) return;
        graphics.renderTooltip(font, Component.literal(text), mouseX, mouseY);
    }

    @Override
    public void pushLayerZ(float z) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, z);
    }

    @Override
    public void popLayerZ() {
        graphics.pose().popPose();
    }

    @Override
    public void applyScissor(Geometry.Rect rect) {
        if (activeScissors > 0) {
            graphics.disableScissor();
            activeScissors--;
        }
        graphics.enableScissor(rect.x(), rect.y(), rect.right(), rect.bottom());
        activeScissors++;
    }

    @Override
    public void disableScissor() {
        while (activeScissors > 0) {
            graphics.disableScissor();
            activeScissors--;
        }
    }

    @Override
    public ScissorStack scissorStack() {
        return scissorStack;
    }
}
