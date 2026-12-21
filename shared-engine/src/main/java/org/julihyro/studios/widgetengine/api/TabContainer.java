package org.julihyro.studios.widgetengine.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Multi-tab container that lazily builds tab content and preserves independent widget state per tab.
 */
public class TabContainer extends AbstractWidget {
    public static final class Tab {
        private final String id;
        private final String title;
        private final Supplier<Widget> builder;
        private Widget instance;

        Tab(String id, String title, Supplier<Widget> builder) {
            this.id = id;
            this.title = title;
            this.builder = builder;
        }

        public String id() { return id; }
        public String title() { return title; }

        public Widget widget() {
            if (instance == null) {
                instance = builder.get();
            }
            return instance;
        }

        public boolean isBuilt() {
            return instance != null;
        }
    }

    private final List<Tab> tabs = new ArrayList<>();
    private int activeIndex = 0;
    private int tabBarHeight = 28;

    public TabContainer addTab(String id, String title, Supplier<Widget> contentBuilder) {
        tabs.add(new Tab(id, title, contentBuilder));
        return this;
    }

    public List<Tab> tabs() {
        return List.copyOf(tabs);
    }

    public int activeIndex() {
        return activeIndex;
    }

    public Tab activeTab() {
        if (tabs.isEmpty()) return null;
        return tabs.get(Math.max(0, Math.min(tabs.size() - 1, activeIndex)));
    }

    public void selectTab(int index) {
        if (index >= 0 && index < tabs.size()) {
            this.activeIndex = index;
            if (!bounds().isEmpty()) {
                arrange(bounds());
            }
        }
    }

    @Override
    protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
        return new Geometry.Size(constraints.maxWidth(), constraints.maxHeight());
    }

    @Override
    public void arrange(Geometry.Rect bounds) {
        super.arrange(bounds);
        Tab active = activeTab();
        if (active != null) {
            Geometry.Rect content = new Geometry.Rect(
                    bounds.x(),
                    bounds.y() + tabBarHeight,
                    bounds.width(),
                    Math.max(0, bounds.height() - tabBarHeight)
            );
            Widget w = active.widget();
            w.measure(Geometry.Constraints.tight(content.width(), content.height()));
            w.arrange(content);
        }
    }

    @Override
    public Widget hitTest(double x, double y) {
        if (!isVisible() || !isEnabled() || !bounds().contains(x, y)) {
            return null;
        }
        if (y < bounds().y() + tabBarHeight) {
            return this;
        }
        Tab active = activeTab();
        if (active != null && active.isBuilt()) {
            Widget hit = active.widget().hitTest(x, y);
            if (hit != null) return hit;
        }
        return this;
    }

    @Override
    public Optional<String> tooltipAt(double mouseX, double mouseY) {
        Tab active = activeTab();
        if (active != null && active.isBuilt()) {
            return active.widget().tooltipAt(mouseX, mouseY);
        }
        return Optional.empty();
    }

    @Override
    public boolean onMouseClick(WidgetEvent.MouseClickEvent event) {
        Geometry.Rect b = bounds();
        if (event.button() == 0 && b.contains(event.x(), event.y()) && event.y() < b.y() + tabBarHeight) {
            int cursorX = b.x();
            for (int i = 0; i < tabs.size(); i++) {
                int w = Math.max(76, tabs.get(i).title().length() * 6 + 24);
                if (event.x() >= cursorX && event.x() < cursorX + w) {
                    selectTab(i);
                    event.consume();
                    return true;
                }
                cursorX += w + 4;
            }
        }
        return false;
    }

    @Override
    public boolean onMouseScroll(WidgetEvent.MouseScrollEvent event) {
        Tab active = activeTab();
        if (active != null && active.isBuilt()) {
            return active.widget().onMouseScroll(event) || event.isConsumed();
        }
        return false;
    }

    @Override
    public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
        if (!isVisible()) return;
        Geometry.Rect b = bounds();
        int cursorX = b.x();
        for (int i = 0; i < tabs.size(); i++) {
            Tab tab = tabs.get(i);
            int w = Math.max(76, ctx.measureTextWidth(tab.title()) + 24);
            boolean active = i == activeIndex;
            int bg = active ? theme.surfaceRaised() : theme.surfaceInput();
            int border = active ? theme.accent() : theme.borderSubtle();
            int fg = active ? theme.textPrimary() : theme.textMuted();

            ctx.fillRoundedRect(cursorX, b.y(), w, tabBarHeight - 2, theme.cornerRadius(), bg);
            ctx.drawRoundedBorder(cursorX, b.y(), w, tabBarHeight - 2, theme.cornerRadius(), 1, border);
            int tx = cursorX + (w - ctx.measureTextWidth(tab.title())) / 2;
            int ty = b.y() + Math.max(2, (tabBarHeight - 2 - ctx.fontHeight()) / 2);
            ctx.drawText(tab.title(), tx, ty, fg, false);
            cursorX += w + 4;
        }

        Tab active = activeTab();
        if (active != null) {
            active.widget().render(ctx, theme, mouseX, mouseY, partialTick);
        }
    }
}
