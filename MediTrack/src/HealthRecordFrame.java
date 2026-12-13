import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class HealthRecordFrame extends JFrame {

    private int userId;

    private JTextField weightField = new JTextField();
    private JTextField bpField = new JTextField();
    private JTextField temperatureField = new JTextField();
    private JTextField dateField = new JTextField();
    private JTextField notesField = new JTextField();

    private DefaultTableModel model;
    private JTable table;

    public HealthRecordFrame(int userId) {

        this.userId = userId;

        setTitle("MediTrack - Health Records");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder(
            "Health Record Details"));

        form.add(new JLabel("Weight (kg):"));
        form.add(weightField);

        form.add(new JLabel("Blood Pressure:"));
        form.add(bpField);

        form.add(new JLabel("Temperature:"));
        form.add(temperatureField);

        form.add(new JLabel("Record Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Notes:"));
        form.add(notesField);

        JButton addButton = new JButton("Add Record");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear");

        model = new DefaultTableModel(
            new String[]{
                "Record ID", "Weight", "Blood Pressure",
                "Temperature", "Date", "Notes"
            }, 0
        );

        table = new JTable(model);

        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(clearButton);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addRecord());
        updateButton.addActionListener(e -> updateRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        refreshButton.addActionListener(e -> loadRecords());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedRecord();
            }
        });

        loadRecords();
    }

    private BigDecimal decimalOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return new BigDecimal(value.trim());
    }

    private void setDecimal(
        PreparedStatement ps, int index, BigDecimal value
    ) throws SQLException {

        if (value == null) {
            ps.setNull(index, Types.DECIMAL);
        } else {
            ps.setBigDecimal(index, value);
        }
    }

    private void addRecord() {

        String sql = "INSERT INTO health_records " +
            "(user_id, weight, blood_pressure, temperature, " +
            "record_date, notes) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Date recordDate = Date.valueOf(dateField.getText().trim());

            BigDecimal weight = decimalOrNull(weightField.getText());
            BigDecimal temperature =
                decimalOrNull(temperatureField.getText());

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);
                setDecimal(ps, 2, weight);
                ps.setString(3, emptyToNull(bpField.getText()));
                setDecimal(ps, 4, temperature);
                ps.setDate(5, recordDate);
                ps.setString(6, emptyToNull(notesField.getText()));

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                "Health record added successfully!");

            clearFields();
            loadRecords();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Please check your values and date.\n" +
                ex.getMessage());
        }
    }

    private void updateRecord() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Select a record to update.");
            return;
        }

        String sql = "UPDATE health_records SET " +
            "weight=?, blood_pressure=?, temperature=?, " +
            "record_date=?, notes=? " +
            "WHERE record_id=? AND user_id=?";

        try {
            Date recordDate = Date.valueOf(dateField.getText().trim());

            BigDecimal weight = decimalOrNull(weightField.getText());
            BigDecimal temperature =
                decimalOrNull(temperatureField.getText());

            int recordId = Integer.parseInt(
                model.getValueAt(row, 0).toString());

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                setDecimal(ps, 1, weight);
                ps.setString(2, emptyToNull(bpField.getText()));
                setDecimal(ps, 3, temperature);
                ps.setDate(4, recordDate);
                ps.setString(5, emptyToNull(notesField.getText()));
                ps.setInt(6, recordId);
                ps.setInt(7, userId);

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                "Health record updated successfully!");

            clearFields();
            loadRecords();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Update error: " + ex.getMessage());
        }
    }

    private void deleteRecord() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Select a record to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this, "Delete this health record?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int recordId = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        String sql = "DELETE FROM health_records " +
            "WHERE record_id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recordId);
            ps.setInt(2, userId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Health record deleted.");

            clearFields();
            loadRecords();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Delete error: " + ex.getMessage());
        }
    }

    private void loadRecords() {

        model.setRowCount(0);

        String sql = "SELECT * FROM health_records " +
            "WHERE user_id=? ORDER BY record_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("record_id"),
                        rs.getBigDecimal("weight"),
                        rs.getString("blood_pressure"),
                        rs.getBigDecimal("temperature"),
                        rs.getDate("record_date"),
                        rs.getString("notes")
                    });
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Loading error: " + ex.getMessage());
        }
    }

    private String emptyToNull(String value) {
        return value.trim().isEmpty() ? null : value.trim();
    }

    private String valueAt(int row, int col) {
        Object value = model.getValueAt(row, col);
        return value == null ? "" : value.toString();
    }

    private void showSelectedRecord() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        weightField.setText(valueAt(row, 1));
        bpField.setText(valueAt(row, 2));
        temperatureField.setText(valueAt(row, 3));
        dateField.setText(valueAt(row, 4));
        notesField.setText(valueAt(row, 5));
    }

    private void clearFields() {
        weightField.setText("");
        bpField.setText("");
        temperatureField.setText("");
        dateField.setText("");
        notesField.setText("");
        table.clearSelection();
    }
}