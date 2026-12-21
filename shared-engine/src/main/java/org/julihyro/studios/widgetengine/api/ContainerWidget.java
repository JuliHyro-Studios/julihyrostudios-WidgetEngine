package org.julihyro.studios.widgetengine.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public abstract class ContainerWidget extends AbstractWidget {
    protected final List<Widget> children = new ArrayList<>();
    protected Geometry.Padding padding = Geometry.Padding.ZERO;
    protected int gap = 0;

    public List<Widget> children() {
        return Collections.unmodifiableList(children);
    }

    public void addChild(Widget child) {
        if (child != null) {
            children.add(child);
        }
    }

    public void removeChild(Widget child) {
        children.remove(child);
    }

    public void clearChildren() {
        children.clear();
    }

    public Geometry.Padding padding() {
        return padding;
    }

    public ContainerWidget setPadding(Geometry.Padding padding) {
        this.padding = padding == null ? Geometry.Padding.ZERO : padding;
        return this;
    }

    public int gap() {
        return gap;
    }

    public ContainerWidget setGap(int gap) {
        this.gap = Math.max(0, gap);
        return this;
    }

    @Override
    public Widget hitTest(double x, double y) {
        if (!isVisible() || !isEnabled() || !bounds().contains(x, y)) {
            return null;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            Widget hit = children.get(i).hitTest(x, y);
            if (hit != null) {
                return hit;
            }
        }
        return this;
    }

    @Override
    public Optional<String> tooltipAt(double mouseX, double mouseY) {
        if (!isVisible() || !bounds().contains(mouseX, mouseY)) {
            return Optional.empty();
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            Optional<String> tip = children.get(i).tooltipAt(mouseX, mouseY);
            if (tip.isPresent()) {
                return tip;
            }
        }
        return super.tooltipAt(mouseX, mouseY);
    }

    @Override
    public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
        if (!isVisible()) {
            return;
        }
        for (Widget child : children) {
            if (child.isVisible()) {
                child.render(ctx, theme, mouseX, mouseY, partialTick);
            }
        }
    }

    @Override
    public boolean onMouseScroll(WidgetEvent.MouseScrollEvent event) {
        for (int i = children.size() - 1; i >= 0; i--) {
            Widget child = children.get(i);
            if (child.isVisible() && child.isEnabled() && child.bounds().contains(event.x(), event.y())) {
                if (child.onMouseScroll(event) || event.isConsumed()) {
                    return true;
                }
            }
        }
        return false;
    }
}
