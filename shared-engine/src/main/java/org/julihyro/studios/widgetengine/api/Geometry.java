package org.julihyro.studios.widgetengine.api;

public final class Geometry {
    private Geometry() {
    }

    public record Size(int width, int height) {
        public static final Size ZERO = new Size(0, 0);

        public Size clamp(Constraints c) {
            int w = Math.max(c.minWidth(), Math.min(c.maxWidth(), width));
            int h = Math.max(c.minHeight(), Math.min(c.maxHeight(), height));
            return new Size(w, h);
        }
    }

    public record Rect(int x, int y, int width, int height) {
        public static final Rect EMPTY = new Rect(0, 0, 0, 0);

        public int right() {
            return x + Math.max(0, width);
        }

        public int bottom() {
            return y + Math.max(0, height);
        }

        public boolean isEmpty() {
            return width <= 0 || height <= 0;
        }

        public boolean contains(double px, double py) {
            return !isEmpty() && px >= x && px < right() && py >= y && py < bottom();
        }

        public Rect intersect(Rect other) {
            int nx = Math.max(this.x, other.x);
            int ny = Math.max(this.y, other.y);
            int nr = Math.min(this.right(), other.right());
            int nb = Math.min(this.bottom(), other.bottom());
            if (nr <= nx || nb <= ny) {
                return EMPTY;
            }
            return new Rect(nx, ny, nr - nx, nb - ny);
        }

        public Rect inset(Padding p) {
            int nw = Math.max(0, width - p.horizontal());
            int nh = Math.max(0, height - p.vertical());
            return new Rect(x + p.left(), y + p.top(), nw, nh);
        }
    }

    public record Padding(int top, int right, int bottom, int left) {
        public static final Padding ZERO = new Padding(0, 0, 0, 0);

        public static Padding all(int value) {
            return new Padding(value, value, value, value);
        }

        public static Padding symmetric(int vertical, int horizontal) {
            return new Padding(vertical, horizontal, vertical, horizontal);
        }

        public int horizontal() {
            return left + right;
        }

        public int vertical() {
            return top + bottom;
        }
    }

    public record Constraints(int minWidth, int maxWidth, int minHeight, int maxHeight) {
        public static final int INFINITY = 1_000_000;

        public static Constraints loose(int maxWidth, int maxHeight) {
            return new Constraints(0, Math.max(0, maxWidth), 0, Math.max(0, maxHeight));
        }

        public static Constraints tight(int width, int height) {
            int w = Math.max(0, width);
            int h = Math.max(0, height);
            return new Constraints(w, w, h, h);
        }

        public Constraints deflate(Padding p) {
            int nMinW = Math.max(0, minWidth - p.horizontal());
            int nMaxW = maxWidth >= INFINITY ? INFINITY : Math.max(nMinW, maxWidth - p.horizontal());
            int nMinH = Math.max(0, minHeight - p.vertical());
            int nMaxH = maxHeight >= INFINITY ? INFINITY : Math.max(nMinH, maxHeight - p.vertical());
            return new Constraints(nMinW, nMaxW, nMinH, nMaxH);
        }
    }

    public enum Alignment {
        START, CENTER, END, STRETCH
    }

    public enum Layer {
        BASE, POPUP, TOOLTIP
    }
}
