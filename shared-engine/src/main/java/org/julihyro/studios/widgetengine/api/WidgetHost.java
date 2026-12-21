package org.julihyro.studios.widgetengine.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * Root coordinator for a WidgetEngine screen.
 * Executes 2-pass measure/arrange, manages BASE/POPUP/TOOLTIP Z-layers,
 * drag-ghost capture, focus tracking, and reverse hit-testing.
 */
public class WidgetHost {
    public record DragGhost(String itemId, int count, Object payload) {}

    private final Theme theme;
    private Widget root;
    private final List<Widget> popups = new ArrayList<>();
    private Widget focusedWidget;
    private Widget capturedWidget;
    private DragGhost dragGhost;
    private BiConsumer<DragGhost, Boolean> onDragComplete;
    private int viewportWidth;
    private int viewportHeight;
    private double lastMouseX;
    private double lastMouseY;

    public WidgetHost(Theme theme) {
        this.theme = theme == null ? Theme.julihyroDark() : theme;
    }

    public Theme theme() { return theme; }

    public void setRoot(Widget root) {
        this.root = root;
        relayout();
    }

    public Widget root() { return root; }

    public void pushPopup(Widget popup) {
        if (popup != null) {
            if (popup instanceof AbstractWidget aw) {
                aw.setLayer(Geometry.Layer.POPUP);
            }
            popups.add(popup);
            relayout();
        }
    }

    public void closeTopPopup() {
        if (!popups.isEmpty()) {
            Widget removed = popups.remove(popups.size() - 1);
            if (focusedWidget == removed) {
                focusedWidget = null;
            }
        }
    }

    public void clearPopups() {
        popups.clear();
    }

    public List<Widget> popups() {
        return List.copyOf(popups);
    }

    public void startDrag(DragGhost ghost, BiConsumer<DragGhost, Boolean> onComplete) {
        this.dragGhost = ghost;
        this.onDragComplete = onComplete;
    }

    public DragGhost activeDrag() {
        return dragGhost;
    }

    public void endDrag(boolean droppedOnTarget) {
        if (dragGhost != null && onDragComplete != null) {
            DragGhost finished = dragGhost;
            BiConsumer<DragGhost, Boolean> cb = onDragComplete;
            dragGhost = null;
            onDragComplete = null;
            cb.accept(finished, droppedOnTarget);
        } else {
            dragGhost = null;
            onDragComplete = null;
        }
    }

    public Widget focusedWidget() { return focusedWidget; }

    public void setFocus(Widget widget) {
        if (focusedWidget == widget) return;
        if (focusedWidget instanceof AbstractWidget oldAw) {
            oldAw.setFocused(false);
        }
        focusedWidget = widget;
        if (focusedWidget instanceof AbstractWidget newAw) {
            newAw.setFocused(true);
        }
    }

    public void resize(int width, int height) {
        this.viewportWidth = Math.max(0, width);
        this.viewportHeight = Math.max(0, height);
        relayout();
    }

    public void relayout() {
        if (viewportWidth <= 0 || viewportHeight <= 0) return;
        if (root != null) {
            root.measure(Geometry.Constraints.tight(viewportWidth, viewportHeight));
            root.arrange(new Geometry.Rect(0, 0, viewportWidth, viewportHeight));
        }
        for (Widget popup : popups) {
            Geometry.Size ps = popup.measure(Geometry.Constraints.loose(viewportWidth - 24, viewportHeight - 24));
            Geometry.Rect current = popup.bounds();
            if (current.isEmpty()) {
                int px = Math.max(12, (viewportWidth - ps.width()) / 2);
                int py = Math.max(12, (viewportHeight - ps.height()) / 2);
                popup.arrange(new Geometry.Rect(px, py, ps.width(), ps.height()));
            }
        }
    }

    private Widget hitTestTopDown(double x, double y) {
        for (int i = popups.size() - 1; i >= 0; i--) {
            Widget hit = popups.get(i).hitTest(x, y);
            if (hit != null) {
                return hit;
            }
        }
        return root != null ? root.hitTest(x, y) : null;
    }

