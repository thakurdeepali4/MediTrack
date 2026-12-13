import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class ReportFrame extends JFrame {

    private int userId;

    private DefaultTableModel model;
    private JTable table;

    private JLabel summaryLabel = new JLabel("Loading report...");

    public ReportFrame(int userId) {

        this.userId = userId;

        setTitle("MediTrack - Reports and Dose History");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(
            new String[]{
                "Log ID", "Medicine", "Scheduled Date",
                "Scheduled Time", "Status", "Taken At"
            }, 0
        );

        table = new JTable(model);

        JButton takenButton = new JButton("Mark Taken");
        JButton missedButton = new JButton("Mark Missed");
        JButton refreshButton = new JButton("Refresh");
        JButton exportButton = new JButton("Export CSV");

        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(summaryLabel);

        JPanel bottomPanel = new JPanel();

        bottomPanel.add(takenButton);
        bottomPanel.add(missedButton);
        bottomPanel.add(refreshButton);
        bottomPanel.add(exportButton);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        takenButton.addActionListener(e -> updateStatus("Taken"));
        missedButton.addActionListener(e -> updateStatus("Missed"));
        refreshButton.addActionListener(e -> loadReport());
        exportButton.addActionListener(e -> exportCSV());

        loadReport();
    }

    private void loadReport() {

        model.setRowCount(0);

        String sql =
            "SELECT dl.log_id, m.medicine_name, " +
            "r.reminder_date, r.reminder_time, " +
            "dl.status, dl.taken_at " +
            "FROM dose_logs dl " +
            "LEFT JOIN reminders r " +
            "ON dl.reminder_id = r.reminder_id " +
            "LEFT JOIN medicines m " +
            "ON r.medicine_id = m.medicine_id " +
            "WHERE dl.user_id=? " +
            "ORDER BY r.reminder_date DESC, r.reminder_time DESC";

        int total = 0;
        int taken = 0;
        int missed = 0;
        int pending = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String status = rs.getString("status");

                    model.addRow(new Object[]{
                        rs.getInt("log_id"),
                        rs.getString("medicine_name"),
                        rs.getDate("reminder_date"),
                        rs.getTime("reminder_time"),
                        status,
                        rs.getTimestamp("taken_at")
                    });

                    total++;

                    if ("Taken".equalsIgnoreCase(status)) {
                        taken++;
                    } else if ("Missed".equalsIgnoreCase(status)) {
                        missed++;
                    } else {
                        pending++;
                    }
                }
            }

            summaryLabel.setText(
                "Total Doses: " + total +
                " | Taken: " + taken +
                " | Missed: " + missed +
                " | Pending: " + pending
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Report loading error: " + ex.getMessage());
        }
    }

    private void updateStatus(String status) {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a dose record.");
            return;
        }

        int logId = Integer.parseInt(
            model.getValueAt(row, 0).toString());

        String sql = "UPDATE dose_logs SET " +
            "status=?, taken_at=? " +
            "WHERE log_id=? AND user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);

            if ("Taken".equals(status)) {
                ps.setTimestamp(2,
                    new Timestamp(System.currentTimeMillis()));
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }

            ps.setInt(3, logId);
            ps.setInt(4, userId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Dose marked as " + status + ".");

            loadReport();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Status update error: " + ex.getMessage());
        }
    }

    private void exportCSV() {

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "There are no records to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
            new File("MediTrack_Dose_Report.csv"));

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter writer = new BufferedWriter(
            new OutputStreamWriter(
                new FileOutputStream(file),
                StandardCharsets.UTF_8))) {

            for (int col = 0; col < model.getColumnCount(); col++) {
                if (col > 0) writer.write(",");
                writer.write(csv(model.getColumnName(col)));
            }

            writer.newLine();

            for (int row = 0; row < model.getRowCount(); row++) {

                for (int col = 0; col < model.getColumnCount(); col++) {

                    if (col > 0) writer.write(",");

                    Object value = model.getValueAt(row, col);

                    writer.write(csv(
                        value == null ? "" : value.toString()
                    ));
                }

                writer.newLine();
            }

            JOptionPane.showMessageDialog(this,
                "Report exported successfully:\n" +
                file.getAbsolutePath());

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Export error: " + ex.getMessage());
        }
    }

    private String csv(String value) {

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}