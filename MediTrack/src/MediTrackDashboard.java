import javax.swing.*;
import java.awt.*;

public class MediTrackDashboard extends JFrame {

    private int userId;
    private String userName;

    public MediTrackDashboard(int userId, String userName) {

        this.userId = userId;
        this.userName = userName;

        setTitle("MediTrack Dashboard");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel heading = new JLabel(
            "Welcome to MediTrack, " + userName
        );

        heading.setFont(new Font("Arial", Font.BOLD, 23));

        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));

        JButton medicineButton = new JButton("My Medicines");
        JButton reminderButton = new JButton("Reminders");
        JButton healthButton = new JButton("Health Records");
        JButton reportButton = new JButton("Reports");

        buttonPanel.add(medicineButton);
        buttonPanel.add(reminderButton);
        buttonPanel.add(healthButton);
        buttonPanel.add(reportButton);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(logoutButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        medicineButton.addActionListener(e ->
            new MedicineFrame(userId).setVisible(true)
        );

        reminderButton.addActionListener(e ->
            new ReminderFrame(userId).setVisible(true)
        );

        healthButton.addActionListener(e ->
            new HealthRecordFrame(userId).setVisible(true)
        );

        reportButton.addActionListener(e ->
            new ReportFrame(userId).setVisible(true)
        );

        logoutButton.addActionListener(e -> {
            dispose();
            new MediTrackAuth().setVisible(true);
        });

        add(mainPanel);
    }
}