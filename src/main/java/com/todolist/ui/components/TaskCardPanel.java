package com.todolist.ui.components;

import com.todolist.model.Task;
import com.todolist.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Task card faithfully modeled after item_task.xml / Screenshot 6 of the reference app:
 * left day/date/month column, vertical divider, title + description + time + event tag,
 * three-dot popup menu (Delete, Update, Complete/Reopen), and bottom-right status badge.
 */
public class TaskCardPanel extends RoundedPanel {

    public interface TaskActionListener {
        void onEdit(Task task);
        void onDelete(Task task);
        void onToggleComplete(Task task);
    }

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("EEE", Locale.US);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd", Locale.US);
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMM", Locale.US);

    public TaskCardPanel(Task task, TaskActionListener listener) {
        super(12, true);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(12, 16, 12, 16));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));
        setPreferredSize(new Dimension(440, 120));

        // Left date block (Day / DD / Month)
        JPanel datePanel = new JPanel();
        datePanel.setOpaque(false);
        datePanel.setPreferredSize(new Dimension(62, 86));
        datePanel.setLayout(new BoxLayout(datePanel, BoxLayout.Y_AXIS));

        JLabel dayLabel = new JLabel(task.getDate().format(DAY_FMT), SwingConstants.CENTER);
        dayLabel.setFont(Theme.regular(13f));
        dayLabel.setForeground(Theme.TEXT_MUTED);
        dayLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel numLabel = new JLabel(task.getDate().format(DATE_FMT), SwingConstants.CENTER);
        numLabel.setFont(Theme.bold(24f));
        numLabel.setForeground(task.isComplete() ? Theme.TEXT_MUTED : Theme.PRIMARY);
        numLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel monthLabel = new JLabel(task.getDate().format(MONTH_FMT), SwingConstants.CENTER);
        monthLabel.setFont(Theme.regular(13f));
        monthLabel.setForeground(Theme.TEXT_MUTED);
        monthLabel.setAlignmentX(CENTER_ALIGNMENT);

        datePanel.add(Box.createVerticalGlue());
        datePanel.add(dayLabel);
        datePanel.add(numLabel);
        datePanel.add(monthLabel);
        datePanel.add(Box.createVerticalGlue());

        JPanel leftWrap = new JPanel(new BorderLayout());
        leftWrap.setOpaque(false);
        leftWrap.add(datePanel, BorderLayout.CENTER);

        // Thin vertical divider
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(Theme.DIVIDER);
        divider.setPreferredSize(new Dimension(1, 70));
        JPanel dividerWrap = new JPanel(new BorderLayout());
        dividerWrap.setOpaque(false);
        dividerWrap.setBorder(new EmptyBorder(6, 8, 6, 14));
        dividerWrap.add(divider, BorderLayout.CENTER);
        leftWrap.add(dividerWrap, BorderLayout.EAST);

        add(leftWrap, BorderLayout.WEST);

        // Right task content
        JPanel content = new JPanel(new BorderLayout(0, 4));
        content.setOpaque(false);

        // Title + "..." menu button
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(task.isComplete() ? strikethrough(Theme.bold(17f)) : Theme.bold(17f));
        titleLabel.setForeground(task.isComplete() ? Theme.TEXT_MUTED : Theme.TEXT_PRIMARY);
        topRow.add(titleLabel, BorderLayout.CENTER);

        DotsMenuButton menuButton = new DotsMenuButton();
        menuButton.setToolTipText("Task options");
        menuButton.addActionListener(e -> showPopupMenu(menuButton, task, listener));
        topRow.add(menuButton, BorderLayout.EAST);

        content.add(topRow, BorderLayout.NORTH);

        // Middle: description + time + optional event badge
        JPanel midPanel = new JPanel();
        midPanel.setOpaque(false);
        midPanel.setLayout(new BoxLayout(midPanel, BoxLayout.Y_AXIS));

        JLabel descLabel = new JLabel(task.getDescription());
        descLabel.setFont(Theme.regular(13f));
        descLabel.setForeground(Theme.TEXT_SECONDARY);
        descLabel.setAlignmentX(LEFT_ALIGNMENT);
        midPanel.add(descLabel);

        midPanel.add(Box.createVerticalStrut(4));

        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel timeLabel = new JLabel(task.getFormattedTime());
        timeLabel.setFont(Theme.regular(12f));
        timeLabel.setForeground(Theme.TEXT_MUTED);
        metaRow.add(timeLabel);

        if (!task.getEvent().isEmpty()) {
            metaRow.add(Box.createHorizontalStrut(8));
            metaRow.add(new PillBadge(task.getEvent(), Theme.EVENT_BG, Theme.EVENT_TEXT));
        }

        midPanel.add(metaRow);
        content.add(midPanel, BorderLayout.CENTER);

        // Bottom-right status badge
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRow.setOpaque(false);

        String status = task.getStatusLabel();
        Color badgeBg = switch (status) {
            case "COMPLETED" -> Theme.SUCCESS_BG;
            case "OVERDUE" -> Theme.OVERDUE_BG;
            default -> Theme.UPCOMING_BG;
        };
        Color badgeFg = switch (status) {
            case "COMPLETED" -> Theme.SUCCESS;
            case "OVERDUE" -> Theme.OVERDUE;
            default -> Theme.UPCOMING;
        };
        bottomRow.add(new PillBadge(status, badgeBg, badgeFg));
        content.add(bottomRow, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        // Subtle hover highlight & double-click to edit
        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setFillColor(Theme.CARD_HOVER);
                setBorderColor(Theme.PRIMARY_SOFT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setFillColor(Theme.CARD_BG);
                setBorderColor(Theme.DIVIDER);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && listener != null) {
                    listener.onEdit(task);
                }
            }
        };
        addMouseListener(hover);
        titleLabel.addMouseListener(hover);
        descLabel.addMouseListener(hover);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void showPopupMenu(JButton anchor, Task task, TaskActionListener listener) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Theme.BG_WHITE);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(4, 0, 4, 0)
        ));

        JMenuItem updateItem = styledMenuItem("Update", Theme.TEXT_PRIMARY);
        updateItem.addActionListener(e -> listener.onEdit(task));

        JMenuItem completeItem = styledMenuItem(
                task.isComplete() ? "Mark Upcoming" : "Complete",
                task.isComplete() ? Theme.PRIMARY : Theme.SUCCESS
        );
        completeItem.addActionListener(e -> listener.onToggleComplete(task));

        JMenuItem deleteItem = styledMenuItem("Delete", Theme.OVERDUE);
        deleteItem.addActionListener(e -> listener.onDelete(task));

        menu.add(deleteItem);
        menu.add(updateItem);
        menu.add(completeItem);
        menu.show(anchor, anchor.getWidth() - 130, anchor.getHeight() + 2);
    }

    private static JMenuItem styledMenuItem(String label, Color fg) {
        JMenuItem item = new JMenuItem(label);
        item.setFont(Theme.regular(13.5f));
        item.setForeground(fg);
        item.setBackground(Theme.BG_WHITE);
        item.setBorder(new EmptyBorder(8, 18, 8, 24));
        return item;
    }

    private static Font strikethrough(Font base) {
        Map<TextAttribute, Object> attrs = new HashMap<>(base.getAttributes());
        attrs.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
        return base.deriveFont(attrs);
    }

    /**
     * Three blue horizontal dots matching Screenshot 6.
     */
    private static final class DotsMenuButton extends JButton {
        private boolean hovered;

        DotsMenuButton() {
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(34, 24));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableQuality(g2);
            if (hovered) {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
            }
            g2.setColor(Theme.PRIMARY);
            int cy = getHeight() / 2 - 2;
            int startX = getWidth() / 2 - 9;
            for (int i = 0; i < 3; i++) {
                g2.fillOval(startX + i * 7, cy, 4, 4);
            }
            g2.dispose();
        }
    }

    /**
     * Small rounded badge for task status and event tag.
     */
    private static final class PillBadge extends JLabel {
        private final Color bg;

        PillBadge(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(Theme.bold(10.5f));
            setOpaque(false);
            setBorder(new EmptyBorder(3, 9, 3, 9));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(getText()) + 18, fm.getHeight() + 6);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableQuality(g2);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
