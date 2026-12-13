
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MedicineFrame extends JFrame {

    private int userId;

    private JTextField nameField = new JTextField();
    private JTextField dosageField = new JTextField();
    private JTextField frequencyField = new JTextField();
    private JTextField startField = new JTextField();
    private JTextField endField = new JTextField();
    private JTextField instructionsField = new JTextField();

    private JTable table;
    private DefaultTableModel model;

    public MedicineFrame(int userId) {

        this.userId = userId;

        setTitle("MediTrack - My Medicines");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder(
            "Medicine Details"));

        form.add(new JLabel("Medicine Name:"));
        form.add(nameField);

        form.add(new JLabel("Dosage:"));
        form.add(dosageField);

        form.add(new JLabel("Frequency:"));
        form.add(frequencyField);

        form.add(new JLabel("Start Date (YYYY-MM-DD):"));
        form.add(startField);

        form.add(new JLabel("End Date (YYYY-MM-DD):"));
        form.add(endField);

        form.add(new JLabel("Instructions:"));
        form.add(instructionsField);

        model = new DefaultTableModel(
            new String[]{
                "ID", "Medicine", "Dosage", "Frequency",
                "Start Date", "End Date", "Instructions"
            }, 0
        );

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton addButton = new JButton("Add Medicine");
        JButton updateButton = new JButton("Update Medicine");
        JButton deleteButton = new JButton("Delete Medicine");
        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear Fields");

        JPanel buttons = new JPanel(new FlowLayout());

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        buttons.add(clearButton);

        add(form, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addMedicine());
        updateButton.addActionListener(e -> updateMedicine());
        deleteButton.addActionListener(e -> deleteMedicine());
        refreshButton.addActionListener(e -> loadMedicines());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedMedicine();
            }
        });

        loadMedicines();
    }

    private void addMedicine() {

        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Medicine name is required.");
            return;
        }

        String sql = "INSERT INTO medicines " +
            "(user_id, medicine_name, dosage, frequency, " +
            "start_date, end_date, instructions) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, nameField.getText().trim());
            ps.setString(3, dosageField.getText().trim());
            ps.setString(4, frequencyField.getText().trim());

            setDateOrNull(ps, 5, startField.getText());
            setDateOrNull(ps, 6, endField.getText());

            ps.setString(7, instructionsField.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Medicine added successfully!");

            clearFields();
            loadMedicines();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error: " + ex.getMessage());
        }
    }

    private void updateMedicine() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Select a medicine to update.");
            return;
        }

        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Medicine name is required.");
            return;
        }

        int medicineId = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        String sql = "UPDATE medicines SET " +
            "medicine_name=?, dosage=?, frequency=?, " +
            "start_date=?, end_date=?, instructions=? " +
            "WHERE medicine_id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, dosageField.getText().trim());
            ps.setString(3, frequencyField.getText().trim());

            setDateOrNull(ps, 4, startField.getText());
            setDateOrNull(ps, 5, endField.getText());

            ps.setString(6, instructionsField.getText().trim());
            ps.setInt(7, medicineId);
            ps.setInt(8, userId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Medicine updated successfully!");

            clearFields();
            loadMedicines();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error: " + ex.getMessage());
        }
    }

    private void deleteMedicine() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Select a medicine to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this medicine?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int medicineId = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        String sql = "DELETE FROM medicines " +
            "WHERE medicine_id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicineId);
            ps.setInt(2, userId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Medicine deleted successfully!");

            clearFields();
            loadMedicines();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Could not delete medicine. Check whether reminders " +
                "or dose logs reference it.\n" + ex.getMessage());
        }
    }

    private void loadMedicines() {

        model.setRowCount(0);

        String sql = "SELECT * FROM medicines WHERE user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("medicine_id"),
                        rs.getString("medicine_name"),
                        rs.getString("dosage"),
                        rs.getString("frequency"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
                        rs.getString("instructions")
                    });
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Loading error: " + ex.getMessage());
        }
    }

    private void showSelectedMedicine() {

        int row = table.getSelectedRow();

        if (row == -1) {
            return;
        }

        nameField.setText(valueAt(row, 1));
        dosageField.setText(valueAt(row, 2));
        frequencyField.setText(valueAt(row, 3));
        startField.setText(valueAt(row, 4));
        endField.setText(valueAt(row, 5));
        instructionsField.setText(valueAt(row, 6));
    }

    private String valueAt(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void setDateOrNull(
        PreparedStatement ps, int index, String value
    ) throws Exception {

        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index,
                Date.valueOf(value.trim()));
        }
    }

    private void clearFields() {
        nameField.setText("");
        dosageField.setText("");
        frequencyField.setText("");
        startField.setText("");
        endField.setText("");
        instructionsField.setText("");
        table.clearSelection();
    }
}
