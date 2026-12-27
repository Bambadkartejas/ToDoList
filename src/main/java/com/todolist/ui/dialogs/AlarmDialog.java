package com.todolist.ui.dialogs;

import com.todolist.model.Task;
import com.todolist.ui.Theme;
import com.todolist.ui.components.RoundedButton;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/**
 * Alarm / reminder notification dialog modeled after Screenshot 5 of naemazam/Advance-To-Do-App.
 */
public class AlarmDialog extends JDialog {

    private final Timer swingTimer;

    public AlarmDialog(Window owner, Task task, boolean isExactAlarm, Runnable onSnooze) {
        super(owner, isExactAlarm ? "Task Alarm" : "Upcoming Reminder", Dialog.ModalityType.MODELESS);
        setResizable(false);
        setAlwaysOnTop(true);
        getContentPane().setBackground(Theme.BG_WHITE);

        JPanel root = new JPanel();
        root.setBackground(Theme.BG_WHITE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(32, 34, 28, 34));
        root.setPreferredSize(new Dimension(380, 412));

        BellIcon bell = new BellIcon();
        bell.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(bell);

        swingTimer = new Timer(45, e -> bell.tick());
        swingTimer.start();

        root.add(Box.createVerticalStrut(10));

        JLabel badge = new JLabel(isExactAlarm ? "IT'S TIME!" : "IN 10 MINUTES");
        badge.setFont(Theme.bold(11.5f));
        badge.setForeground(isExactAlarm ? Theme.PRIMARY : Theme.EVENT_TEXT);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(badge);

        root.add(Box.createVerticalStrut(10));

        JLabel title = new JLabel(task.getTitle());
        title.setFont(Theme.bold(22f));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(title);

        root.add(Box.createVerticalStrut(8));

        JLabel desc = new JLabel(task.getDescription());
        desc.setFont(Theme.regular(14f));
        desc.setForeground(Theme.TEXT_SECONDARY);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(desc);

        root.add(Box.createVerticalStrut(10));

        JLabel dateTime = new JLabel(task.getFormattedDateTime());
        dateTime.setFont(Theme.regular(14.5f));
        dateTime.setForeground(Theme.TEXT_PRIMARY);
        dateTime.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(dateTime);

        root.add(Box.createVerticalStrut(28));

        RoundedButton closeBtn = new RoundedButton("Close", RoundedButton.Style.PRIMARY).cornerRadius(22);
        closeBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        closeBtn.setPreferredSize(new Dimension(300, 44));
        closeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeBtn.addActionListener(e -> dispose());
        root.add(closeBtn);

        if (onSnooze != null) {
            root.add(Box.createVerticalStrut(10));
            JPanel snoozeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            snoozeWrap.setOpaque(false);
            RoundedButton snoozeBtn = new RoundedButton("Snooze 10 min", RoundedButton.Style.GHOST).cornerRadius(16);
            snoozeBtn.setFont(Theme.bold(12.5f));
            snoozeBtn.addActionListener(e -> {
                onSnooze.run();
                dispose();
            });
            snoozeWrap.add(snoozeBtn);
            snoozeWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
            root.add(snoozeWrap);
        }

        getContentPane().add(root, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(owner);
    }

    @Override
    public void dispose() {
        swingTimer.stop();
        super.dispose();
    }

    private static final class BellIcon extends JPanel {
        private int step = 0;

        BellIcon() {
            setOpaque(false);
            Dimension d = new Dimension(112, 112);
            setMinimumSize(d);
            setPreferredSize(d);
            setMaximumSize(d);
        }

        void tick() {
            step++;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableQuality(g2);

            double angle = Math.sin(step * 0.45) * Math.toRadians(11);
            AffineTransform at = g2.getTransform();
            g2.rotate(angle, 55, 22);

            // Soft halo circle
            g2.setColor(Theme.PRIMARY_SOFT);
            g2.fillOval(11, 11, 88, 88);

            // Bell body (matching the steel-blue bell from Screenshot 5)
            g2.setColor(new Color(0x3D, 0x8B, 0xB8));
            Path2D bell = new Path2D.Double();
            bell.moveTo(55, 24);
            bell.curveTo(38, 24, 34, 42, 32, 62);
            bell.lineTo(24, 72);
            bell.lineTo(86, 72);
            bell.lineTo(78, 62);
            bell.curveTo(76, 42, 72, 24, 55, 24);
            bell.closePath();
            g2.fill(bell);

            // Top ring & clapper
            g2.fillOval(50, 18, 10, 10);
            g2.fillOval(47, 72, 16, 14);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(41, 34, 18, 22, 130, 50);

            g2.setTransform(at);
            g2.dispose();
        }
    }
}
