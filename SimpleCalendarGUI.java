package simplecalendar;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.*;
import java.util.*;
import java.util.List;

public class SimpleCalendarGUI extends JFrame {
    private JTextField yearField;
    private JTextField monthField;
    private JTextArea calendarTextArea;
    private DefaultListModel<String> eventListModel;
    private JList<String> eventList;
    private List<String> eventDetailsList;

    public SimpleCalendarGUI() {
        setTitle("Simple Calendar");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.add(new JLabel("Year:"));
        yearField = new JTextField();
        inputPanel.add(yearField);
        inputPanel.add(new JLabel("Month:"));
        monthField = new JTextField();
        inputPanel.add(monthField);

        JButton generateButton = new JButton("Generate Calendar");
        generateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                generateCalendar();
            }
        });
        inputPanel.add(generateButton);
        add(inputPanel, BorderLayout.NORTH);

        calendarTextArea = new JTextArea();
        calendarTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(calendarTextArea), BorderLayout.CENTER);

        JPanel eventPanel = new JPanel(new BorderLayout());
        eventListModel = new DefaultListModel<>();
        eventList = new JList<>(eventListModel);
        JScrollPane eventScrollPane = new JScrollPane(eventList);
        eventPanel.add(eventScrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3));
        JButton addButton = new JButton("Add Event");
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addEvent();
            }
        });
        JButton editButton = new JButton("Edit Event");
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editEvent();
            }
        });
        JButton deleteButton = new JButton("Delete Event");
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteEvent();
            }
        });
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        eventPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(eventPanel, BorderLayout.SOUTH);

        eventDetailsList = new ArrayList<>();
    }

    private void generateCalendar() {
        int selectedYear;
        int selectedMonth;

        try {
            selectedYear = Integer.parseInt(yearField.getText());
            selectedMonth = Integer.parseInt(monthField.getText()) - 1; // Adjust for 0-based month index
        } catch (NumberFormatException e) {
            calendarTextArea.setText("Invalid input. Please enter valid year and month.");
            return;
        }

        GregorianCalendar gCal = new GregorianCalendar(selectedYear, selectedMonth, 1);
        int days = gCal.getActualMaximum(Calendar.DAY_OF_MONTH);
        int startInWeek = gCal.get(Calendar.DAY_OF_WEEK);

        int totalWeeks = gCal.getActualMaximum(Calendar.WEEK_OF_MONTH);

        int count = 1;
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        StringBuilder sb = new StringBuilder();
        sb.append(months[selectedMonth]).append(" ").append(selectedYear).append("\n\n");
        sb.append("SU MO TU WE TH FR SA\n");

        for (int i = 1; i <= totalWeeks; i++) {
            sb.append("\n");
            for (int j = 1; j <= 7; j++) {
                if (count < startInWeek || count - startInWeek + 1 > days) {
                    sb.append("   ");
                } else {
                    sb.append(String.format("%2d ", count - startInWeek + 1));
                }
                count++;
            }
            sb.append("\n");
        }

        calendarTextArea.setText(sb.toString());
    }

    private void addEvent() {
        String title = JOptionPane.showInputDialog(this, "Enter event title:");
        if (title != null && !title.isEmpty()) {
            String description = JOptionPane.showInputDialog(this, "Enter event description:");
            if (description == null) {
                return;
            }

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String dateTimeStr = JOptionPane.showInputDialog(this, "Enter event date and time (YYYY-MM-DD HH:MM):");
            if (dateTimeStr == null) {
                return;
            }

            Date dateTime;
            try {
                dateTime = dateFormat.parse(dateTimeStr);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date time format. Please use YYYY-MM-DD HH:MM.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String eventStr = title + " - " + dateTimeStr;
            eventListModel.addElement(eventStr);
            eventDetailsList.add(description);
        }
        int option = JOptionPane.showConfirmDialog(this, "Do you want to set a reminder?", "Event Reminder", JOptionPane.YES_NO_OPTION);
        boolean reminder = (option == JOptionPane.YES_OPTION);
    }

    private void editEvent() {
        String selectedEvent = eventList.getSelectedValue();
        if (selectedEvent == null) {
            JOptionPane.showMessageDialog(this, "Please select an event to edit.", "Edit Event", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedIndex = eventList.getSelectedIndex();
        String[] parts = selectedEvent.split(" - ");
        String title = JOptionPane.showInputDialog(this, "Enter event title:", parts[0]);
        if (title != null && !title.isEmpty()) {
            String description = JOptionPane.showInputDialog(this, "Enter event description:", eventDetailsList.get(selectedIndex));
            if (description == null) {
                return;
            }

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String dateTimeStr = JOptionPane.showInputDialog(this, "Enter event date and time (YYYY-MM-DD HH:MM):", parts[1]);
            if (dateTimeStr == null) {
                return;
            }

            Date dateTime;
            try {
                dateTime = dateFormat.parse(dateTimeStr);
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date time format. Please use YYYY-MM-DD HH:MM.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String updatedEventStr = title + " - " + dateTimeStr;
            eventListModel.set(selectedIndex, updatedEventStr);
            eventDetailsList.set(selectedIndex, description);
        }
    }

    private void deleteEvent() {
        String selectedEvent = eventList.getSelectedValue();
        if (selectedEvent == null) {
            JOptionPane.showMessageDialog(this, "Please select an event to delete.", "Delete Event", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedIndex = eventList.getSelectedIndex();
        eventListModel.remove(selectedIndex);
        eventDetailsList.remove(selectedIndex);


    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new SimpleCalendarGUI().setVisible(true);
            }
        });
    }
}
