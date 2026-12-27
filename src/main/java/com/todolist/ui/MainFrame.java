package com.todolist.ui;

import com.todolist.model.Task;
import com.todolist.service.AlarmScheduler;
import com.todolist.service.TaskService;
import com.todolist.ui.components.EmptyStatePanel;
import com.todolist.ui.components.RoundedButton;
import com.todolist.ui.components.RoundedTextField;
import com.todolist.ui.components.TaskCardPanel;
import com.todolist.ui.dialogs.AlarmDialog;
import com.todolist.ui.dialogs.CalendarDialog;
import com.todolist.ui.dialogs.CompletedDialog;
import com.todolist.ui.dialogs.TaskFormDialog;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * Primary application window modeled after MainActivity / activity_main.xml
 * from naemazam/Advance-To-Do-App with desktop conveniences (search, filter chips, shortcuts).
 */
public class MainFrame extends JFrame implements TaskCardPanel.TaskActionListener {

    private final TaskService taskService;
    private final AlarmScheduler alarmScheduler;

    private TaskService.Filter activeFilter = TaskService.Filter.ALL;
    private final JLabel statsLabel = new JLabel();
    private final RoundedTextField searchField = new RoundedTextField("Search tasks or events...");
    private final RoundedButton allChip = new RoundedButton("All", RoundedButton.Style.CHIP).cornerRadius(14);
    private final RoundedButton upcomingChip = new RoundedButton("Upcoming", RoundedButton.Style.CHIP).cornerRadius(14);
    private final RoundedButton completedChip = new RoundedButton("Completed", RoundedButton.Style.CHIP).cornerRadius(14);

    private final JPanel listContainer = new JPanel();
    private final JScrollPane scrollPane;
    private final EmptyStatePanel emptyStatePanel;
    private final JPanel centerHolder = new JPanel(new BorderLayout());

