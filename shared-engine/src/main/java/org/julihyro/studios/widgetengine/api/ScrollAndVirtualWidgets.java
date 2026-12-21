package org.julihyro.studios.widgetengine.api;

import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

public final class ScrollAndVirtualWidgets {
    private ScrollAndVirtualWidgets() {
    }

    public static class ScrollView extends ContainerWidget {
        private double scrollY = 0;
        private int contentHeight = 0;
        private boolean draggingThumb = false;
        private static final int SCROLLBAR_WIDTH = 6;

        public double scrollY() { return scrollY; }

        public void setScrollY(double value) {
            double maxScroll = Math.max(0, contentHeight - bounds().height());
            this.scrollY = Math.max(0, Math.min(maxScroll, value));
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            Geometry.Constraints childConstraints = Geometry.Constraints.loose(
                    Math.max(0, constraints.maxWidth() - SCROLLBAR_WIDTH),
                    Geometry.Constraints.INFINITY
            );
            int h = 0;
            int w = 0;
            for (Widget child : children) {
                if (!child.isVisible()) continue;
                Geometry.Size s = child.measure(childConstraints);
                h += s.height();
                w = Math.max(w, s.width());
            }
            return new Geometry.Size(Math.min(constraints.maxWidth(), w + SCROLLBAR_WIDTH), constraints.maxHeight());
        }

        @Override
        public void arrange(Geometry.Rect bounds) {
            super.arrange(bounds);
            int availW = Math.max(0, bounds.width() - SCROLLBAR_WIDTH);
            int y = bounds.y() - (int) Math.round(scrollY);
            int total = 0;
            for (Widget child : children) {
                if (!child.isVisible()) continue;
                int ch = child.measure(Geometry.Constraints.loose(availW, Geometry.Constraints.INFINITY)).height();
                child.arrange(new Geometry.Rect(bounds.x(), y, availW, ch));
                y += ch;
                total += ch;
            }
            contentHeight = total;
            setScrollY(scrollY);
        }