    public boolean dispatchMouseClick(double x, double y, int button) {
        lastMouseX = x;
        lastMouseY = y;
        WidgetEvent.MouseClickEvent event = new WidgetEvent.MouseClickEvent(x, y, button);
        Widget target = hitTestTopDown(x, y);

        if (target == null && !popups.isEmpty()) {
            closeTopPopup();
            return true;
        }
        if (target != null && target.isFocusable()) {
            setFocus(target);
        } else {
            setFocus(null);
        }
        if (target != null) {
            capturedWidget = target;
            return target.onMouseClick(event) || event.isConsumed();
        }
        return false;
    }

    public boolean dispatchMouseDrag(double x, double y, double dx, double dy, int button) {
        lastMouseX = x;
        lastMouseY = y;
        WidgetEvent.MouseDragEvent event = new WidgetEvent.MouseDragEvent(x, y, dx, dy, button);
        if (capturedWidget != null) {
            return capturedWidget.onMouseDrag(event) || event.isConsumed();
        }
        return false;
    }

    public boolean dispatchMouseRelease(double x, double y, int button) {
        lastMouseX = x;
        lastMouseY = y;
        WidgetEvent.MouseReleaseEvent event = new WidgetEvent.MouseReleaseEvent(x, y, button);
        boolean handled = false;
        if (capturedWidget != null) {
            handled = capturedWidget.onMouseRelease(event) || event.isConsumed();
            capturedWidget = null;
        }
        if (dragGhost != null) {
            endDrag(false);
            return true;
        }
        return handled;
    }

    public boolean dispatchMouseScroll(double x, double y, double deltaY) {
        lastMouseX = x;
        lastMouseY = y;
        WidgetEvent.MouseScrollEvent event = new WidgetEvent.MouseScrollEvent(x, y, deltaY);
        for (int i = popups.size() - 1; i >= 0; i--) {
            Widget p = popups.get(i);
            if (p.bounds().contains(x, y)) {
                return p.onMouseScroll(event) || event.isConsumed();
            }
        }
        return root != null && (root.onMouseScroll(event) || event.isConsumed());
    }

    public boolean dispatchKeyPress(int keyCode, int scanCode, int modifiers) {
        // Escape (256) closes top popup first
        if (keyCode == 256 && !popups.isEmpty()) {
            closeTopPopup();
            return true;
        }
        if (focusedWidget != null) {
            WidgetEvent.KeyPressEvent event = new WidgetEvent.KeyPressEvent(keyCode, scanCode, modifiers);
            return focusedWidget.onKeyPress(event) || event.isConsumed();
        }
        return false;
    }

    public boolean dispatchCharType(char character, int modifiers) {
        if (focusedWidget != null) {
            WidgetEvent.CharTypeEvent event = new WidgetEvent.CharTypeEvent(character, modifiers);
            return focusedWidget.onCharType(event) || event.isConsumed();
        }
        return false;
    }

    public void render(DrawContextPort ctx, double mouseX, double mouseY, float partialTick) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        ctx.scissorStack().clear();
        ctx.disableScissor();

        // Layer 1: BASE
        if (root != null) {
            root.render(ctx, theme, mouseX, mouseY, partialTick);
        }

        // Layer 2: POPUP (lifted above 3D ItemStack Z=150)
        for (Widget popup : popups) {
            ctx.pushLayerZ(250.0f);
            popup.render(ctx, theme, mouseX, mouseY, partialTick);
            ctx.popLayerZ();
        }

        // Drag ghost overlay
        if (dragGhost != null && dragGhost.itemId() != null) {
            ctx.pushLayerZ(400.0f);
            ctx.drawItemIcon(dragGhost.itemId(), dragGhost.count(), (int) mouseX - 8, (int) mouseY - 8);
            ctx.popLayerZ();
        }

        // Layer 3: TOOLTIP
        Optional<String> tooltip = Optional.empty();
        for (int i = popups.size() - 1; i >= 0 && tooltip.isEmpty(); i--) {
            tooltip = popups.get(i).tooltipAt(mouseX, mouseY);
        }
        if (tooltip.isEmpty() && root != null) {
            tooltip = root.tooltipAt(mouseX, mouseY);
        }
        tooltip.ifPresent(text -> ctx.drawTooltip(text, (int) mouseX, (int) mouseY));
    }
}
