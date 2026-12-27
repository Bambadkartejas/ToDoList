package com.todolist.ui.components;

import com.todolist.ui.Theme;

import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Clean rounded input field with subtle placeholder text and blue focus ring.
 */
public class RoundedTextField extends JTextField {

    private String placeholder = "";
    private boolean focused;
    private int radius = 10;

    public RoundedTextField(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        setOpaque(false);
        setFont(Theme.regular(14f));
        setForeground(Theme.TEXT_PRIMARY);
        setCaretColor(Theme.PRIMARY);
        setBorder(new EmptyBorder(10, 14, 10, 14));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.enableQuality(g2);

        Color bg = isEnabled() ? Theme.BG_WHITE : Theme.SURFACE;
        g2.setColor(bg);
        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, radius * 2, radius * 2);

        g2.setColor(focused ? Theme.PRIMARY : Theme.BORDER);
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radius * 2, radius * 2);
        if (focused) {
            g2.setColor(new Color(Theme.PRIMARY.getRed(), Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 40));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2 + 2, radius * 2 + 2);
        }

        g2.dispose();
        super.paintComponent(g);

        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D gText = (Graphics2D) g.create();
            Theme.enableQuality(gText);
            gText.setColor(Theme.TEXT_MUTED);
            gText.setFont(getFont());
            FontMetrics fm = gText.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            gText.drawString(placeholder, getInsets().left, y);
            gText.dispose();
        }
    }
}
