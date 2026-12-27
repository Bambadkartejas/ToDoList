package com.todolist.ui.components;

import com.todolist.ui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/**
 * Container panel painted with rounded corners, crisp hairline border,
 * and an optional soft drop shadow resembling Material CardView.
 */
public class RoundedPanel extends JPanel {

    private int radius = 14;
    private int shadowSize = 4;
    private Color fillColor = Theme.CARD_BG;
    private Color borderColor = Theme.DIVIDER;
    private boolean showShadow = true;

    public RoundedPanel() {
        setOpaque(false);
    }

    public RoundedPanel(int radius, boolean showShadow) {
        this.radius = radius;
        this.showShadow = showShadow;
        this.shadowSize = showShadow ? 4 : 0;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    public void setShowShadow(boolean showShadow) {
        this.showShadow = showShadow;
        this.shadowSize = showShadow ? 4 : 0;
        repaint();
    }

    @Override
    public Insets getInsets() {
        Insets base = super.getInsets();
        return base;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.enableQuality(g2);

        int w = getWidth();
        int h = getHeight();
        int s = showShadow ? shadowSize : 0;
        int arc = radius * 2;

        if (showShadow && s > 0) {
            for (int i = s; i >= 1; i--) {
                int alpha = Math.max(4, 18 - i * 3);
                g2.setColor(new Color(0x1E, 0x3A, 0x6E, alpha));
                g2.fillRoundRect(i, i + 1, w - i * 2, h - i * 2 - 1, arc, arc);
            }
        }

        g2.setColor(fillColor);
        g2.fillRoundRect(s, s - 1 < 0 ? 0 : s - 1, w - s * 2, h - s * 2, arc, arc);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(s, s - 1 < 0 ? 0 : s - 1, w - s * 2 - 1, h - s * 2 - 1, arc, arc);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
