package com.todolist.ui.components;

import com.todolist.ui.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Crisp rounded button supporting primary (solid blue), secondary (outlined),
 * subtle chip, and ghost text variants.
 */
public class RoundedButton extends JButton {

    public enum Style {
        PRIMARY,
        SECONDARY,
        GHOST,
        CHIP
    }

    private final Style style;
    private int cornerRadius = 22;
    private boolean hovered;
    private boolean pressed;
    private boolean active;

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(style == Style.CHIP ? Theme.bold(12f) : Theme.bold(14f));
        setMargin(style == Style.CHIP ? new Insets(6, 14, 6, 14) : new Insets(10, 22, 10, 22));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public RoundedButton cornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
        return this;
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets m = getMargin();
        int width = fm.stringWidth(getText()) + m.left + m.right;
        int height = fm.getHeight() + m.top + m.bottom;
        return new Dimension(width, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.enableQuality(g2);

        int w = getWidth();
        int h = getHeight();
        int arc = Math.min(cornerRadius * 2, h);

        Color bg = null;
        Color fg = Theme.TEXT_PRIMARY;
        Color border = null;

        switch (style) {
            case PRIMARY -> {
                if (!isEnabled()) {
                    bg = Theme.BORDER;
                    fg = Theme.TEXT_MUTED;
                } else if (pressed) {
                    bg = Theme.PRIMARY_PRESSED;
                    fg = Color.WHITE;
                } else if (hovered) {
                    bg = Theme.PRIMARY_HOVER;
                    fg = Color.WHITE;
                } else {
                    bg = Theme.PRIMARY;
                    fg = Color.WHITE;
                }
            }
            case SECONDARY -> {
                bg = pressed ? Theme.PRIMARY_SOFT : (hovered ? Theme.SURFACE : Theme.BG_WHITE);
                border = hovered ? Theme.PRIMARY : Theme.BORDER;
                fg = hovered ? Theme.PRIMARY : Theme.TEXT_PRIMARY;
            }
            case GHOST -> {
                bg = pressed ? Theme.PRIMARY_SOFT : (hovered ? Theme.PRIMARY_SOFT : null);
                fg = pressed ? Theme.PRIMARY_PRESSED : Theme.PRIMARY;
            }
            case CHIP -> {
                if (active) {
                    bg = hovered ? Theme.PRIMARY_HOVER : Theme.PRIMARY;
                    fg = Color.WHITE;
                } else {
                    bg = hovered ? Theme.PRIMARY_SOFT : Theme.BG_WHITE;
                    border = hovered ? Theme.PRIMARY : Theme.BORDER;
                    fg = hovered ? Theme.PRIMARY : Theme.TEXT_SECONDARY;
                }
            }
        }

        if (bg != null) {
            g2.setColor(bg);
            g2.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);
        }
        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
        }

        g2.setFont(getFont());
        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), tx, ty);

        g2.dispose();
    }
}
