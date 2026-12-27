package com.todolist.ui.dialogs;

import com.todolist.model.Task;
import com.todolist.ui.Theme;
import com.todolist.ui.components.RoundedButton;
import com.todolist.ui.components.RoundedTextField;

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
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Add / Edit Task dialog matching Screenshot 2 of naemazam/Advance-To-Do-App.
 */
public class TaskFormDialog extends JDialog {

    public record TaskFormResult(String title, String description, LocalDate date, LocalTime time, String event) {}

    private final RoundedTextField titleField;
    private final RoundedTextField descriptionField;
    private final RoundedTextField dateField;
    private final RoundedTextField timeField;
    private final RoundedTextField eventField;
    private final JLabel errorLabel;

    private LocalDate selectedDate;
    private LocalTime selectedTime;
    private TaskFormResult result;

    public TaskFormDialog(Window owner, Task existing) {
        super(owner, existing == null ? "Add a task" : "Update task", Dialog.ModalityType.APPLICATION_MODAL);
        boolean isEdit = existing != null;

        this.selectedDate = isEdit ? existing.getDate() : LocalDate.now();
        this.selectedTime = isEdit ? existing.getTime() : LocalTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0);

        setResizable(false);
        getContentPane().setBackground(Theme.BG_WHITE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.BG_WHITE);
        root.setBorder(new EmptyBorder(24, 28, 26, 28));
        root.setPreferredSize(new Dimension(412, 576));

        // Centered header block
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        PlusIcon plusIcon = new PlusIcon();
        plusIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(plusIcon);
        headerPanel.add(Box.createVerticalStrut(10));

        JLabel heading = new JLabel(isEdit ? "Update task" : "Add a task");
        heading.setFont(Theme.bold(22f));
        heading.setForeground(Theme.TEXT_PRIMARY);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(heading);

        headerPanel.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel(isEdit
                ? "Modify the details below to update your TODO"
                : "Fill the details below to add a task into your TODO");
        subtitle.setFont(Theme.regular(13f));
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(subtitle);
        headerPanel.add(Box.createVerticalStrut(6));

        root.add(headerPanel, BorderLayout.NORTH);

        // Full-width form fields block
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setOpaque(false);
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));

        titleField = addLabeledField(fieldsPanel, "Task title", "e.g. Homework 1");
        descriptionField = addLabeledField(fieldsPanel, "Task description", "e.g. Hello world in Java");

        dateField = addLabeledField(fieldsPanel, "Task date", "Select date");
        dateField.setEditable(false);
        dateField.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dateField.setText(selectedDate.format(Task.DATE_STORAGE_FORMAT));
        dateField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                LocalDate picked = DatePickerDialog.pick(TaskFormDialog.this, selectedDate);
                if (picked != null) {
                    selectedDate = picked;
                    dateField.setText(selectedDate.format(Task.DATE_STORAGE_FORMAT));
                }
            }
        });

        timeField = addLabeledField(fieldsPanel, "Task time", "Select time");
        timeField.setEditable(false);
        timeField.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        timeField.setText(selectedTime.format(Task.TIME_FORMAT));
        timeField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                LocalTime picked = TimePickerDialog.pick(TaskFormDialog.this, selectedTime);
                if (picked != null) {
                    selectedTime = picked;
                    timeField.setText(selectedTime.format(Task.TIME_FORMAT));
                }
            }
        });

        eventField = addLabeledField(fieldsPanel, "Add an event (optional)", "e.g. Study, Work, Personal");

        if (isEdit) {
            titleField.setText(existing.getTitle());
            descriptionField.setText(existing.getDescription());
            eventField.setText(existing.getEvent());
        }

        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.regular(12f));
        errorLabel.setForeground(Theme.OVERDUE);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(errorLabel);

        root.add(fieldsPanel, BorderLayout.CENTER);

        RoundedButton submitBtn = new RoundedButton(isEdit ? "UPDATE TASK" : "ADD TASK", RoundedButton.Style.PRIMARY)
                .cornerRadius(22);
        submitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        submitBtn.setPreferredSize(new Dimension(356, 46));
        submitBtn.addActionListener(e -> submit());
        root.add(submitBtn, BorderLayout.SOUTH);

        getContentPane().add(root, BorderLayout.CENTER);
        getRootPane().setDefaultButton(submitBtn);
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);

        pack();
        setLocationRelativeTo(owner);
    }

    public static TaskFormResult showDialog(Window owner, Task existing) {
        TaskFormDialog dialog = new TaskFormDialog(owner, existing);
        dialog.setVisible(true);
        return dialog.result;
    }

    private RoundedTextField addLabeledField(JPanel parent, String labelText, String placeholder) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.regular(12.5f));
        label.setForeground(Theme.TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(label);
        parent.add(Box.createVerticalStrut(5));

        RoundedTextField field = new RoundedTextField(placeholder);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(354, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(field);
        parent.add(Box.createVerticalStrut(13));
        return field;
    }

    private void submit() {
        String title = titleField.getText().trim();
        String desc = descriptionField.getText().trim();
        String event = eventField.getText().trim();

        if (title.isEmpty()) {
            errorLabel.setText("Please enter a valid task title.");
            titleField.requestFocusInWindow();
            return;
        }
        if (desc.isEmpty()) {
            errorLabel.setText("Please enter a valid task description.");
            descriptionField.requestFocusInWindow();
            return;
        }
        if (selectedDate == null) {
            errorLabel.setText("Please select a task date.");
            return;
        }
        if (selectedTime == null) {
            errorLabel.setText("Please select a task time.");
            return;
        }

        result = new TaskFormResult(title, desc, selectedDate, selectedTime, event);
        dispose();
    }

    private static final class PlusIcon extends JPanel {
        PlusIcon() {
            setOpaque(false);
            Dimension d = new Dimension(28, 28);
            setMinimumSize(d);
            setPreferredSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.enableQuality(g2);
            g2.setColor(Theme.PRIMARY);
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(14, 5, 14, 23);
            g2.drawLine(5, 14, 23, 14);
            g2.dispose();
        }
    }
}
