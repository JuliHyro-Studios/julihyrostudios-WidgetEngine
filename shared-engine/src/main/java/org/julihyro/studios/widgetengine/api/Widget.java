package org.julihyro.studios.widgetengine.api;

import java.util.Optional;

public interface Widget {
    Geometry.Size measure(Geometry.Constraints constraints);

    void arrange(Geometry.Rect bounds);

    Geometry.Rect bounds();

    boolean isVisible();

    boolean isEnabled();

    boolean isFocusable();

    Geometry.Layer layer();

    void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick);

    default boolean onMouseClick(WidgetEvent.MouseClickEvent event) {
        return false;
    }

    default boolean onMouseRelease(WidgetEvent.MouseReleaseEvent event) {
        return false;
    }

    default boolean onMouseDrag(WidgetEvent.MouseDragEvent event) {
        return false;
    }

    default boolean onMouseScroll(WidgetEvent.MouseScrollEvent event) {
        return false;
    }

    default boolean onKeyPress(WidgetEvent.KeyPressEvent event) {
        return false;
    }

    default boolean onCharType(WidgetEvent.CharTypeEvent event) {
        return false;
    }

    default Optional<String> tooltipAt(double mouseX, double mouseY) {
        return Optional.empty();
    }

    default Widget hitTest(double x, double y) {
        if (isVisible() && isEnabled() && bounds().contains(x, y)) {
            return this;
        }
        return null;
    }
}
