package com.todolist.ui.dialogs;

import com.todolist.ui.Theme;
import com.todolist.ui.components.RoundedButton;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;

/**
 * Material-inspired Time Picker with an interactive analog clock dial
 * matching Screenshot 4 of naemazam/Advance-To-Do-App.
 */
public class TimePickerDialog extends JDialog {

    private int hour12;    // 1..12
    private int minute;    // 0..59
    private boolean pm;
    private boolean selectingHour = true;
    private LocalTime confirmedTime;

    private final JButton hourBtn;
    private final JButton minuteBtn;
    private final JButton amBtn;
    private final JButton pmBtn;
    private final ClockDial dial;

    public TimePickerDialog(Window owner, LocalTime initialTime) {
        super(owner, "Select Time", Dialog.ModalityType.APPLICATION_MODAL);
        LocalTime t = initialTime == null ? LocalTime.now().withSecond(0).withNano(0) : initialTime;
        int h24 = t.getHour();
        this.pm = h24 >= 12;
        this.hour12 = h24 % 12 == 0 ? 12 : h24 % 12;
        this.minute = t.getMinute();

        setResizable(false);
        getContentPane().setBackground(Theme.BG_WHITE);
        setLayout(new BorderLayout());

        // Initialize analog clock dial before wiring header button listeners
        dial = new ClockDial();

        // Blue header showing HH:MM AM/PM
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 14));
        header.setBackground(Theme.PRIMARY);
        header.setBorder(new EmptyBorder(6, 18, 6, 18));

        hourBtn = headerNumberButton(String.valueOf(hour12));
        hourBtn.addActionListener(e -> {
            selectingHour = true;
            refreshHeader();
            dial.repaint();
        });

        JLabel colon = new JLabel(":");
        colon.setFont(Theme.bold(38f));
        colon.setForeground(new Color(255, 255, 255, 220));

        minuteBtn = headerNumberButton(String.format("%02d", minute));
        minuteBtn.addActionListener(e -> {
            selectingHour = false;
            refreshHeader();
            dial.repaint();
        });

        JPanel amPmPanel = new JPanel();
        amPmPanel.setOpaque(false);
        amPmPanel.setLayout(new BoxLayout(amPmPanel, BoxLayout.Y_AXIS));
        amPmPanel.setBorder(new EmptyBorder(4, 12, 0, 0));

        amBtn = amPmButton("AM");
        amBtn.addActionListener(e -> {
            pm = false;
            refreshHeader();
        });
        pmBtn = amPmButton("PM");
        pmBtn.addActionListener(e -> {
            pm = true;
            refreshHeader();
        });
        amPmPanel.add(amBtn);
        amPmPanel.add(Box.createVerticalStrut(2));
        amPmPanel.add(pmBtn);

        header.add(hourBtn);
        header.add(colon);
        header.add(minuteBtn);
        header.add(amPmPanel);
        add(header, BorderLayout.NORTH);

        // Analog clock dial container
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Theme.BG_WHITE);
        center.setBorder(new EmptyBorder(18, 22, 6, 22));
        center.add(dial, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(Theme.BG_WHITE);
        footer.setBorder(new EmptyBorder(0, 12, 8, 12));

        RoundedButton cancelBtn = new RoundedButton("CANCEL", RoundedButton.Style.GHOST).cornerRadius(8);
        cancelBtn.setFont(Theme.bold(12.5f));
        cancelBtn.addActionListener(e -> {
            confirmedTime = null;
            dispose();
        });

        RoundedButton okBtn = new RoundedButton("OK", RoundedButton.Style.GHOST).cornerRadius(8);
        okBtn.setFont(Theme.bold(12.5f));
        okBtn.addActionListener(e -> {
            int h24Out = (hour12 % 12) + (pm ? 12 : 0);
            confirmedTime = LocalTime.of(h24Out, minute);
            dispose();
        });

        footer.add(cancelBtn);
        footer.add(okBtn);
        add(footer, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);

        refreshHeader();
        pack();
        setLocationRelativeTo(owner);
    }

    public static LocalTime pick(Window owner, LocalTime initialTime) {
        TimePickerDialog dialog = new TimePickerDialog(owner, initialTime);
        dialog.setVisible(true);
        return dialog.confirmedTime;
    }

    private void refreshHeader() {
        hourBtn.setText(String.valueOf(hour12));
        minuteBtn.setText(String.format("%02d", minute));
        hourBtn.setForeground(selectingHour ? Color.WHITE : new Color(255, 255, 255, 165));
        minuteBtn.setForeground(!selectingHour ? Color.WHITE : new Color(255, 255, 255, 165));
        amBtn.setForeground(!pm ? Color.WHITE : new Color(255, 255, 255, 160));
        pmBtn.setForeground(pm ? Color.WHITE : new Color(255, 255, 255, 160));
    }

    private static JButton headerNumberButton(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.bold(40f));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(0, 4, 0, 4));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static JButton amPmButton(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.bold(14f));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(2, 4, 2, 4));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private final class ClockDial extends JPanel {
        private final int dialSize = 236;

        ClockDial() {
            setOpaque(false);
            Dimension d = new Dimension(dialSize, dialSize);
            setPreferredSize(d);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            MouseAdapter handler = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    updateFromPoint(e.getX(), e.getY());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    updateFromPoint(e.getX(), e.getY());
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (selectingHour) {
                        selectingHour = false;
                        refreshHeader();
                        repaint();
                    }
                }
            };
            addMouseListener(handler);
            addMouseMotionListener(handler);
        }

        private void updateFromPoint(int x, int y) {
            double cx = getWidth() / 2.0;
            double cy = getHeight() / 2.0;
            double angle = Math.atan2(y - cy, x - cx) + Math.PI / 2.0;
            if (angle < 0) {
                angle += 2 * Math.PI;
            }
            if (selectingHour) {
                int h = (int) Math.round(angle / (2 * Math.PI / 12.0)) % 12;
                hour12 = h == 0 ? 12 : h;
            } else {
                minute = (int) Math.round(angle / (2 * Math.PI / 60.0)) % 60;
            }
            refreshHeader();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableQuality(g2);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int r = Math.min(cx, cy) - 4;
            int numR = r - 28;

            // Soft gray circle backdrop
            g2.setColor(new Color(0xF1, 0xF3, 0xF7));
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);

            // Compute hand angle
            double valueFraction = selectingHour ? (hour12 % 12) / 12.0 : minute / 60.0;
            double angle = valueFraction * 2.0 * Math.PI - Math.PI / 2.0;
            int hx = cx + (int) Math.round(Math.cos(angle) * numR);
            int hy = cy + (int) Math.round(Math.sin(angle) * numR);

            // Hand line + center pivot + selected bubble
            g2.setColor(Theme.PRIMARY);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawLine(cx, cy, hx, hy);
            g2.fillOval(cx - 4, cy - 4, 8, 8);
            g2.fillOval(hx - 18, hy - 18, 36, 36);

            // Draw clock labels
            g2.setFont(Theme.regular(13.5f));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < 12; i++) {
                double a = (i / 12.0) * 2.0 * Math.PI - Math.PI / 2.0;
                int lx = cx + (int) Math.round(Math.cos(a) * numR);
                int ly = cy + (int) Math.round(Math.sin(a) * numR);
                int val = selectingHour ? (i == 0 ? 12 : i) : i * 5;
                String label = selectingHour ? String.valueOf(val) : String.format("%02d", val);
                boolean active = selectingHour ? (val == hour12) : (val == minute);
                g2.setColor(active ? Color.WHITE : Theme.TEXT_PRIMARY);
                int tx = lx - fm.stringWidth(label) / 2;
                int ty = ly - fm.getHeight() / 2 + fm.getAscent();
                g2.drawString(label, tx, ty);
            }

            g2.dispose();
        }
    }
}
