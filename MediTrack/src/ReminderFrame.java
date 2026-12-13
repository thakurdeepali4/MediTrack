
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ReminderFrame extends JFrame {

    private int userId;

    private JComboBox<MedicineChoice> medicineBox =
        new JComboBox<>();

    private JTextField dateField = new JTextField();
    private JTextField timeField = new JTextField();

    private JCheckBox activeBox =
        new JCheckBox("Active", true);

    private DefaultTableModel model;
    private JTable table;

    private ScheduledExecutorService scheduler;

    public ReminderFrame(int userId) {

        this.userId = userId;

        setTitle("MediTrack - Medicine Reminders");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder(
            "Set Medicine Reminder"));

        form.add(new JLabel("Select Medicine:"));
        form.add(medicineBox);

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Time (HH:MM):"));
        form.add(timeField);

        form.add(activeBox);

        JButton addButton = new JButton("Add Reminder");
        form.add(addButton);

        model = new DefaultTableModel(
            new String[]{
                "Reminder ID", "Medicine",
                "Date", "Time", "Active"
            }, 0
        );

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton deleteButton = new JButton("Delete Reminder");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel();

        buttons.add(deleteButton);
        buttons.add(refreshButton);

        add(form, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addReminder());
        deleteButton.addActionListener(e -> deleteReminder());
        refreshButton.addActionListener(e -> loadReminders());

        loadMedicines();
        loadReminders();

        // Check for due reminders every 30 seconds.
        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(
            this::checkDueReminders,
            5,
            30,
            TimeUnit.SECONDS
        );

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                scheduler.shutdownNow();
            }
        });
    }

    // Medicine item for the dropdown list
    private static class MedicineChoice {

        int id;
        String name;

        MedicineChoice(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private void loadMedicines() {

        medicineBox.removeAllItems();

        String sql = "SELECT medicine_id, medicine_name " +
                     "FROM medicines WHERE user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    medicineBox.addItem(
                        new MedicineChoice(
                            rs.getInt("medicine_id"),
                            rs.getString("medicine_name")
                        )
                    );
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Medicine loading error: " + ex.getMessage());
        }
    }

    private void addReminder() {

        MedicineChoice selected =
            (MedicineChoice) medicineBox.getSelectedItem();

        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                "Please add a medicine first.");
            return;
        }

        String date = dateField.getText().trim();
        String time = timeField.getText().trim();

        try {
            Date sqlDate = Date.valueOf(date);

            if (time.matches("\\d{2}:\\d{2}")) {
                time = time + ":00";
            }

            Time sqlTime = Time.valueOf(time);

            String sql = "INSERT INTO reminders " +
                "(medicine_id, user_id, reminder_date, " +
                "reminder_time, active) VALUES (?, ?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, selected.id);
                ps.setInt(2, userId);
                ps.setDate(3, sqlDate);
                ps.setTime(4, sqlTime);
                ps.setBoolean(5, activeBox.isSelected());

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                "Reminder added successfully!");

            dateField.setText("");
            timeField.setText("");
            activeBox.setSelected(true);

            loadReminders();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid date (YYYY-MM-DD) and time (HH:MM).\n"
                + ex.getMessage());
        }
    }

    private void loadReminders() {

        model.setRowCount(0);

        String sql =
            "SELECT r.reminder_id, m.medicine_name, " +
            "r.reminder_date, r.reminder_time, r.active " +
            "FROM reminders r " +
            "JOIN medicines m ON r.medicine_id = m.medicine_id " +
            "WHERE r.user_id=? ORDER BY r.reminder_date, r.reminder_time";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("reminder_id"),
                        rs.getString("medicine_name"),
                        rs.getDate("reminder_date"),
                        rs.getTime("reminder_time"),
                        rs.getBoolean("active") ? "Yes" : "No"
                    });
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Reminder loading error: " + ex.getMessage());
        }
    }

    private void deleteReminder() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a reminder.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete the selected reminder?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int reminderId = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        String sql = "DELETE FROM reminders " +
                     "WHERE reminder_id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, reminderId);
            ps.setInt(2, userId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Reminder deleted successfully!");

            loadReminders();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Could not delete reminder: " + ex.getMessage());
        }
    }

    // Information about a reminder that is due
    private static class DueReminder {

        int id;
        String medicine;
        String time;

        DueReminder(int id, String medicine, String time) {
            this.id = id;
            this.medicine = medicine;
            this.time = time;
        }
    }

    // Background reminder checking
    private void checkDueReminders() {

        ArrayList<DueReminder> dueList = new ArrayList<>();

        String selectSql =
            "SELECT r.reminder_id, m.medicine_name, r.reminder_time " +
            "FROM reminders r " +
            "JOIN medicines m ON r.medicine_id=m.medicine_id " +
            "WHERE r.user_id=? AND r.active=1 " +
            "AND r.reminder_date=CURDATE() " +
            "AND r.reminder_time<=CURTIME()";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(selectSql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    dueList.add(new DueReminder(
                        rs.getInt("reminder_id"),
                        rs.getString("medicine_name"),
                        rs.getString("reminder_time")
                    ));
                }
            }

            // Deactivate each reminder after it is triggered.
            String updateSql =
                "UPDATE reminders SET active=0 " +
                "WHERE reminder_id=? AND user_id=? AND active=1";

            ArrayList<DueReminder> triggered = new ArrayList<>();

            try (PreparedStatement update =
                     con.prepareStatement(updateSql)) {

                for (DueReminder reminder : dueList) {

                    update.setInt(1, reminder.id);
                    update.setInt(2, userId);

                    if (update.executeUpdate() > 0) {
                        String insertSql =
                            "INSERT INTO dose_logs " +
                            "(reminder_id, user_id, status) " +
                            "VALUES (?, ?, 'Pending')";
                        try (PreparedStatement logStatement = con.prepareStatement(insertSql)) {
                                logStatement.setInt(1, reminder.id);
                                logStatement.setInt(2, userId);
                                logStatement.executeUpdate();
                            }
                        triggered.add(reminder);
                    }
                }
            }

            if (!triggered.isEmpty()) {

                SwingUtilities.invokeLater(() -> {

                    for (DueReminder reminder : triggered) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Time to take your medicine!\n\n" +
                            "Medicine: " + reminder.medicine +
                            "\nScheduled time: " + reminder.time,
                            "MediTrack Reminder",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    }

                    loadReminders();
                });
            }

        } catch (Exception ex) {
            System.err.println(
                "Reminder checking error: " + ex.getMessage());
        }
    }
}