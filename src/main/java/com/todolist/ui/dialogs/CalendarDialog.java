package com.todolist.ui.dialogs;

import com.todolist.model.Task;
import com.todolist.service.TaskService;
import com.todolist.ui.Theme;
import com.todolist.ui.components.RoundedButton;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Calendar overview dialog matching ShowCalendarViewBottomSheet in the reference app.
 * Highlights dates containing tasks with dots and shows the selected day's tasks below.
 */
public class CalendarDialog extends JDialog {

    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);
    private static final DateTimeFormatter SELECTED_FMT = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.US);
    private static final String[] WEEKDAYS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private final TaskService taskService;
    private final Runnable onTasksChanged;
    private YearMonth currentMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();
    private Map<LocalDate, List<Task>> tasksByDate = Collections.emptyMap();

    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel gridPanel = new JPanel(new GridLayout(0, 7, 4, 4));
    private final JLabel selectedDateLabel = new JLabel();
    private final JPanel dayTasksPanel = new JPanel();

    public CalendarDialog(Window owner, TaskService taskService, Runnable onTasksChanged) {
        super(owner, "Calendar Overview", Dialog.ModalityType.APPLICATION_MODAL);
        this.taskService = taskService;
        this.onTasksChanged = onTasksChanged;

        setMinimumSize(new Dimension(450, 580));
        setPreferredSize(new Dimension(460, 620));
        getContentPane().setBackground(Theme.BG_WHITE);
        setLayout(new BorderLayout());

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(new EmptyBorder(14, 16, 14, 16));

        JButton prevBtn = navButton("<", Color.WHITE);
        prevBtn.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            render();
        });
        JButton nextBtn = navButton(">", Color.WHITE);
        nextBtn.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            render();
        });

        monthLabel.setFont(Theme.bold(17f));
        monthLabel.setForeground(Color.WHITE);

        header.add(prevBtn, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Center split: calendar grid on top, selected day's tasks on bottom
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(Theme.BG_WHITE);
        center.setBorder(new EmptyBorder(14, 16, 10, 16));

        gridPanel.setOpaque(false);
        gridPanel.setPreferredSize(new Dimension(420, 290));
        center.add(gridPanel, BorderLayout.NORTH);

        JPanel listSection = new JPanel(new BorderLayout(0, 8));
        listSection.setOpaque(false);

        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);
        selectedDateLabel.setFont(Theme.bold(14f));
        selectedDateLabel.setForeground(Theme.TEXT_PRIMARY);
        listHeader.add(selectedDateLabel, BorderLayout.WEST);
        listSection.add(listHeader, BorderLayout.NORTH);

        dayTasksPanel.setLayout(new BoxLayout(dayTasksPanel, BoxLayout.Y_AXIS));
        dayTasksPanel.setBackground(Theme.SURFACE);

        JScrollPane scroll = new JScrollPane(dayTasksPanel);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.DIVIDER, 1, true));
        scroll.getViewport().setBackground(Theme.SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        listSection.add(scroll, BorderLayout.CENTER);

        center.add(listSection, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(Theme.BG_WHITE);
        footer.setBorder(new EmptyBorder(0, 12, 8, 12));

        RoundedButton todayBtn = new RoundedButton("Today", RoundedButton.Style.SECONDARY).cornerRadius(16);
        todayBtn.setFont(Theme.bold(12.5f));
        todayBtn.addActionListener(e -> {
            selectedDate = LocalDate.now();
            currentMonth = YearMonth.from(selectedDate);
            render();
        });

        RoundedButton closeBtn = new RoundedButton("Close", RoundedButton.Style.PRIMARY).cornerRadius(16);
        closeBtn.setFont(Theme.bold(12.5f));
        closeBtn.addActionListener(e -> dispose());

        footer.add(todayBtn);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);

        render();
        pack();
        setLocationRelativeTo(owner);
    }

    private void render() {
        tasksByDate = taskService.getTasksGroupedByDate();
        monthLabel.setText(currentMonth.format(MONTH_FMT));
        gridPanel.removeAll();

        for (String wd : WEEKDAYS) {
            JLabel lbl = new JLabel(wd, SwingConstants.CENTER);
            lbl.setFont(Theme.bold(11.5f));
            lbl.setForeground(Theme.TEXT_MUTED);
            gridPanel.add(lbl);
        }

        LocalDate first = currentMonth.atDay(1);
        int offset = first.getDayOfWeek().getValue() % 7;
        for (int i = 0; i < offset; i++) {
            gridPanel.add(new JLabel(""));
        }

        LocalDate today = LocalDate.now();
        for (int day = 1; day <= currentMonth.lengthOfMonth(); day++) {
            LocalDate date = currentMonth.atDay(day);
            List<Task> list = tasksByDate.getOrDefault(date, Collections.emptyList());
            boolean hasTasks = !list.isEmpty();
            boolean allDone = hasTasks && list.stream().allMatch(Task::isComplete);
            CalendarCell cell = new CalendarCell(day, date.equals(selectedDate), date.equals(today), hasTasks, allDone);
            cell.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectedDate = date;
                    render();
                }
            });
            gridPanel.add(cell);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
        renderSelectedDayTasks();
    }

    private void renderSelectedDayTasks() {
        selectedDateLabel.setText(selectedDate.format(SELECTED_FMT));
        dayTasksPanel.removeAll();
        dayTasksPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        List<Task> dayTasks = tasksByDate.getOrDefault(selectedDate, Collections.emptyList());
        if (dayTasks.isEmpty()) {
            JLabel empty = new JLabel("No tasks scheduled for this date.");
            empty.setFont(Theme.regular(13f));
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(16, 8, 16, 8));
            dayTasksPanel.add(empty);
        } else {
            for (Task t : dayTasks) {
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setBackground(Theme.BG_WHITE);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.DIVIDER, 1, true),
                        new EmptyBorder(8, 12, 8, 10)
                ));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

                JPanel textCol = new JPanel();
                textCol.setOpaque(false);
                textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

                JLabel title = new JLabel(t.getTitle());
                title.setFont(Theme.bold(13.5f));
                title.setForeground(t.isComplete() ? Theme.TEXT_MUTED : Theme.TEXT_PRIMARY);
                textCol.add(title);

                String meta = t.getFormattedTime() + (t.getEvent().isEmpty() ? "" : "  ·  " + t.getEvent());
                JLabel sub = new JLabel(meta);
                sub.setFont(Theme.regular(11.5f));
                sub.setForeground(Theme.TEXT_SECONDARY);
                textCol.add(sub);

                row.add(textCol, BorderLayout.CENTER);

                JLabel status = new JLabel(t.getStatusLabel());
                status.setFont(Theme.bold(10f));
                status.setForeground(t.isComplete() ? Theme.SUCCESS : (t.isOverdue() ? Theme.OVERDUE : Theme.PRIMARY));
                row.add(status, BorderLayout.EAST);

                row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                row.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        TaskFormDialog.TaskFormResult updated = TaskFormDialog.showDialog(CalendarDialog.this, t);
                        if (updated != null) {
                            taskService.updateTask(t.getId(), updated.title(), updated.description(),
                                    updated.date(), updated.time(), updated.event());
                            if (onTasksChanged != null) {
                                onTasksChanged.run();
                            }
                            render();
                        }
                    }
                });

                dayTasksPanel.add(row);
                dayTasksPanel.add(Box.createVerticalStrut(6));
            }
        }

        dayTasksPanel.revalidate();
        dayTasksPanel.repaint();
    }

    private static JButton navButton(String symbol, Color color) {
        boolean isLeft = "<".equals(symbol);
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.enableQuality(g2);
                g2.setColor(color);
                g2.setStroke(new java.awt.BasicStroke(2.2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                if (isLeft) {
                    g2.drawLine(cx + 4, cy - 6, cx - 4, cy);
                    g2.drawLine(cx - 4, cy, cx + 4, cy + 6);
                } else {
                    g2.drawLine(cx - 4, cy - 6, cx + 4, cy);
                    g2.drawLine(cx + 4, cy, cx - 4, cy + 6);
                }
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(34, 30));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static final class CalendarCell extends JPanel {
        private final int day;
        private final boolean selected;
        private final boolean today;
        private final boolean hasTasks;
        private final boolean allDone;
        private boolean hovered;

        CalendarCell(int day, boolean selected, boolean today, boolean hasTasks, boolean allDone) {
            this.day = day;
            this.selected = selected;
            this.today = today;
            this.hasTasks = hasTasks;
            this.allDone = allDone;
            setOpaque(false);
            setPreferredSize(new Dimension(46, 38));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

            int size = Math.min(getWidth(), getHeight()) - 2;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (selected) {
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(x, y, size, size);
            } else if (hovered) {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fillOval(x, y, size, size);
            } else if (today) {
                g2.setColor(Theme.PRIMARY);
                g2.drawOval(x, y, size - 1, size - 1);
            }

            g2.setFont(selected || today ? Theme.bold(12.5f) : Theme.regular(12.5f));
            g2.setColor(selected ? Color.WHITE : (today ? Theme.PRIMARY : Theme.TEXT_PRIMARY));
            FontMetrics fm = g2.getFontMetrics();
            String text = String.valueOf(day);
            int tx = (getWidth() - fm.stringWidth(text)) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() - (hasTasks ? 2 : 0);
            g2.drawString(text, tx, ty);

            if (hasTasks) {
                Color dotColor = selected ? Color.WHITE : (allDone ? Theme.SUCCESS : Theme.PRIMARY);
                g2.setColor(dotColor);
                g2.fillOval(getWidth() / 2 - 2, y + size - 7, 5, 5);
            }

            g2.dispose();
        }
    }
}
