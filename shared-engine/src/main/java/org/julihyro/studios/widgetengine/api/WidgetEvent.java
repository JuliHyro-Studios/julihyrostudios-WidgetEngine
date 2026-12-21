package org.julihyro.studios.widgetengine.api;

public abstract class WidgetEvent {
    private boolean consumed;

    public boolean isConsumed() {
        return consumed;
    }

    public void consume() {
        this.consumed = true;
    }

    public static final class MouseClickEvent extends WidgetEvent {
        private final double x;
        private final double y;
        private final int button;

        public MouseClickEvent(double x, double y, int button) {
            this.x = x;
            this.y = y;
            this.button = button;
        }

        public double x() { return x; }
        public double y() { return y; }
        public int button() { return button; }
    }

    public static final class MouseReleaseEvent extends WidgetEvent {
        private final double x;
        private final double y;
        private final int button;

        public MouseReleaseEvent(double x, double y, int button) {
            this.x = x;
            this.y = y;
            this.button = button;
        }

        public double x() { return x; }
        public double y() { return y; }
        public int button() { return button; }
    }

    public static final class MouseDragEvent extends WidgetEvent {
        private final double x;
        private final double y;
        private final double deltaX;
        private final double deltaY;
        private final int button;

        public MouseDragEvent(double x, double y, double deltaX, double deltaY, int button) {
            this.x = x;
            this.y = y;
            this.deltaX = deltaX;
            this.deltaY = deltaY;
            this.button = button;
        }

        public double x() { return x; }
        public double y() { return y; }
        public double deltaX() { return deltaX; }
        public double deltaY() { return deltaY; }
        public int button() { return button; }
    }

    public static final class MouseScrollEvent extends WidgetEvent {
        private final double x;
        private final double y;
        private final double scrollDeltaY;

        public MouseScrollEvent(double x, double y, double scrollDeltaY) {
            this.x = x;
            this.y = y;
            this.scrollDeltaY = scrollDeltaY;
        }

        public double x() { return x; }
        public double y() { return y; }
        public double scrollDeltaY() { return scrollDeltaY; }
    }

    public static final class KeyPressEvent extends WidgetEvent {
        private final int keyCode;
        private final int scanCode;
        private final int modifiers;

        public KeyPressEvent(int keyCode, int scanCode, int modifiers) {
            this.keyCode = keyCode;
            this.scanCode = scanCode;
            this.modifiers = modifiers;
        }

        public int keyCode() { return keyCode; }
        public int scanCode() { return scanCode; }
        public int modifiers() { return modifiers; }
    }

    public static final class CharTypeEvent extends WidgetEvent {
        private final char character;
        private final int modifiers;

        public CharTypeEvent(char character, int modifiers) {
            this.character = character;
            this.modifiers = modifiers;
        }

        public char character() { return character; }
        public int modifiers() { return modifiers; }
    }
}
