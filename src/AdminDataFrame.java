import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDataFrame extends JFrame {

    private final String table;
    private JTable dataTable;
    private DefaultTableModel model;

    public AdminDataFrame(String table) {
        this.table = table;
        setTitle("Admin - " + table.replace('_', ' '));
        setSize(950, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel();
        dataTable = new JTable(model);
        add(new JScrollPane(dataTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadData());
        buttons.add(refresh);

        if ("users".equals(table)) {
            JButton delete = new JButton("Delete Selected User");
            delete.addActionListener(e -> deleteUser());
            buttons.add(delete);
        }

        add(buttons, BorderLayout.SOUTH);
        loadData();
    }

    private String getQuery() {
        switch (table) {
            case "users":
                return "SELECT user_id, name, username, email FROM users ORDER BY user_id";
            case "medicines":
                return "SELECT m.medicine_id, u.name AS user_name, m.medicine_name, " +
                       "m.dosage, m.frequency, m.start_date, m.end_date, m.instructions " +
                       "FROM medicines m JOIN users u ON m.user_id=u.user_id ORDER BY m.medicine_id";
            case "reminders":
                return "SELECT r.reminder_id, u.name AS user_name, m.medicine_name, " +
                       "r.reminder_date, r.reminder_time, r.active FROM reminders r " +
                       "JOIN users u ON r.user_id=u.user_id " +
                       "JOIN medicines m ON r.medicine_id=m.medicine_id ORDER BY r.reminder_id";
            case "health_records":
                return "SELECT h.record_id, u.name AS user_name, h.weight, h.blood_pressure, " +
                       "h.temperature, h.record_date, h.notes FROM health_records h " +
                       "JOIN users u ON h.user_id=u.user_id ORDER BY h.record_date DESC";
            case "dose_logs":
                return "SELECT d.log_id, u.name AS user_name, m.medicine_name, " +
                       "d.status, d.taken_at FROM dose_logs d " +
                       "JOIN users u ON d.user_id=u.user_id " +
                       "JOIN reminders r ON d.reminder_id=r.reminder_id " +
                       "JOIN medicines m ON r.medicine_id=m.medicine_id ORDER BY d.log_id DESC";
            default:
                throw new IllegalArgumentException("Unknown data section");
        }
    }

    private void loadData() {
        model.setRowCount(0);
        model.setColumnCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(getQuery())) {

            ResultSetMetaData meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                model.addColumn(meta.getColumnLabel(i));
            }
            while (rs.next()) {
                Object[] row = new Object[meta.getColumnCount()];
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to load records: " + ex.getMessage());
        }
    }

    private void deleteUser() {
        int selectedRow = dataTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a user first.");
            return;
        }

        int userId = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());
        String userName = model.getValueAt(selectedRow, 1).toString();
        int choice = JOptionPane.showConfirmDialog(this,
            "Delete user " + userName + " and all associated records?",
            "Confirm User Deletion", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM users WHERE user_id=?")) {
                ps.setInt(1, userId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User deleted successfully.");
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Unable to delete user: " + ex.getMessage());
            }
        }
    }
}
