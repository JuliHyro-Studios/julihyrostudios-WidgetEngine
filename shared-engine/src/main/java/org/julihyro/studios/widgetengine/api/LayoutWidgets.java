package org.julihyro.studios.widgetengine.api;

import java.util.ArrayList;
import java.util.List;

public final class LayoutWidgets {
    private LayoutWidgets() {
    }

    public static class Column extends ContainerWidget {
        private Geometry.Alignment crossAlignment = Geometry.Alignment.STRETCH;

        public Column setCrossAlignment(Geometry.Alignment alignment) {
            this.crossAlignment = alignment == null ? Geometry.Alignment.STRETCH : alignment;
            return this;
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            Geometry.Constraints inner = constraints.deflate(padding);
            int maxW = 0;
            int totalH = 0;
            int visibleCount = 0;
            double totalFlex = 0.0;
            List<Widget> flexChildren = new ArrayList<>();

            for (Widget child : children) {
                if (!child.isVisible()) continue;
                visibleCount++;
                if (child instanceof AbstractWidget aw && aw.flexWeight() > 0) {
                    totalFlex += aw.flexWeight();
                    flexChildren.add(child);
                } else {
                    Geometry.Size s = child.measure(Geometry.Constraints.loose(inner.maxWidth(), inner.maxHeight()));
                    maxW = Math.max(maxW, s.width());
                    totalH += s.height();
                }
            }
            if (visibleCount > 1) {
                totalH += gap * (visibleCount - 1);
            }

            int remainingH = Math.max(0, inner.maxHeight() - totalH);
            if (totalFlex > 0 && inner.maxHeight() < Geometry.Constraints.INFINITY) {
                for (Widget child : flexChildren) {
                    double weight = ((AbstractWidget) child).flexWeight();
                    int allocH = (int) Math.floor(remainingH * (weight / totalFlex));
                    Geometry.Size s = child.measure(Geometry.Constraints.loose(inner.maxWidth(), allocH));
                    maxW = Math.max(maxW, s.width());
                    totalH += allocH;
                }
            }
            return new Geometry.Size(maxW + padding.horizontal(), totalH + padding.vertical());
        }

        @Override
        public void arrange(Geometry.Rect bounds) {
            super.arrange(bounds);
            Geometry.Rect inner = bounds.inset(padding);
            int fixedH = 0;
            int visibleCount = 0;
            double totalFlex = 0.0;

            for (Widget child : children) {
                if (!child.isVisible()) continue;
                visibleCount++;
                if (child instanceof AbstractWidget aw && aw.flexWeight() > 0) {
                    totalFlex += aw.flexWeight();
                } else {
                    fixedH += child.measure(Geometry.Constraints.loose(inner.width(), inner.height())).height();
                }
            }
            int gaps = visibleCount > 1 ? gap * (visibleCount - 1) : 0;
            int remainingH = Math.max(0, inner.height() - fixedH - gaps);

            int cursorY = inner.y();
            for (Widget child : children) {
                if (!child.isVisible()) continue;
                int h;
                if (child instanceof AbstractWidget aw && aw.flexWeight() > 0 && totalFlex > 0) {
                    h = (int) Math.floor(remainingH * (aw.flexWeight() / totalFlex));
                } else {
                    h = child.measure(Geometry.Constraints.loose(inner.width(), inner.height())).height();
                }
                int childW = crossAlignment == Geometry.Alignment.STRETCH
                        ? inner.width()
                        : Math.min(inner.width(), child.measure(Geometry.Constraints.loose(inner.width(), h)).width());
                int x = switch (crossAlignment) {
                    case CENTER -> inner.x() + (inner.width() - childW) / 2;
                    case END -> inner.right() - childW;
                    default -> inner.x();
                };
                child.arrange(new Geometry.Rect(x, cursorY, childW, h));
                cursorY += h + gap;
            }
        }
    }

    public static class Row extends ContainerWidget {
        private Geometry.Alignment crossAlignment = Geometry.Alignment.STRETCH;

