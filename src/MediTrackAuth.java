import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class MediTrackAuth extends JFrame {

    private static final String URL =
        "jdbc:mysql://localhost:3306/meditrack_db?useSSL=false&serverTimezone=UTC";

    private static final String DB_USER = "root";

    private static final String DB_PASSWORD = "";

    private static final int ITERATIONS = 120000;

    // Hardcoded administrator login details
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    public MediTrackAuth() {
        setTitle("MediTrack - Medicine & Health Reminder");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("User Login", createLoginPanel());
        tabs.addTab("Register", createRegisterPanel());
        tabs.addTab("Admin Login", createAdminLoginPanel());

        add(tabs);
    }

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }

    // Admin login uses fixed credentials stored in this Java class.
    private JPanel createAdminLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(35, 25, 35, 25));

        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JButton login = new JButton("Admin Login");

        panel.add(new JLabel("Admin Username:"));
        panel.add(username);
        panel.add(new JLabel("Admin Password:"));
        panel.add(password);
        panel.add(new JLabel(""));
        panel.add(login);

        login.addActionListener(e -> {
            String enteredUsername = username.getText().trim();
            String enteredPassword = new String(password.getPassword());

            if (ADMIN_USERNAME.equals(enteredUsername) &&
                    ADMIN_PASSWORD.equals(enteredPassword)) {
                password.setText("");
                new AdminDashboard().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Invalid admin username or password.");
            }
        });
        return panel;
    }

    // Registration screen
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JTextField name = new JTextField();
        JTextField username = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();

        JButton register = new JButton("Register");

        panel.add(new JLabel("Full Name:"));
        panel.add(name);

        panel.add(new JLabel("Username:"));
        panel.add(username);

        panel.add(new JLabel("Email:"));
        panel.add(email);

        panel.add(new JLabel("Password:"));
        panel.add(password);

        panel.add(new JLabel(""));
        panel.add(register);

        register.addActionListener(e -> {
            String fullName = name.getText().trim();
            String userName = username.getText().trim();
            String userEmail = email.getText().trim();
            char[] pass = password.getPassword();

            if (fullName.isEmpty() || userName.isEmpty()
                    || userEmail.isEmpty() || pass.length < 8) {
                JOptionPane.showMessageDialog(this,
                    "Fill all fields. Password must be at least 8 characters.");
                return;
            }

            try {
                String hash = hashPassword(pass);

                String sql = "INSERT INTO users " +
                    "(name, username, email, password, password_hash) " +
                    "VALUES (?, ?, ?, NULL, ?)";

                try (Connection con = getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, fullName);
                    ps.setString(2, userName);
                    ps.setString(3, userEmail);
                    ps.setString(4, hash);

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this,
                        "Registration successful! You can now log in.");

                    name.setText("");
                    username.setText("");
                    email.setText("");
                    password.setText("");
                }

            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(this,
                    "Username or email already exists.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Registration error: " + ex.getMessage());
            } finally {
                java.util.Arrays.fill(pass, '\0');
            }
        });

        return panel;
    }

    // Login screen
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(35, 25, 35, 25));

        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JButton login = new JButton("Login");

        panel.add(new JLabel("Username or Email:"));
        panel.add(username);

        panel.add(new JLabel("Password:"));
        panel.add(password);

        panel.add(new JLabel(""));
        panel.add(login);

        login.addActionListener(e -> {
            String userName = username.getText().trim();
            char[] pass = password.getPassword();

            if (userName.isEmpty() || pass.length == 0) {
                JOptionPane.showMessageDialog(this,
                    "Enter your username and password.");
                return;
            }

            try {
                String sql = "SELECT user_id, name, password, password_hash " +
                    "FROM users WHERE username = ? OR email = ?";

                try (Connection con = getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, userName);
                    ps.setString(2, userName);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            JOptionPane.showMessageDialog(this,
                                "Account not found.");
                            return;
                        }

                        int userId = rs.getInt("user_id");
                        String fullName = rs.getString("name");
                        String oldPassword = rs.getString("password");
                        String storedHash = rs.getString("password_hash");

                        boolean valid = false;

                        if (storedHash != null && !storedHash.isEmpty()) {
                            valid = verifyPassword(pass, storedHash);
                        } else if (oldPassword != null) {
                            // Support an existing legacy account.
                            valid = oldPassword.equals(new String(pass));

                            // Upgrade the old password after successful login.
                            if (valid) {
                                String newHash = hashPassword(pass);

                                try (PreparedStatement update =
                                    con.prepareStatement(
                                        "UPDATE users SET password_hash = ?, " +
                                        "password = NULL WHERE user_id = ?")) {

                                    update.setString(1, newHash);
                                    update.setInt(2, userId);
                                    update.executeUpdate();
                                }
                            }
                        }

                        if (valid) {
                                        password.setText("");
                                        new MediTrackDashboard(userId, fullName).setVisible(true);
                                        dispose();
                            } else {
                            JOptionPane.showMessageDialog(this,
                                "Incorrect password.");
                        }
                    }
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Login error: " + ex.getMessage());
            } finally {
                java.util.Arrays.fill(pass, '\0');
            }
        });

        return panel;
    }

    // Generate a secure password hash using PBKDF2
    private String hashPassword(char[] password) throws Exception {
        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password, salt, ITERATIONS, 256);

        byte[] hash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec).getEncoded();

        spec.clearPassword();

        return ITERATIONS + "$"
            + Base64.getEncoder().encodeToString(salt) + "$"
            + Base64.getEncoder().encodeToString(hash);
    }

    // Verify the entered password
    private boolean verifyPassword(char[] password, String storedHash)
            throws Exception {

        String[] parts = storedHash.split("\\$");

        if (parts.length != 3) {
            return false;
        }

        int iterations = Integer.parseInt(parts[0]);
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

        PBEKeySpec spec = new PBEKeySpec(
            password, salt, iterations, expectedHash.length * 8);

        byte[] actualHash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec).getEncoded();

        spec.clearPassword();

        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MediTrackAuth().setVisible(true);
        });
    }
}