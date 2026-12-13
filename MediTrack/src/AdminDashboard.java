import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("MediTrack - Admin Dashboard");
        setSize(850, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("Admin Dashboard - System Overview");
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        main.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 20));
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
        stats.add(createStatPanel("Registered Users", count("users")));
        stats.add(createStatPanel("Medicines", count("medicines")));
        stats.add(createStatPanel("Reminders", count("reminders")));
        stats.add(createStatPanel("Health Records", count("health_records")));
        center.add(stats, BorderLayout.NORTH);

        JPanel actions = new JPanel(new GridLayout(2, 3, 12, 12));
        addAction(actions, "Manage Users", "users");
        addAction(actions, "View All Medicines", "medicines");
        addAction(actions, "View All Reminders", "reminders");
        addAction(actions, "View Health Records", "health_records");
        addAction(actions, "View Dose History", "dose_logs");
        center.add(actions, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new MediTrackAuth().setVisible(true);
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(logout);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private JPanel createStatPanel(String title, int value) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(15, 8, 15, 8)));
        JLabel number = new JLabel(String.valueOf(value), SwingConstants.CENTER);
        number.setFont(new Font("Arial", Font.BOLD, 26));
        JLabel name = new JLabel(title, SwingConstants.CENTER);
        panel.add(number);
        panel.add(name);
        return panel;
    }

    private int count(String table) {
        String[] allowed = {"users", "medicines", "reminders", "health_records"};
        for (String item : allowed) {
            if (item.equals(table)) {
                try (Connection con = DBConnection.getConnection();
                     Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    if (rs.next()) return rs.getInt(1);
                } catch (Exception ex) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private void addAction(JPanel panel, String title, String table) {
        JButton button = new JButton(title);
        button.addActionListener(e -> new AdminDataFrame(table).setVisible(true));
        panel.add(button);
    }
}
