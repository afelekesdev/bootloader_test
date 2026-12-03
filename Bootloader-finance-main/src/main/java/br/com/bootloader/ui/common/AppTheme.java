package br.com.bootloader.ui.common;

import java.awt.Color;
import java.awt.Font;

/**
 * Cores compartilhadas pela interface Swing.
 */
public final class AppTheme {

    private static final Color LIGHT_NAVY = new Color(10, 35, 28);
    private static final Color LIGHT_GREEN_ACCENT = new Color(20, 125, 82);
    private static final Color LIGHT_GREEN_SURFACE = new Color(229, 245, 237);
    private static final Color LIGHT_BACKGROUND = new Color(246, 248, 247);
    private static final Color LIGHT_TEXT = new Color(35, 48, 43);
    private static final Color LIGHT_MUTED = new Color(119, 133, 126);

    private static final Color DARK_NAVY = new Color(17, 27, 23);
    private static final Color DARK_GREEN_ACCENT = new Color(77, 190, 137);
    private static final Color DARK_PRIMARY_BUTTON = new Color(29, 123, 81);
    private static final Color DARK_GREEN_SURFACE = new Color(43, 58, 50);
    private static final Color DARK_BACKGROUND = new Color(24, 29, 26);
    private static final Color DARK_TEXT = new Color(235, 240, 237);
    private static final Color DARK_MUTED = new Color(160, 176, 166);

    public static Color NAVY = LIGHT_NAVY;
    public static Color GREEN = LIGHT_GREEN_ACCENT;
    public static Color PRIMARY_BUTTON = LIGHT_GREEN_ACCENT;
    public static Color LIGHT_GREEN = LIGHT_GREEN_SURFACE;
    public static Color BG = LIGHT_BACKGROUND;
    public static Color TEXT = LIGHT_TEXT;
    public static Color MUTED = LIGHT_MUTED;
    public static Color SURFACE = Color.WHITE;
    public static Color BORDER = new Color(230, 236, 232);
    public static Color GRID = new Color(235, 240, 237);
    public static Color CHART_LABEL = new Color(130, 145, 137);
    public static Color INVESTMENT_LINE = new Color(153, 169, 160);

    private static boolean darkMode;
    private static float fontScale = 1.0f;

    private AppTheme() {}