    public MainFrame(TaskService taskService) {
        super("To-Do List");
        this.taskService = taskService;
        this.alarmScheduler = new AlarmScheduler(taskService, this::handleAlarmTriggered);
        this.emptyStatePanel = new EmptyStatePanel(this::openAddDialog);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(440, 580));
        setSize(500, 760);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_WHITE);
        setLayout(new BorderLayout());

        // Top section: Header + Search + Filters
        JPanel topArea = new JPanel();
        topArea.setBackground(Theme.BG_WHITE);
        topArea.setLayout(new BoxLayout(topArea, BoxLayout.Y_AXIS));
        topArea.setBorder(new EmptyBorder(20, 22, 10, 22));

        // Header row ("Hello / All tasks" + Calendar icon button)
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setAlignmentX(LEFT_ALIGNMENT);

        JPanel titleCol = new JPanel();
        titleCol.setOpaque(false);
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));

        JLabel helloLabel = new JLabel("Hello");
        helloLabel.setFont(Theme.regular(16f));
        helloLabel.setForeground(Theme.PRIMARY);
        titleCol.add(helloLabel);

        JLabel headingLabel = new JLabel("All tasks");
        headingLabel.setFont(Theme.bold(28f));
        headingLabel.setForeground(Theme.PRIMARY);
        titleCol.add(headingLabel);

        statsLabel.setFont(Theme.regular(12f));
        statsLabel.setForeground(Theme.TEXT_MUTED);
        titleCol.add(Box.createVerticalStrut(2));
        titleCol.add(statsLabel);

        headerRow.add(titleCol, BorderLayout.WEST);

        CalendarIconButton calendarBtn = new CalendarIconButton();
        calendarBtn.setToolTipText("Calendar view (Ctrl+K)");
        calendarBtn.addActionListener(e -> openCalendarDialog());
        JPanel calWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        calWrap.setOpaque(false);
        calWrap.add(calendarBtn);
        headerRow.add(calWrap, BorderLayout.EAST);

        topArea.add(headerRow);
        topArea.add(Box.createVerticalStrut(14));

        // Search bar
        searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        searchField.setPreferredSize(new Dimension(440, 38));
        searchField.setAlignmentX(LEFT_ALIGNMENT);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTasks(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshTasks(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshTasks(); }
        });
        topArea.add(searchField);
        topArea.add(Box.createVerticalStrut(10));

        // Filter chips
        JPanel chipsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipsRow.setOpaque(false);
        chipsRow.setAlignmentX(LEFT_ALIGNMENT);

        allChip.addActionListener(e -> setFilter(TaskService.Filter.ALL));
        upcomingChip.addActionListener(e -> setFilter(TaskService.Filter.UPCOMING));
        completedChip.addActionListener(e -> setFilter(TaskService.Filter.COMPLETED));

        chipsRow.add(allChip);
        chipsRow.add(upcomingChip);
        chipsRow.add(completedChip);
        topArea.add(chipsRow);

        add(topArea, BorderLayout.NORTH);

        // Center area: either scrollable task list or EmptyStatePanel
        listContainer.setBackground(Theme.BG_WHITE);
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBorder(new EmptyBorder(4, 18, 12, 18));

        scrollPane = new JScrollPane(listContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_WHITE);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        centerHolder.setBackground(Theme.BG_WHITE);
        add(centerHolder, BorderLayout.CENTER);

        // Bottom "+ Add Task" bar (matches Screenshot 1 & 6)
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        footer.setBackground(Theme.BG_WHITE);
        footer.setBorder(new EmptyBorder(4, 0, 10, 0));

        JButton addTaskBtn = new AddTaskFooterButton();
        addTaskBtn.setToolTipText("Add a new task (Ctrl+N)");
        addTaskBtn.addActionListener(e -> openAddDialog());
        footer.add(addTaskBtn);

        add(footer, BorderLayout.SOUTH);

        registerShortcuts();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                alarmScheduler.start();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                alarmScheduler.stop();
            }
        });

        updateFilterChipStates();
        refreshTasks();
    }

    private void registerShortcuts() {
        int menuMask = getToolkit().getMenuShortcutKeyMaskEx();
        getRootPane().registerKeyboardAction(e -> openAddDialog(),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, menuMask),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> searchField.requestFocusInWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F, menuMask),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> openCalendarDialog(),
                KeyStroke.getKeyStroke(KeyEvent.VK_K, menuMask),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void setFilter(TaskService.Filter filter) {
        this.activeFilter = filter;
        updateFilterChipStates();
        refreshTasks();
    }

    private void updateFilterChipStates() {
        allChip.setActive(activeFilter == TaskService.Filter.ALL);
        upcomingChip.setActive(activeFilter == TaskService.Filter.UPCOMING);
        completedChip.setActive(activeFilter == TaskService.Filter.COMPLETED);
    }

    public void refreshTasks() {
        int upcomingCount = taskService.countUpcoming();
        int completedCount = taskService.countCompleted();
        statsLabel.setText(upcomingCount + " upcoming  ·  " + completedCount + " completed");

        String query = searchField.getText();
        List<Task> tasks = taskService.getFilteredTasks(activeFilter, query);
        int totalCount = upcomingCount + completedCount;

        centerHolder.removeAll();
        if (tasks.isEmpty()) {
            if (totalCount == 0) {
                emptyStatePanel.setMessage("Add your first note", "Relax and write something beautiful", true);
            } else if (!query.trim().isEmpty()) {
                emptyStatePanel.setMessage("No matching tasks", "Try a different search keyword", false);
            } else {
                emptyStatePanel.setMessage("Nothing here yet", "No tasks in the selected view", false);
            }
            centerHolder.add(emptyStatePanel, BorderLayout.CENTER);
        } else {
            listContainer.removeAll();
            for (Task task : tasks) {
                TaskCardPanel card = new TaskCardPanel(task, this);
                card.setAlignmentX(LEFT_ALIGNMENT);
                listContainer.add(card);
                listContainer.add(Box.createVerticalStrut(10));
            }
            listContainer.add(Box.createVerticalGlue());
            centerHolder.add(scrollPane, BorderLayout.CENTER);
        }

        centerHolder.revalidate();
        centerHolder.repaint();
    }

    private void openAddDialog() {
        TaskFormDialog.TaskFormResult res = TaskFormDialog.showDialog(this, null);
        if (res != null) {
            taskService.addTask(res.title(), res.description(), res.date(), res.time(), res.event());
            refreshTasks();
        }
    }

    private void openCalendarDialog() {
        CalendarDialog dialog = new CalendarDialog(this, taskService, this::refreshTasks);
        dialog.setVisible(true);
    }

    @Override
    public void onEdit(Task task) {
        TaskFormDialog.TaskFormResult res = TaskFormDialog.showDialog(this, task);
        if (res != null) {
            taskService.updateTask(task.getId(), res.title(), res.description(), res.date(), res.time(), res.event());
            refreshTasks();
        }
    }

    @Override
    public void onDelete(Task task) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + task.getTitle() + "\"?",
                "Delete Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            taskService.deleteTask(task.getId());
            refreshTasks();
        }
    }

    @Override
    public void onToggleComplete(Task task) {
        boolean markDone = !task.isComplete();
        taskService.markComplete(task.getId(), markDone);
        refreshTasks();
        if (markDone) {
            CompletedDialog.show(this, task.getTitle());
        }
    }

    private void handleAlarmTriggered(Task task, boolean isExactAlarm) {
        SwingUtilities.invokeLater(() -> {
            AlarmDialog dialog = new AlarmDialog(this, task, isExactAlarm, () -> {
                taskService.snoozeTask(task.getId(), 10);
                refreshTasks();
            });
            dialog.setVisible(true);
        });
    }

    /**
     * Circular cyan/blue calendar button matching Screenshot 1 & 6.
     */
    private static final class CalendarIconButton extends JButton {
        private boolean hovered;

        CalendarIconButton() {
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(42, 42));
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

            g2.setColor(hovered ? Theme.PRIMARY_HOVER : new Color(0x00, 0xB8, 0xF4));
            g2.fillOval(2, 2, 38, 38);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect(12, 13, 18, 16, 4, 4);
            g2.drawLine(12, 18, 30, 18);
            g2.drawLine(16, 10, 16, 14);
            g2.drawLine(26, 10, 26, 14);

            // Mini calendar dots
            g2.fillOval(16, 22, 3, 3);
            g2.fillOval(21, 22, 3, 3);
            g2.fillOval(25, 22, 3, 3);
            g2.dispose();
        }
    }

    /**
     * Signature centered "+  Add Task" footer trigger matching the reference app.
     */
    private static final class AddTaskFooterButton extends JButton {
        private boolean hovered;

        AddTaskFooterButton() {
            super("Add Task");
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(180, 46));
            setFont(Theme.bold(18f));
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
                g2.fillRoundRect(4, 2, getWidth() - 8, getHeight() - 4, 24, 24);
            }

            g2.setColor(hovered ? Theme.PRIMARY_HOVER : Theme.PRIMARY);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cy = getHeight() / 2;
            g2.drawLine(34, cy - 8, 34, cy + 8);
            g2.drawLine(26, cy, 42, cy);

            g2.setFont(getFont());
            int ty = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(getText(), 56, ty);
            g2.dispose();
        }
    }
}
