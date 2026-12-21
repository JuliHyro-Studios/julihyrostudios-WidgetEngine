package org.julihyro.studios.widgetengine.api;

import java.util.function.Consumer;

public final class BasicWidgets {
    private BasicWidgets() {
    }

    public static class Label extends AbstractWidget {
        private String text;
        private Integer colorOverride;
        private boolean shadow = false;

        public Label(String text) {
            this.text = text == null ? "" : text;
        }

        public String text() { return text; }

        public Label setText(String text) {
            this.text = text == null ? "" : text;
            return this;
        }

        public Label setColor(Integer argb) {
            this.colorOverride = argb;
            return this;
        }

        public Label setShadow(boolean shadow) {
            this.shadow = shadow;
            return this;
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            int approxW = text.length() * 6 + 2;
            return new Geometry.Size(approxW, 12);
        }

        @Override
        public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
            if (!isVisible()) return;
            int color = colorOverride != null ? colorOverride : theme.textPrimary();
            Geometry.Rect b = bounds();
            int y = b.y() + Math.max(0, (b.height() - ctx.fontHeight()) / 2);
            ctx.drawText(text, b.x(), y, color, shadow);
        }
    }

    public static class Button extends AbstractWidget {
        private String label;
        private Runnable onClick;
        private boolean primary;
        private int preferredWidth;
        private int preferredHeight;

        public Button(String label, Runnable onClick) {
            this.label = label == null ? "" : label;
            this.onClick = onClick;
            this.preferredWidth = Math.max(56, this.label.length() * 6 + 20);
            this.preferredHeight = 24;
            setFocusable(true);
        }

        public Button setPrimary(boolean primary) {
            this.primary = primary;
            return this;
        }

        public Button setPreferredSize(int width, int height) {
            this.preferredWidth = Math.max(20, width);
            this.preferredHeight = Math.max(16, height);
            return this;
        }

        public String label() { return label; }

        public void setLabel(String label) {
            this.label = label == null ? "" : label;
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            return new Geometry.Size(preferredWidth, preferredHeight);
        }

        @Override
        public boolean onMouseClick(WidgetEvent.MouseClickEvent event) {
            if (isEnabled() && event.button() == 0 && bounds().contains(event.x(), event.y())) {
                if (onClick != null) {
                    onClick.run();
                }
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
            if (!isVisible()) return;
            Geometry.Rect b = bounds();
            boolean hovered = isEnabled() && b.contains(mouseX, mouseY);
            int bg = primary
                    ? (hovered ? theme.accentHover() : theme.accent())
                    : (hovered ? theme.surfaceHover() : theme.surfaceRaised());
            int fg = primary ? theme.accentText() : (isEnabled() ? theme.textPrimary() : theme.textMuted());
            int border = primary ? theme.accent() : (hovered ? theme.borderStrong() : theme.borderSubtle());

            ctx.fillRoundedRect(b.x(), b.y(), b.width(), b.height(), theme.cornerRadius(), bg);
            ctx.drawRoundedBorder(b.x(), b.y(), b.width(), b.height(), theme.cornerRadius(), 1, border);

            int textW = ctx.measureTextWidth(label);
            int tx = b.x() + Math.max(4, (b.width() - textW) / 2);
            int ty = b.y() + Math.max(2, (b.height() - ctx.fontHeight()) / 2);
            ctx.drawText(label, tx, ty, fg, false);
        }
    }

    public static class TextInput extends AbstractWidget {
        private String value = "";
        private String placeholder = "";
        private int preferredHeight = 24;
        private int maxLength = 128;
        private Consumer<String> onChanged;

        public TextInput(String placeholder) {
            this.placeholder = placeholder == null ? "" : placeholder;
            setFocusable(true);
        }

        public String value() { return value; }

        public TextInput setValue(String value) {
            this.value = value == null ? "" : value;
            return this;
        }

        public TextInput setOnChanged(Consumer<String> onChanged) {
            this.onChanged = onChanged;
            return this;
        }

        public TextInput setMaxLength(int maxLength) {
            this.maxLength = Math.max(1, maxLength);
            return this;
        }

        @Override
        protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
            int w = Math.min(constraints.maxWidth(), Math.max(120, constraints.minWidth()));
            return new Geometry.Size(w, preferredHeight);
        }

        @Override
        public boolean onMouseClick(WidgetEvent.MouseClickEvent event) {
            if (isEnabled() && event.button() == 0 && bounds().contains(event.x(), event.y())) {
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public boolean onCharType(WidgetEvent.CharTypeEvent event) {
            if (!isFocused() || !isEnabled()) return false;
            char c = event.character();
            if (c >= 32 && c != 127 && value.length() < maxLength) {
                value = value + c;
                if (onChanged != null) onChanged.accept(value);
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public boolean onKeyPress(WidgetEvent.KeyPressEvent event) {
            if (!isFocused() || !isEnabled()) return false;
            // GLFW_KEY_BACKSPACE = 259
            if (event.keyCode() == 259 && !value.isEmpty()) {
                value = value.substring(0, value.length() - 1);
                if (onChanged != null) onChanged.accept(value);
                event.consume();
                return true;
            }
            return false;
        }

        @Override
        public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
            if (!isVisible()) return;
            Geometry.Rect b = bounds();
            int border = isFocused() ? theme.accent() : theme.borderSubtle();
            ctx.fillRoundedRect(b.x(), b.y(), b.width(), b.height(), theme.cornerRadius(), theme.surfaceInput());
            ctx.drawRoundedBorder(b.x(), b.y(), b.width(), b.height(), theme.cornerRadius(), 1, border);

            String shown = value.isEmpty() ? placeholder : (isFocused() ? value + "_" : value);
            int color = value.isEmpty() ? theme.textMuted() : theme.textPrimary();
            int ty = b.y() + Math.max(2, (b.height() - ctx.fontHeight()) / 2);

            ctx.pushScissor(b.inset(Geometry.Padding.symmetric(2, 6)));
            ctx.drawText(shown, b.x() + 6, ty, color, false);
            ctx.popScissor();
        }
    }
}