    public static void setDarkMode(boolean enabled) {
        darkMode = enabled;
        NAVY = enabled ? DARK_NAVY : LIGHT_NAVY;
        GREEN = enabled ? DARK_GREEN_ACCENT : LIGHT_GREEN_ACCENT;
        PRIMARY_BUTTON = enabled ? DARK_PRIMARY_BUTTON : LIGHT_GREEN_ACCENT;
        LIGHT_GREEN = enabled ? DARK_GREEN_SURFACE : LIGHT_GREEN_SURFACE;
        BG = enabled ? DARK_BACKGROUND : LIGHT_BACKGROUND;
        TEXT = enabled ? DARK_TEXT : LIGHT_TEXT;
        MUTED = enabled ? DARK_MUTED : LIGHT_MUTED;
        SURFACE = enabled ? new Color(37, 44, 40) : Color.WHITE;
        BORDER = enabled ? new Color(58, 66, 60) : new Color(230, 236, 232);
        GRID = enabled ? new Color(48, 56, 51) : new Color(235, 240, 237);
        CHART_LABEL = enabled ? new Color(155, 169, 159) : new Color(130, 145, 137);
        INVESTMENT_LINE = enabled ? new Color(130, 148, 136) : new Color(153, 169, 160);
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void setFontScale(float scale) {
        fontScale = scale;
    }

    public static Font scaleFont(Font font) {
        return font.deriveFont(font.getSize2D() * fontScale);
    }

    public static Color backgroundFor(Color color) {
        if (color == null) {
            return null;
        }
        if (color.equals(Color.WHITE)) {
            return SURFACE;
        }
        if (darkMode && color.equals(LIGHT_GREEN_ACCENT)) {
            return DARK_PRIMARY_BUTTON;
        }
        if (!darkMode && color.equals(DARK_PRIMARY_BUTTON)) {
            return LIGHT_GREEN_ACCENT;
        }
        if (!darkMode && color.equals(new Color(37, 44, 40))) {
            return Color.WHITE;
        }
        return mapPaletteColor(color);
    }

    public static Color foregroundFor(Color color) {
        if (color == null || color.equals(Color.WHITE)) {
            return color;
        }
        if (darkMode && color.equals(DARK_TEXT)) {
            return DARK_TEXT;
        }
        if (!darkMode && color.equals(LIGHT_TEXT)) {
            return LIGHT_TEXT;
        }
        return mapPaletteColor(color);
    }

    public static Color borderFor(Color color) {
        if (color == null) {
            return null;
        }
        if (color.equals(new Color(230, 236, 232))) {
            return BORDER;
        }
        if (color.equals(new Color(202, 220, 210))) {
            return darkMode ? new Color(69, 84, 74) : color;
        }
        if (color.equals(new Color(222, 231, 226))) {
            return darkMode ? new Color(68, 77, 71) : color;
        }
        if (!darkMode && color.equals(new Color(58, 66, 60))) {
            return new Color(230, 236, 232);
        }
        if (!darkMode && color.equals(new Color(69, 84, 74))) {
            return new Color(202, 220, 210);
        }
        if (!darkMode && color.equals(new Color(68, 77, 71))) {
            return new Color(222, 231, 226);
        }
        return mapPaletteColor(color);
    }

    public static String toHex(Color color) {
        return String.format("#%02x%02x%02x",
                color.getRed(), color.getGreen(), color.getBlue());
    }

    private static Color mapPaletteColor(Color color) {
        if (darkMode) {
            if (color.equals(LIGHT_NAVY)) return DARK_NAVY;
            if (color.equals(LIGHT_GREEN_ACCENT)) return DARK_GREEN_ACCENT;
            if (color.equals(LIGHT_GREEN_SURFACE)) return DARK_GREEN_SURFACE;
            if (color.equals(LIGHT_BACKGROUND)) return DARK_BACKGROUND;
            if (color.equals(LIGHT_TEXT)) return DARK_TEXT;
            if (color.equals(LIGHT_MUTED)) return DARK_MUTED;
            if (color.equals(new Color(145, 177, 161))) return new Color(151, 177, 164);
            if (color.equals(new Color(124, 157, 141))) return new Color(143, 169, 153);
            if (color.equals(new Color(24, 57, 45))) return new Color(28, 43, 35);
            if (color.equals(new Color(185, 207, 195))) return new Color(182, 199, 188);
            if (color.equals(new Color(105, 139, 122))) return new Color(138, 164, 149);
            if (color.equals(new Color(210, 235, 220))) return new Color(50, 69, 58);
            if (color.equals(new Color(74, 91, 82))) return new Color(190, 201, 194);
            if (color.equals(new Color(250, 252, 251))) return new Color(31, 37, 33);
            if (color.equals(new Color(240, 245, 242))) return new Color(46, 53, 49);
            if (color.equals(new Color(232, 238, 234))) return new Color(58, 66, 61);
            if (color.equals(new Color(235, 240, 237))) return GRID;
            if (color.equals(new Color(230, 236, 232))) return BORDER;
            if (color.equals(new Color(202, 220, 210))) return new Color(69, 84, 74);
            if (color.equals(new Color(222, 231, 226))) return new Color(68, 77, 71);
            if (color.equals(new Color(130, 145, 137))) return CHART_LABEL;
            if (color.equals(new Color(153, 169, 160))) return INVESTMENT_LINE;
            if (color.equals(new Color(119, 133, 126))) return MUTED;
        } else {
            if (color.equals(DARK_NAVY)) return LIGHT_NAVY;
            if (color.equals(DARK_GREEN_ACCENT)) return LIGHT_GREEN_ACCENT;
            if (color.equals(DARK_PRIMARY_BUTTON)) return LIGHT_GREEN_ACCENT;
            if (color.equals(DARK_GREEN_SURFACE)) return LIGHT_GREEN_SURFACE;
            if (color.equals(DARK_BACKGROUND)) return LIGHT_BACKGROUND;
            if (color.equals(DARK_TEXT)) return LIGHT_TEXT;
            if (color.equals(DARK_MUTED)) return LIGHT_MUTED;
            if (color.equals(SURFACE)) return Color.WHITE;
            if (color.equals(new Color(58, 66, 60))) return new Color(230, 236, 232);
            if (color.equals(new Color(69, 84, 74))) return new Color(202, 220, 210);
            if (color.equals(new Color(68, 77, 71))) return new Color(222, 231, 226);
            if (color.equals(new Color(151, 177, 164))) return new Color(145, 177, 161);
            if (color.equals(new Color(143, 169, 153))) return new Color(124, 157, 141);
            if (color.equals(new Color(28, 43, 35))) return new Color(24, 57, 45);
            if (color.equals(new Color(182, 199, 188))) return new Color(185, 207, 195);
            if (color.equals(new Color(138, 164, 149))) return new Color(105, 139, 122);
            if (color.equals(new Color(50, 69, 58))) return new Color(210, 235, 220);
            if (color.equals(new Color(190, 201, 194))) return new Color(74, 91, 82);
            if (color.equals(new Color(31, 37, 33))) return new Color(250, 252, 251);
            if (color.equals(new Color(46, 53, 49))) return new Color(240, 245, 242);
            if (color.equals(new Color(58, 66, 61))) return new Color(232, 238, 234);
            if (color.equals(new Color(48, 56, 51))) return new Color(235, 240, 237);
            if (color.equals(GRID)) return new Color(235, 240, 237);
            if (color.equals(CHART_LABEL)) return new Color(130, 145, 137);
            if (color.equals(INVESTMENT_LINE)) return new Color(153, 169, 160);
        }
        return color;
    }
}