        @Override
        public boolean onMouseScroll(WidgetEvent.MouseScrollEvent event) {
            if (super.onMouseScroll(event)) return true;
            if (bounds().contains(event.x(), event.y()) && contentHeight > bounds().height()) {
                setScrollY(scrollY - event.scrollDeltaY() * 24.0);
                arrange(bounds());
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public boolean onMouseClick(WidgetEvent.MouseClickEvent event) {
            Geometry.Rect b = bounds();
            if (contentHeight > b.height() && event.x() >= b.right() - SCROLLBAR_WIDTH && b.contains(event.x(), event.y())) {
                draggingThumb = true;
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public boolean onMouseDrag(WidgetEvent.MouseDragEvent event) {
            if (!draggingThumb) return false;
            int vh = Math.max(1, bounds().height());
            double ratio = (double) contentHeight / vh;
            setScrollY(scrollY + event.deltaY() * ratio);
            arrange(bounds());
            event.consume();
            return true;
        }

        @Override
        public boolean onMouseRelease(WidgetEvent.MouseReleaseEvent event) {
            if (draggingThumb) {
                draggingThumb = false;
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public Widget hitTest(double x, double y) {
            if (!isVisible() || !isEnabled() || !bounds().contains(x, y)) {
                return null;
            }
            if (contentHeight > bounds().height() && x >= bounds().right() - SCROLLBAR_WIDTH) {
                return this;
            }
            return super.hitTest(x, y);
        }

        @Override
        public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
            if (!isVisible()) return;
            Geometry.Rect b = bounds();
            ctx.pushScissor(b);
            super.render(ctx, theme, mouseX, mouseY, partialTick);
            ctx.popScissor();

            if (contentHeight > b.height()) {
                int trackX = b.right() - SCROLLBAR_WIDTH;
                ctx.fillRect(trackX, b.y(), SCROLLBAR_WIDTH, b.height(), theme.surfaceInput());
                int thumbH = Math.max(20, (int) ((double) b.height() * b.height() / contentHeight));
                double maxScroll = Math.max(1, contentHeight - b.height());
                int thumbY = b.y() + (int) ((scrollY / maxScroll) * (b.height() - thumbH));
                ctx.fillRoundedRect(trackX, thumbY, SCROLLBAR_WIDTH, thumbH, 2, theme.borderStrong());
            }
        }
    }

    /**
     * Viewport-culled list capable of rendering 10,000+ recipes at high FPS.
     */
    public static class VirtualList<T> extends AbstractWidget {
        public interface RowRenderer<T> {
            void renderRow(DrawContextPort ctx, Theme theme, T item, int index, Geometry.Rect rowBounds, boolean selected, boolean hovered);
        }

        private List<T> items = Collections.emptyList();
        private int rowHeight;
        private double scrollY = 0;
        private int selectedIndex = -1;
        private boolean draggingThumb = false;
        private RowRenderer<T> renderer;
        private BiConsumer<T, Integer> onSelect;
        private int lastVisibleStart = 0;
        private int lastVisibleEnd = 0;
        private static final int SCROLLBAR_WIDTH = 6;

        public VirtualList(int rowHeight, RowRenderer<T> renderer) {
            this.rowHeight = Math.max(14, rowHeight);
            this.renderer = renderer;
            setFocusable(true);
        }

        public void setItems(List<T> items) {
            this.items = items == null ? Collections.emptyList() : items;
            setScrollY(scrollY);
        }

        public List<T> items() {
            return items;
        }

        public void setOnSelect(BiConsumer<T, Integer> onSelect) {
            this.onSelect = onSelect;
        }

        public int selectedIndex() { return selectedIndex; }

        public void setSelectedIndex(int index) {
            this.selectedIndex = index;
        }

        public double scrollY() { return scrollY; }

        public void setScrollY(double value) {
            int totalH = items.size() * rowHeight;
            double maxScroll = Math.max(0, totalH - bounds().height());
            this.scrollY = Math.max(0, Math.min(maxScroll, value));
        }

        public int lastVisibleStart() { return lastVisibleStart; }
        public int lastVisibleEnd() { return lastVisibleEnd; }

        public void updateVisibleWindow() {
            int vh = Math.max(0, bounds().height());
            if (items.isEmpty() || vh <= 0) {
                lastVisibleStart = 0;
                lastVisibleEnd = 0;
                return;
            }
            lastVisibleStart = Math.max(0, (int) Math.floor(scrollY / rowHeight));
            lastVisibleEnd = Math.min(items.size(), (int) Math.ceil((scrollY + vh) / rowHeight));
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            return new Geometry.Size(constraints.maxWidth(), constraints.maxHeight());
        }

        @Override
        public boolean onMouseScroll(WidgetEvent.MouseScrollEvent event) {
            int totalH = items.size() * rowHeight;
            if (bounds().contains(event.x(), event.y()) && totalH > bounds().height()) {
                setScrollY(scrollY - event.scrollDeltaY() * rowHeight * 2.0);
                updateVisibleWindow();
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public boolean onMouseClick(WidgetEvent.MouseClickEvent event) {
            Geometry.Rect b = bounds();
            if (!b.contains(event.x(), event.y()) || event.button() != 0) return false;
            int totalH = items.size() * rowHeight;
            if (totalH > b.height() && event.x() >= b.right() - SCROLLBAR_WIDTH) {
                draggingThumb = true;
                event.consume();
                return true;
            }
            double localY = event.y() - b.y() + scrollY;
            int index = (int) Math.floor(localY / rowHeight);
            if (index >= 0 && index < items.size()) {
                selectedIndex = index;
                if (onSelect != null) {
                    onSelect.accept(items.get(index), index);
                }
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public boolean onMouseDrag(WidgetEvent.MouseDragEvent event) {
            if (!draggingThumb) return false;
            int totalH = items.size() * rowHeight;
            int vh = Math.max(1, bounds().height());
            double ratio = (double) totalH / vh;
            setScrollY(scrollY + event.deltaY() * ratio);
            updateVisibleWindow();
            event.consume();
            return true;
        }

        @Override
        public boolean onMouseRelease(WidgetEvent.MouseReleaseEvent event) {
            if (draggingThumb) {
                draggingThumb = false;
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
            if (!isVisible()) return;
            Geometry.Rect b = bounds();
            updateVisibleWindow();
            int totalH = items.size() * rowHeight;
            int contentW = Math.max(0, b.width() - (totalH > b.height() ? SCROLLBAR_WIDTH + 2 : 0));

            ctx.pushScissor(b);
            for (int i = lastVisibleStart; i < lastVisibleEnd; i++) {
                int ry = b.y() + i * rowHeight - (int) Math.round(scrollY);
                Geometry.Rect rowBounds = new Geometry.Rect(b.x(), ry, contentW, rowHeight);
                boolean selected = i == selectedIndex;
                boolean hovered = rowBounds.contains(mouseX, mouseY);
                if (renderer != null) {
                    renderer.renderRow(ctx, theme, items.get(i), i, rowBounds, selected, hovered);
                }
            }
            ctx.popScissor();

            if (totalH > b.height()) {
                int trackX = b.right() - SCROLLBAR_WIDTH;
                ctx.fillRect(trackX, b.y(), SCROLLBAR_WIDTH, b.height(), theme.surfaceInput());
                int thumbH = Math.max(20, (int) ((double) b.height() * b.height() / totalH));
                double maxScroll = Math.max(1, totalH - b.height());
                int thumbY = b.y() + (int) ((scrollY / maxScroll) * (b.height() - thumbH));
                ctx.fillRoundedRect(trackX, thumbY, SCROLLBAR_WIDTH, thumbH, 2, theme.borderStrong());
            }
        }
    }
}
