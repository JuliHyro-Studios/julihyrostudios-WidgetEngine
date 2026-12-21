# 05 · Theming & Custom Widgets

## Custom Theme
Pass any `Theme` record to `super(title, myTheme)` in `WidgetEngineScreen`.
```java
Theme custom = new Theme(
        0xE6101218, // surfaceBase
        0xFF161922, // surfacePanel
        0xFF202534, // surfaceRaised
        0xFF0C0E13, // surfaceInput
        0xFF2A3142, // surfaceHover
        0xFF1D4ED8, // surfaceSelected
        0xFF334155, // borderSubtle
        0xFF64748B, // borderStrong
        0xFF3B82F6, // accent
        0xFF60A5FA, // accentHover
        0xFFFFFFFF, // accentText
        0xFFEF4444, // danger
        0xFFF59E0B, // warning
        0xFFF8FAFC, // textPrimary
        0xFFCBD5E1, // textSecondary
        0xFF94A3B8, // textMuted
        4,          // cornerRadius
        12          // lineHeight
);
```

## Writing a Custom Widget
Extend `AbstractWidget` and implement `measureInternal` and `render`:
```java
public final class ProgressBarWidget extends AbstractWidget {
    private double progress; // 0.0 .. 1.0

    public void setProgress(double progress) {
        this.progress = Math.max(0.0, Math.min(1.0, progress));
    }

    @Override
    protected Geometry.Size measureInternal(Geometry.Constraints constraints) {
        return new Geometry.Size(Math.min(constraints.maxWidth(), 120), 10);
    }

    @Override
    public void render(DrawContextPort ctx, Theme theme, double mouseX, double mouseY, float partialTick) {
        Geometry.Rect b = bounds();
        ctx.fillRoundedRect(b.x(), b.y(), b.width(), b.height(), 3, theme.surfaceInput());
        int fillW = (int) Math.round(b.width() * progress);
        if (fillW > 0) {
            ctx.fillRoundedRect(b.x(), b.y(), fillW, b.height(), 3, theme.accent());
        }
        ctx.drawRoundedBorder(b.x(), b.y(), b.width(), b.height(), 3, 1, theme.borderSubtle());
    }
}
```
