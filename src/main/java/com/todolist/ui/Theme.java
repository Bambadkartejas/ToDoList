package com.todolist.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Set;

/**
 * Shared design tokens matching the clean white + #4885ED blue aesthetic
 * of naemazam/Advance-To-Do-App.
 */
public final class Theme {

    private Theme() {}

    // Palette
    public static final Color BG_WHITE = new Color(0xFF, 0xFF, 0xFF);
    public static final Color SURFACE = new Color(0xF6, 0xF8, 0xFC);
    public static final Color CARD_BG = new Color(0xFF, 0xFF, 0xFF);
    public static final Color CARD_HOVER = new Color(0xFA, 0xFC, 0xFF);
    public static final Color CARD_SHADOW = new Color(0x1E, 0x3A, 0x6E, 0x16);

    public static final Color PRIMARY = new Color(0x48, 0x85, 0xED);       // #4885ED from ref colors.xml
    public static final Color PRIMARY_HOVER = new Color(0x35, 0x70, 0xD4);
    public static final Color PRIMARY_PRESSED = new Color(0x2B, 0x5E, 0xB8);
    public static final Color PRIMARY_SOFT = new Color(0xEA, 0xF1, 0xFD);

    public static final Color TEXT_PRIMARY = new Color(0x1A, 0x22, 0x30);
    public static final Color TEXT_SECONDARY = new Color(0x5E, 0x6B, 0x80);
    public static final Color TEXT_MUTED = new Color(0x8D, 0x99, 0xAE);

    public static final Color BORDER = new Color(0xDC, 0xE3, 0xEE);
    public static final Color DIVIDER = new Color(0xE8, 0xED, 0xF5);

    public static final Color SUCCESS = new Color(0x1E, 0x8E, 0x5A);
    public static final Color SUCCESS_BG = new Color(0xE6, 0xF6, 0xEE);
    public static final Color OVERDUE = new Color(0xC9, 0x3B, 0x3B);
    public static final Color OVERDUE_BG = new Color(0xFD, 0xEB, 0xEB);
    public static final Color UPCOMING = new Color(0x3A, 0x6F, 0xC9);
    public static final Color UPCOMING_BG = new Color(0xEA, 0xF1, 0xFD);
    public static final Color EVENT_TEXT = new Color(0x6C, 0x50, 0xC4);
    public static final Color EVENT_BG = new Color(0xF1, 0xEC, 0xFC);

    private static final String FONT_FAMILY = resolveFontFamily();

    private static String resolveFontFamily() {
        Set<String> available = Set.of(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String preferred : new String[]{"Nunito", "Segoe UI", "Inter", "Roboto", "Arial"}) {
            if (available.contains(preferred)) {
                return preferred;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FONT_FAMILY, style, Math.round(size));
    }

    public static Font regular(float size) {
        return font(Font.PLAIN, size);
    }

    public static Font bold(float size) {
        return font(Font.BOLD, size);
    }

    public static void enableQuality(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
}
