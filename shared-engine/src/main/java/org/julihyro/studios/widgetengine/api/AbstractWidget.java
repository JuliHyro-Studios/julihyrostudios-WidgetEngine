package org.julihyro.studios.widgetengine.api;

import java.util.Optional;

public abstract class AbstractWidget implements Widget {
    private Geometry.Rect bounds = Geometry.Rect.EMPTY;
    private Geometry.Size measuredSize = Geometry.Size.ZERO;
    private boolean visible = true;
    private boolean enabled = true;
    private boolean focusable = false;
    private boolean focused = false;
    private double flexWeight = 0.0;
    private String tooltip;
    private Geometry.Layer layer = Geometry.Layer.BASE;

    @Override
    public final Geometry.Size measure(Geometry.Constraints constraints) {
        if (!visible) {
            measuredSize = Geometry.Size.ZERO;
            return measuredSize;
        }
        measuredSize = measureInternal(constraints).clamp(constraints);
        return measuredSize;
    }

    protected abstract Geometry.Size measureInternal(Geometry.Constraints constraints);

    public Geometry.Size measuredSize() {
        return measuredSize;
    }

    @Override
    public void arrange(Geometry.Rect bounds) {
        this.bounds = bounds;
    }

    @Override
    public Geometry.Rect bounds() {
        return bounds;
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    public AbstractWidget setVisible(boolean visible) {
        this.visible = visible;
        return this;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public AbstractWidget setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    @Override
    public boolean isFocusable() {
        return focusable;
    }

    protected void setFocusable(boolean focusable) {
        this.focusable = focusable;
    }

    public boolean isFocused() {
        return focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public double flexWeight() {
        return flexWeight;
    }

    public AbstractWidget setFlexWeight(double flexWeight) {
        this.flexWeight = Math.max(0.0, flexWeight);
        return this;
    }

    public AbstractWidget setTooltip(String tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override
    public Optional<String> tooltipAt(double mouseX, double mouseY) {
        if (visible && tooltip != null && !tooltip.isEmpty() && bounds.contains(mouseX, mouseY)) {
            return Optional.of(tooltip);
        }
        return Optional.empty();
    }

    @Override
    public Geometry.Layer layer() {
        return layer;
    }

    public AbstractWidget setLayer(Geometry.Layer layer) {
        this.layer = layer == null ? Geometry.Layer.BASE : layer;
        return this;
    }
}
