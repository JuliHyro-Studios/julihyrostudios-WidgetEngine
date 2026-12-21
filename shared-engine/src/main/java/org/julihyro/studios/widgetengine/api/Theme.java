package org.julihyro.studios.widgetengine.api;

public record Theme(
        int surfaceBase,
        int surfacePanel,
        int surfaceRaised,
        int surfaceInput,
        int surfaceHover,
        int surfaceSelected,
        int borderSubtle,
        int borderStrong,
        int accent,
        int accentHover,
        int accentText,
        int danger,
        int warning,
        int textPrimary,
        int textSecondary,
        int textMuted,
        int cornerRadius,
        int lineHeight
) {
    public static Theme julihyroDark() {
        return new Theme(
                0xE60F172A, // surfaceBase
                0xFF111827, // surfacePanel
                0xFF1E293B, // surfaceRaised
                0xFF0B1220, // surfaceInput
                0xFF273449, // surfaceHover
                0xFF065F46, // surfaceSelected
                0xFF334155, // borderSubtle
                0xFF475569, // borderStrong
                0xFF10B981, // accent
                0xFF34D399, // accentHover
                0xFF052E16, // accentText
                0xFFEF4444, // danger
                0xFFFBBF24, // warning
                0xFFF8FAFC, // textPrimary
                0xFFCBD5E1, // textSecondary
                0xFF94A3B8, // textMuted
                4,
                12
        );
    }
}
