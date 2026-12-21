package org.julihyro.studios.widgetengine.api;

public interface DrawContextPort {
    void fillRect(int x, int y, int width, int height, int argb);

    void drawBorder(int x, int y, int width, int height, int thickness, int argb);

    default void fillRoundedRect(int x, int y, int width, int height, int radius, int argb) {
        fillRect(x, y, width, height, argb);
    }

    default void drawRoundedBorder(int x, int y, int width, int height, int radius, int thickness, int argb) {
        drawBorder(x, y, width, height, thickness, argb);
    }

    void drawText(String text, int x, int y, int argb, boolean shadow);

    int measureTextWidth(String text);

    int fontHeight();

    /**
     * Renders a texture identified by namespace:path at the target rectangle.
     * Used for authentic station previews (Crafting Table, Furnace, etc.).
     */
    void drawTextureRegion(
            String textureId,
            int destX, int destY, int destWidth, int destHeight,
            int u, int v, int regionWidth, int regionHeight,
            int textureWidth, int textureHeight
    );

    /**
     * Renders an item model/icon by namespace:path ID with optional count badge.
     */
    void drawItemIcon(String itemId, int count, int x, int y);

    void drawTooltip(String text, int mouseX, int mouseY);

    void applyScissor(Geometry.Rect rect);

    void disableScissor();

    default void pushLayerZ(float z) {}

    default void popLayerZ() {}

    ScissorStack scissorStack();

    default void pushScissor(Geometry.Rect rect) {
        Geometry.Rect effective = scissorStack().push(rect);
        applyScissor(effective);
    }

    default void popScissor() {
        var next = scissorStack().pop();
        if (next.isPresent()) {
            applyScissor(next.get());
        } else {
            disableScissor();
        }
    }
}
