package com.todolist.ui.components;

import com.todolist.ui.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Empty-state illustration mirroring Screenshot 1 of naemazam/Advance-To-Do-App:
 * notebook sheet, pencil, coffee cup, and encouraging message.
 */
public class EmptyStatePanel extends JPanel {

    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final RoundedButton actionButton;

    public EmptyStatePanel(Runnable onCreateFirst) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(Box.createVerticalGlue());

        titleLabel = new JLabel("Add your first note");
        titleLabel.setFont(Theme.bold(19f));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);

        add(Box.createVerticalStrut(6));

        subtitleLabel = new JLabel("Relax and write something beautiful");
        subtitleLabel.setFont(Theme.regular(13.5f));
        subtitleLabel.setForeground(Theme.TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(subtitleLabel);

        add(Box.createVerticalStrut(20));

        NoteIllustration illustration = new NoteIllustration();
        illustration.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(illustration);

        add(Box.createVerticalStrut(22));

        actionButton = new RoundedButton("Make a note", RoundedButton.Style.PRIMARY).cornerRadius(10);
        actionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        actionButton.addActionListener(e -> {
            if (onCreateFirst != null) {
                onCreateFirst.run();
            }
        });
        add(actionButton);

        add(Box.createVerticalGlue());
    }

    public void setMessage(String title, String subtitle, boolean showButton) {
        titleLabel.setText(title);
        subtitleLabel.setText(subtitle);
        actionButton.setVisible(showButton);
    }

    private static final class NoteIllustration extends JPanel {
        NoteIllustration() {
            setOpaque(false);
            Dimension size = new Dimension(200, 170);
            setPreferredSize(size);
            setMaximumSize(size);
            setMinimumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableQuality(g2);

            // Soft circular desk mat backdrop
            g2.setColor(new Color(0xEC, 0xEE, 0xF5));
            g2.fill(new Ellipse2D.Double(28, 12, 146, 146));

            // Paper shadow
            AffineTransform original = g2.getTransform();
            g2.rotate(Math.toRadians(11), 102, 95);
            g2.setColor(new Color(0x1E, 0x3A, 0x6E, 0x1A));
            g2.fill(new RoundRectangle2D.Double(62, 54, 72, 92, 6, 6));
            // White notepad sheet
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(58, 50, 72, 92, 6, 6));
            g2.setColor(new Color(0xE2, 0xE8, 0xF2));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(58, 50, 72, 92, 6, 6));
            // Faint ruled lines
            g2.setColor(new Color(0xE9, 0xEE, 0xF6));
            for (int y = 70; y <= 124; y += 13) {
                g2.drawLine(69, y, 118, y);
            }
            g2.setTransform(original);

            // Coffee saucer & cup (top right)
            g2.setColor(new Color(0x1E, 0x3A, 0x6E, 0x14));
            g2.fill(new Ellipse2D.Double(116, 28, 52, 52));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(114, 24, 52, 52));
            g2.setColor(new Color(0xA6, 0x63, 0x21));
            g2.fill(new Ellipse2D.Double(121, 31, 38, 38));
            g2.setColor(new Color(0xC2, 0x7A, 0x34));
            g2.fill(new Ellipse2D.Double(125, 34, 26, 24));
            // Tiny coffee droplets
            g2.setColor(new Color(0xB8, 0x6E, 0x26));
            g2.fill(new Ellipse2D.Double(122, 82, 4, 4));
            g2.fill(new Ellipse2D.Double(131, 86, 3, 3));

            // Yellow pencil on left
            g2.rotate(Math.toRadians(28), 46, 86);
            g2.setColor(new Color(0xF5, 0xB8, 0x41));
            g2.fill(new RoundRectangle2D.Double(42, 44, 7, 74, 3, 3));
            g2.setColor(new Color(0xF2, 0xD1, 0xA8));
            g2.fillPolygon(new int[]{42, 49, 45}, new int[]{118, 118, 130}, 3);
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.fillPolygon(new int[]{44, 47, 45}, new int[]{126, 126, 130}, 3);
            g2.setTransform(original);

            g2.dispose();
        }
    }
}
