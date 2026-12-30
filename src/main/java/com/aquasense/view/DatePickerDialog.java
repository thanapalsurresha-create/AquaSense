package com.aquasense.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Small calendar: the user clicks a day instead of typing the date. Future days are disabled. */
public class DatePickerDialog extends JDialog {
    private static final Color PRIMARY = new Color(14, 116, 144);
    private YearMonth shown;
    private LocalDate picked;
    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel daysPanel = new JPanel(new GridLayout(0, 7, 4, 4));

    public DatePickerDialog(Window owner, LocalDate start) {
        super(owner, "Pick a date", ModalityType.APPLICATION_MODAL);
        shown = YearMonth.from(start == null ? LocalDate.now() : start);

        JButton prev = new JButton("<");
        JButton next = new JButton(">");
        prev.addActionListener(e -> { shown = shown.minusMonths(1); drawDays(); });
        next.addActionListener(e -> { shown = shown.plusMonths(1); drawDays(); });
        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.add(prev, BorderLayout.WEST);
        top.add(monthLabel, BorderLayout.CENTER);
        top.add(next, BorderLayout.EAST);

        JButton today = new JButton("Today");
        today.addActionListener(e -> { picked = LocalDate.now(); dispose(); });

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(top, BorderLayout.NORTH);
        root.add(daysPanel, BorderLayout.CENTER);
        root.add(today, BorderLayout.SOUTH);
        setContentPane(root);
        drawDays();
        setSize(330, 320);
        setLocationRelativeTo(owner);
    }

    private void drawDays() {
        monthLabel.setText(shown.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)));
        daysPanel.removeAll();
        for (String d : new String[] {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"}) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setForeground(Color.GRAY);
            daysPanel.add(l);
        }
        int blanks = shown.atDay(1).getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        for (int i = 0; i < blanks; i++) {
            daysPanel.add(new JLabel(""));
        }
        for (int day = 1; day <= shown.lengthOfMonth(); day++) {
            LocalDate date = shown.atDay(day);
            JButton b = new JButton(String.valueOf(day));
            b.setMargin(new java.awt.Insets(2, 2, 2, 2));
            b.setEnabled(!date.isAfter(LocalDate.now()));   // no future dates
            if (date.equals(LocalDate.now())) {
                b.setBackground(PRIMARY);
                b.setForeground(Color.WHITE);
            }
            b.addActionListener(e -> { picked = date; dispose(); });
            daysPanel.add(b);
        }
        daysPanel.revalidate();
        daysPanel.repaint();
    }

    /** Shows the calendar and returns the chosen date, or null if closed. */
    public LocalDate pick() {
        setVisible(true);
        return picked;
    }
}
