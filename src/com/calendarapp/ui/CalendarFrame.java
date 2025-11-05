package com.calendarapp.ui;

import com.calendarapp.controller.AppController;
import com.calendarapp.model.Event;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * A basic monthly calendar UI with event list and simple event CRUD dialogs.
 */
public class CalendarFrame extends JFrame {
    private AppController controller;
    private YearMonth currentMonth;
    private JPanel calendarPanel;
    private JLabel monthLabel;
    private JList<Event> eventList;
    private DefaultListModel<Event> eventListModel;
    private LocalDate selectedDate;

    public CalendarFrame(AppController controller) {
        this.controller = controller;
        this.currentMonth = YearMonth.now();
        this.selectedDate = LocalDate.now();

        setTitle("Calendar - " + controller.getCurrentUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900,600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        JPanel nav = new JPanel();
        JButton prev = new JButton("<");
        JButton next = new JButton(">");
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(monthLabel.getFont().deriveFont(18f));
        nav.add(prev); nav.add(monthLabel); nav.add(next);
        top.add(nav, BorderLayout.CENTER);

        JButton logout = new JButton("Logout");
        top.add(logout, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        calendarPanel = new JPanel(new GridLayout(0,7));
        add(calendarPanel, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout());
        eventListModel = new DefaultListModel<>();
        eventList = new JList<>(eventListModel);
        right.add(new JScrollPane(eventList), BorderLayout.CENTER);

        JPanel rightButtons = new JPanel();
        JButton add = new JButton("Add Event");
        JButton edit = new JButton("Edit");
        JButton del = new JButton("Delete");
        rightButtons.add(add); rightButtons.add(edit); rightButtons.add(del);
        right.add(rightButtons, BorderLayout.SOUTH);
        right.setPreferredSize(new Dimension(320,0));
        add(right, BorderLayout.EAST);

        prev.addActionListener((ActionEvent e)->{ currentMonth = currentMonth.minusMonths(1); refreshCalendar(); });
        next.addActionListener((ActionEvent e)->{ currentMonth = currentMonth.plusMonths(1); refreshCalendar(); });
        logout.addActionListener((ActionEvent e)->{ controller.logout(); this.dispose(); new LoginFrame(); });

        add.addActionListener((ActionEvent e)->{ openEventDialog(null); });
        edit.addActionListener((ActionEvent e)->{
            Event sel = eventList.getSelectedValue();
            if (sel==null) { JOptionPane.showMessageDialog(this,"Select event"); return; }
            openEventDialog(sel);
        });
        del.addActionListener((ActionEvent e)->{
            Event sel = eventList.getSelectedValue();
            if (sel==null) { JOptionPane.showMessageDialog(this,"Select event"); return; }
            int r = JOptionPane.showConfirmDialog(this,"Delete event?","Confirm",JOptionPane.YES_NO_OPTION);
            if (r==JOptionPane.YES_OPTION) {
                controller.deleteEvent(sel.getId());
                refreshCalendar();
            }
        });

        refreshCalendar();
        setVisible(true);
    }

    private void refreshCalendar() {
        calendarPanel.removeAll();
        monthLabel.setText(currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + currentMonth.getYear());

        // Weekday headers
        String[] headers = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
        for (String h : headers) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            calendarPanel.add(lbl);
        }

        LocalDate first = currentMonth.atDay(1);
        int startDay = first.getDayOfWeek().getValue() % 7; // shift so Sunday=0
        int days = currentMonth.lengthOfMonth();

        // empty cells before first day
        for (int i=0;i<startDay;i++) calendarPanel.add(new JLabel(""));

        for (int d=1; d<=days; d++) {
            LocalDate date = currentMonth.atDay(d);
            JButton btn = new JButton(String.valueOf(d));
            btn.setMargin(new Insets(2,2,2,2));
            btn.addActionListener((e)->{
                selectedDate = date;
                loadEventsForSelectedDate();
            });
            // mark if events exist
            if (!controller.getEventsForUserOn(date).isEmpty()) {
                btn.setBackground(new Color(220,235,255));
            }
            calendarPanel.add(btn);
        }

        // fill rest cells to keep grid consistent
        int totalCells = 7 * ((calendarPanel.getComponentCount() + 6) / 7);
        while (calendarPanel.getComponentCount() < totalCells) calendarPanel.add(new JLabel(""));
        calendarPanel.revalidate();
        calendarPanel.repaint();
        loadEventsForSelectedDate();
    }

    private void loadEventsForSelectedDate() {
        eventListModel.clear();
        for (Event e : controller.getEventsForUserOn(selectedDate)) eventListModel.addElement(e);
    }

    private void openEventDialog(Event existing) {
        JTextField title = new JTextField();
        JTextField time = new JTextField("HH:MM (optional)");
        JTextArea desc = new JTextArea(6,20);
        if (existing != null) {
            title.setText(existing.getTitle());
            desc.setText(existing.getDescription());
            time.setText(existing.getTime()!=null?existing.getTime().toString():"");
        }

        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new GridLayout(0,1));
        top.add(new JLabel("Date: " + selectedDate.toString()));
        top.add(new JLabel("Title:")); top.add(title);
        top.add(new JLabel("Time (HH:MM):")); top.add(time);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(desc), BorderLayout.CENTER);

        int r = JOptionPane.showConfirmDialog(this, p, existing==null?"Add Event":"Edit Event", JOptionPane.OK_CANCEL_OPTION);
        if (r==JOptionPane.OK_OPTION) {
            String t = title.getText().trim();
            String d = desc.getText().trim();
            String tm = time.getText().trim();
            java.time.LocalTime lt = null;
            try {
                if (!tm.isEmpty() && !tm.equals("HH:MM (optional)")) lt = java.time.LocalTime.parse(tm);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"Invalid time format. Use HH:MM","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (existing==null) {
                controller.addEvent(t,d,selectedDate,lt);
            } else {
                existing.setTitle(t);
                existing.setDescription(d);
                existing.setTime(lt);
                existing.setDate(selectedDate);
                controller.updateEvent(existing);
            }
            refreshCalendar();
        }
    }
}