        public Row setCrossAlignment(Geometry.Alignment alignment) {
            this.crossAlignment = alignment == null ? Geometry.Alignment.STRETCH : alignment;
            return this;
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            Geometry.Constraints inner = constraints.deflate(padding);
            int totalW = 0;
            int maxH = 0;
            int visibleCount = 0;
            double totalFlex = 0.0;
            List<Widget> flexChildren = new ArrayList<>();

            for (Widget child : children) {
                if (!child.isVisible()) continue;
                visibleCount++;
                if (child instanceof AbstractWidget aw && aw.flexWeight() > 0) {
                    totalFlex += aw.flexWeight();
                    flexChildren.add(child);
                } else {
                    Geometry.Size s = child.measure(Geometry.Constraints.loose(inner.maxWidth(), inner.maxHeight()));
                    totalW += s.width();
                    maxH = Math.max(maxH, s.height());
                }
            }
            if (visibleCount > 1) {
                totalW += gap * (visibleCount - 1);
            }

            int remainingW = Math.max(0, inner.maxWidth() - totalW);
            if (totalFlex > 0 && inner.maxWidth() < Geometry.Constraints.INFINITY) {
                for (Widget child : flexChildren) {
                    double weight = ((AbstractWidget) child).flexWeight();
                    int allocW = (int) Math.floor(remainingW * (weight / totalFlex));
                    Geometry.Size s = child.measure(Geometry.Constraints.loose(allocW, inner.maxHeight()));
                    totalW += allocW;
                    maxH = Math.max(maxH, s.height());
                }
            }
            return new Geometry.Size(totalW + padding.horizontal(), maxH + padding.vertical());
        }

        @Override
        public void arrange(Geometry.Rect bounds) {
            super.arrange(bounds);
            Geometry.Rect inner = bounds.inset(padding);
            int fixedW = 0;
            int visibleCount = 0;
            double totalFlex = 0.0;

            for (Widget child : children) {
                if (!child.isVisible()) continue;
                visibleCount++;
                if (child instanceof AbstractWidget aw && aw.flexWeight() > 0) {
                    totalFlex += aw.flexWeight();
                } else {
                    fixedW += child.measure(Geometry.Constraints.loose(inner.width(), inner.height())).width();
                }
            }
            int gaps = visibleCount > 1 ? gap * (visibleCount - 1) : 0;
            int remainingW = Math.max(0, inner.width() - fixedW - gaps);

            int cursorX = inner.x();
            for (Widget child : children) {
                if (!child.isVisible()) continue;
                int w;
                if (child instanceof AbstractWidget aw && aw.flexWeight() > 0 && totalFlex > 0) {
                    w = (int) Math.floor(remainingW * (aw.flexWeight() / totalFlex));
                } else {
                    w = child.measure(Geometry.Constraints.loose(inner.width(), inner.height())).width();
                }
                int childH = crossAlignment == Geometry.Alignment.STRETCH
                        ? inner.height()
                        : Math.min(inner.height(), child.measure(Geometry.Constraints.loose(w, inner.height())).height());
                int y = switch (crossAlignment) {
                    case CENTER -> inner.y() + (inner.height() - childH) / 2;
                    case END -> inner.bottom() - childH;
                    default -> inner.y();
                };
                child.arrange(new Geometry.Rect(cursorX, y, w, childH));
                cursorX += w + gap;
            }
        }
    }

    public static class Stack extends ContainerWidget {
        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            Geometry.Constraints inner = constraints.deflate(padding);
            int maxW = 0;
            int maxH = 0;
            for (Widget child : children) {
                if (!child.isVisible()) continue;
                Geometry.Size s = child.measure(inner);
                maxW = Math.max(maxW, s.width());
                maxH = Math.max(maxH, s.height());
            }
            return new Geometry.Size(maxW + padding.horizontal(), maxH + padding.vertical());
        }

        @Override
        public void arrange(Geometry.Rect bounds) {
            super.arrange(bounds);
            Geometry.Rect inner = bounds.inset(padding);
            for (Widget child : children) {
                if (child.isVisible()) {
                    child.arrange(inner);
                }
            }
        }
    }

    public static class Panel extends Stack {
        private Integer backgroundOverride;
        private Integer borderOverride;
        private int borderThickness = 1;

        public Panel setBackground(Integer argb) {
            this.backgroundOverride = argb;
            return this;
        }

        public Panel setBorder(Integer argb, int thickness) {
            this.borderOverride = argb;
            this.borderThickness = Math.max(0, thickness);
            return this;
        }

        @Override
        public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
            if (!isVisible()) return;
            Geometry.Rect b = bounds();
            int bg = backgroundOverride != null ? backgroundOverride : theme.surfacePanel();
            int border = borderOverride != null ? borderOverride : theme.borderSubtle();
            ctx.fillRoundedRect(b.x(), b.y(), b.width(), b.height(), theme.cornerRadius(), bg);
            if (borderThickness > 0) {
                ctx.drawRoundedBorder(b.x(), b.y(), b.width(), b.height(), theme.cornerRadius(), borderThickness, border);
            }
            super.render(ctx, theme, mouseX, mouseY, partialTick);
        }
    }

    public static class Spacer extends AbstractWidget {
        private final int preferredWidth;
        private final int preferredHeight;

        public Spacer(int preferredWidth, int preferredHeight) {
            this.preferredWidth = Math.max(0, preferredWidth);
            this.preferredHeight = Math.max(0, preferredHeight);
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            return new Geometry.Size(preferredWidth, preferredHeight);
        }

        @Override
        public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
            // Deliberately empty.
        }
    }
}
