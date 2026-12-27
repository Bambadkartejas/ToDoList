package com.todolist.ui.dialogs;

import com.todolist.ui.Theme;
import com.todolist.ui.components.RoundedButton;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
import java.util.Locale;

/**
 * Material-inspired Date Picker dialog modeled after Screenshot 3 of naemazam/Advance-To-Do-App.
 */
public class DatePickerDialog extends JDialog {

    private static final DateTimeFormatter HEADER_DAY_FMT = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US);
    private static final DateTimeFormatter MONTH_YEAR_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);
    private static final String[] WEEKDAYS = {"S", "M", "T", "W", "T", "F", "S"};

    private YearMonth displayedMonth;
    private LocalDate selectedDate;
    private LocalDate confirmedDate;

    private final JLabel yearLabel = new JLabel();
    private final JLabel headerDateLabel = new JLabel();
    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel gridPanel = new JPanel(new GridLayout(0, 7, 4, 4));

    public DatePickerDialog(Window owner, LocalDate initialDate) {
        super(owner, "Select Date", Dialog.ModalityType.APPLICATION_MODAL);
        this.selectedDate = initialDate == null ? LocalDate.now() : initialDate;
        this.displayedMonth = YearMonth.from(selectedDate);

        setUndecorated(false);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_WHITE);
        setLayout(new BorderLayout());

        // Blue header
        JPanel header = new JPanel(new BorderLayout(0, 2));
        header.setBackground(Theme.PRIMARY);
        header.setBorder(new EmptyBorder(18, 22, 18, 22));

        yearLabel.setFont(Theme.regular(14f));
        yearLabel.setForeground(new Color(255, 255, 255, 215));
        headerDateLabel.setFont(Theme.bold(26f));
        headerDateLabel.setForeground(Color.WHITE);

        header.add(yearLabel, BorderLayout.NORTH);
        header.add(headerDateLabel, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Month nav + grid
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(Theme.BG_WHITE);
        body.setBorder(new EmptyBorder(14, 18, 8, 18));

        JPanel nav = new JPanel(new BorderLayout());
        nav.setOpaque(false);

        JButton prevBtn = navButton("<");
        prevBtn.addActionListener(e -> {
            displayedMonth = displayedMonth.minusMonths(1);
            renderCalendar();
        });
        JButton nextBtn = navButton(">");
        nextBtn.addActionListener(e -> {
            displayedMonth = displayedMonth.plusMonths(1);
            renderCalendar();
        });

        monthLabel.setFont(Theme.bold(14.5f));
        monthLabel.setForeground(Theme.TEXT_PRIMARY);

        nav.add(prevBtn, BorderLayout.WEST);
        nav.add(monthLabel, BorderLayout.CENTER);
        nav.add(nextBtn, BorderLayout.EAST);
        body.add(nav, BorderLayout.NORTH);

        gridPanel.setOpaque(false);
        gridPanel.setPreferredSize(new Dimension(294, 240));
        body.add(gridPanel, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(Theme.BG_WHITE);
        footer.setBorder(new EmptyBorder(0, 12, 8, 12));

        RoundedButton cancelBtn = new RoundedButton("CANCEL", RoundedButton.Style.GHOST).cornerRadius(8);
        cancelBtn.setFont(Theme.bold(12.5f));
        cancelBtn.addActionListener(e -> {
            confirmedDate = null;
            dispose();
        });

        RoundedButton okBtn = new RoundedButton("OK", RoundedButton.Style.GHOST).cornerRadius(8);
        okBtn.setFont(Theme.bold(12.5f));
        okBtn.addActionListener(e -> {
            confirmedDate = selectedDate;
            dispose();
        });

        footer.add(cancelBtn);
        footer.add(okBtn);
        add(footer, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);

        updateHeader();
        renderCalendar();
        pack();
        setLocationRelativeTo(owner);
    }

    public static LocalDate pick(Window owner, LocalDate initialDate) {
        DatePickerDialog dialog = new DatePickerDialog(owner, initialDate);
        dialog.setVisible(true);
        return dialog.confirmedDate;
    }

    private void updateHeader() {
        yearLabel.setText(String.valueOf(selectedDate.getYear()));
        headerDateLabel.setText(selectedDate.format(HEADER_DAY_FMT));
    }

    private void renderCalendar() {
        monthLabel.setText(displayedMonth.format(MONTH_YEAR_FMT));
        gridPanel.removeAll();

        for (String wd : WEEKDAYS) {
            JLabel lbl = new JLabel(wd, SwingConstants.CENTER);
            lbl.setFont(Theme.bold(11.5f));
            lbl.setForeground(Theme.TEXT_MUTED);
            gridPanel.add(lbl);
        }

        LocalDate first = displayedMonth.atDay(1);
        int startOffset = first.getDayOfWeek().getValue() % 7; // Sunday = 0
        for (int i = 0; i < startOffset; i++) {
            gridPanel.add(new JLabel(""));
        }

        LocalDate today = LocalDate.now();
        int days = displayedMonth.lengthOfMonth();
        for (int day = 1; day <= days; day++) {
            LocalDate date = displayedMonth.atDay(day);
            DayCell cell = new DayCell(day, date.equals(selectedDate), date.equals(today));
            cell.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectedDate = date;
                    updateHeader();
                    renderCalendar();
                }
            });
            gridPanel.add(cell);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private static JButton navButton(String symbol) {
        boolean isLeft = "<".equals(symbol);
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Theme.enableQuality(g2);
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                if (isLeft) {
                    g2.drawLine(cx + 3, cy - 5, cx - 3, cy);
                    g2.drawLine(cx - 3, cy, cx + 3, cy + 5);
                } else {
                    g2.drawLine(cx - 3, cy - 5, cx + 3, cy);
                    g2.drawLine(cx + 3, cy, cx - 3, cy + 5);
                }
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(34, 30));
        return btn;
    }

    private static final class DayCell extends JPanel {
        private final int day;
        private final boolean selected;
        private final boolean today;
        private boolean hovered;

        DayCell(int day, boolean selected, boolean today) {
            this.day = day;
            this.selected = selected;
            this.today = today;
            setOpaque(false);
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

            g2.setFont(selected || today ? Theme.bold(13f) : Theme.regular(13f));
            g2.setColor(selected ? Color.WHITE : (today ? Theme.PRIMARY : Theme.TEXT_PRIMARY));
            FontMetrics fm = g2.getFontMetrics();
            String text = String.valueOf(day);
            int tx = (getWidth() - fm.stringWidth(text)) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
            g2.dispose();
        }
    }
}
