package com.todolist.ui.dialogs;

import com.todolist.ui.Theme;
import com.todolist.ui.components.RoundedButton;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.geom.GeneralPath;

/**
 * Celebration dialog shown when a user completes a task,
 * matching Screenshot 7 of naemazam/Advance-To-Do-App.
 */
public class CompletedDialog extends JDialog {

    public CompletedDialog(Window owner, String taskTitle) {
        super(owner, "Task Completed", Dialog.ModalityType.APPLICATION_MODAL);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_WHITE);

        JPanel root = new JPanel();
        root.setBackground(Theme.BG_WHITE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(32, 34, 28, 34));
        root.setPreferredSize(new Dimension(370, 310));

        CheckBadge badge = new CheckBadge();
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(badge);

        root.add(Box.createVerticalStrut(18));

        JLabel msg = new JLabel("<html><div style='text-align:center;'>Congrats!... You have completed<br>the task successfully..</div></html>");
        msg.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        msg.setFont(Theme.bold(16f));
        msg.setForeground(Theme.TEXT_PRIMARY);
        msg.setMaximumSize(new Dimension(320, 54));
        msg.setAlignmentX(Component.CENTER_ALIGNMENT);
        root.add(msg);

        if (taskTitle != null && !taskTitle.isBlank()) {
            root.add(Box.createVerticalStrut(6));
            JLabel sub = new JLabel("\"" + taskTitle + "\"");
            sub.setFont(Theme.regular(13f));
            sub.setForeground(Theme.TEXT_MUTED);
            sub.setAlignmentX(Component.CENTER_ALIGNMENT);
            root.add(sub);
        }

        root.add(Box.createVerticalStrut(26));

        RoundedButton doneBtn = new RoundedButton("Done", RoundedButton.Style.PRIMARY).cornerRadius(22);
        doneBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        doneBtn.setPreferredSize(new Dimension(290, 44));
        doneBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        doneBtn.addActionListener(e -> dispose());
        root.add(doneBtn);

        getContentPane().add(root, BorderLayout.CENTER);
        getRootPane().setDefaultButton(doneBtn);
        pack();
        setLocationRelativeTo(owner);
    }

    public static void show(Window owner, String taskTitle) {
        new CompletedDialog(owner, taskTitle).setVisible(true);
    }

    private static final class CheckBadge extends JPanel {
        CheckBadge() {
            setOpaque(false);
            Dimension d = new Dimension(92, 92);
            setPreferredSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableQuality(g2);

            double cx = 46;
            double cy = 46;
            int spikes = 12;
            double outerR = 40;
            double innerR = 33;
            GeneralPath star = new GeneralPath();
            for (int i = 0; i < spikes * 2; i++) {
                double r = (i % 2 == 0) ? outerR : innerR;
                double angle = i * Math.PI / spikes - Math.PI / 2;
                double x = cx + Math.cos(angle) * r;
                double y = cy + Math.sin(angle) * r;
                if (i == 0) star.moveTo(x, y);
                else star.lineTo(x, y);
            }
            star.closePath();

            g2.setColor(new Color(0x52, 0xAC, 0xFA));
            g2.fill(star);
            g2.setColor(Theme.PRIMARY);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(star);

            // White checkmark
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(32, 47, 42, 57);
            g2.drawLine(42, 57, 61, 36);

            g2.dispose();
        }
    }
}
