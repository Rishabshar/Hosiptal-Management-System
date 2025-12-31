import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class HospitalManagementSystem extends JFrame {

    // DB connection details
    private static final String URL = "jdbc:mysql://" + System.getenv("DB_HOST") + ":" + System.getenv("DB_PORT") + "/" + System.getenv("DB_NAME");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HospitalManagementSystem app = new HospitalManagementSystem();
            app.setVisible(true);
        });
    }

    public HospitalManagementSystem() {
        setTitle("Hospital Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 200);
        setLocationRelativeTo(null);

        // Main Panel with BorderLayout
        setLayout(new BorderLayout());

        // Title Panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Hospital Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Panel for buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 30));
        JButton addBtn = new JButton("Add Patient");
        JButton viewBtn = new JButton("View Patients");
        JButton deleteBtn = new JButton("Delete Patient");
        JButton updateBtn = new JButton("Update Patient");

        // Style buttons
        Dimension btnSize = new Dimension(150, 40);
        addBtn.setPreferredSize(btnSize);
        viewBtn.setPreferredSize(btnSize);
        deleteBtn.setPreferredSize(btnSize);
        updateBtn.setPreferredSize(btnSize);

        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(updateBtn);

        add(buttonPanel, BorderLayout.CENTER);

        // Add Patient Button
        addBtn.addActionListener(e -> {
            JTextField txtId = new JTextField();
            JTextField txtName = new JTextField();
            JTextField txtAge = new JTextField();
            JTextField txtPhone = new JTextField();
            JTextField txtGender = new JTextField();

            JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
            panel.add(new JLabel("Patient ID:"));
            panel.add(txtId);
            panel.add(new JLabel("Patient Name:"));
            panel.add(txtName);
            panel.add(new JLabel("Patient Age:"));
            panel.add(txtAge);
            panel.add(new JLabel("Patient Phone:"));
            panel.add(txtPhone);
            panel.add(new JLabel("Patient Gender:"));
            panel.add(txtGender);

            int result = JOptionPane.showConfirmDialog(this, panel, "Add New Patient",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                String id = txtId.getText().trim();
                String name = txtName.getText().trim();
                String age = txtAge.getText().trim();
                String phone = txtPhone.getText().trim();
                String gender = txtGender.getText().trim();

                if (id.isEmpty() || name.isEmpty() || age.isEmpty() || phone.isEmpty() || gender.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "⚠ Please fill all fields before adding.");
                    return;
                }

                try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                    String sql = "INSERT INTO patients(id, name, age, phone, gender) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement pst = conn.prepareStatement(sql);

                    pst.setInt(1, Integer.parseInt(id));
                    pst.setString(2, name);
                    pst.setInt(3, Integer.parseInt(age));
                    pst.setString(4, phone);
                    pst.setString(5, gender);

                    int rows = pst.executeUpdate();

                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "✅ Patient Added Successfully!");
                    }
                } catch (SQLIntegrityConstraintViolationException ex) {
                    JOptionPane.showMessageDialog(this, "⚠ Patient with ID " + id + " already exists.");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "⚠ Please enter valid numbers for ID and Age.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
                }
            }
        });

        // View Patients Button
        viewBtn.addActionListener(e -> {
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                String sql = "SELECT id, name, age, phone, gender FROM patients";
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql);

                StringBuilder details = new StringBuilder();
                while (rs.next()) {
                    details.append("ID: ").append(rs.getInt("id"))
                            .append(", Name: ").append(rs.getString("name"))
                            .append(", Age: ").append(rs.getInt("age"))
                            .append(", Phone: ").append(rs.getString("phone"))
                            .append(", Gender: ").append(rs.getString("gender"))
                            .append("\n");
                }

                if (details.length() == 0) {
                    details.append("No patients found in the database.");
                }

                JOptionPane.showMessageDialog(null, details.toString(), "Patient Records",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "❌ Error: " + ex.getMessage());
            }
        });

        // Delete Patient Button (with dropdown)
        deleteBtn.addActionListener(e -> {
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                String sql = "SELECT id FROM patients";
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql);

                JComboBox<String> comboBox = new JComboBox<>();
                while (rs.next()) {
                    comboBox.addItem(String.valueOf(rs.getInt("id")));
                }

                if (comboBox.getItemCount() == 0) {
                    JOptionPane.showMessageDialog(this, "⚠ No patients available to delete.");
                    return;
                }

                int option = JOptionPane.showConfirmDialog(this, comboBox,
                        "Select Patient ID to Delete", JOptionPane.OK_CANCEL_OPTION);

                if (option == JOptionPane.OK_OPTION) {
                    String selectedId = (String) comboBox.getSelectedItem();

                    String deleteSql = "DELETE FROM patients WHERE id = ?";
                    PreparedStatement pst = conn.prepareStatement(deleteSql);
                    pst.setInt(1, Integer.parseInt(selectedId));
                    int rows = pst.executeUpdate();

                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "✅ Patient Deleted Successfully!");
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        });

        // Update Patient Button (with dropdown)
        updateBtn.addActionListener(e -> {
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                String sql = "SELECT id FROM patients";
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql);

                JComboBox<String> comboBox = new JComboBox<>();
                while (rs.next()) {
                    comboBox.addItem(String.valueOf(rs.getInt("id")));
                }

                if (comboBox.getItemCount() == 0) {
                    JOptionPane.showMessageDialog(this, "⚠ No patients available to update.");
                    return;
                }

                int option = JOptionPane.showConfirmDialog(this, comboBox,
                        "Select Patient ID to Update", JOptionPane.OK_CANCEL_OPTION);

                if (option == JOptionPane.OK_OPTION) {
                    String selectedId = (String) comboBox.getSelectedItem();

                    JTextField txtName = new JTextField();
                    JTextField txtAge = new JTextField();
                    JTextField txtPhone = new JTextField();
                    JTextField txtGender = new JTextField();

                    JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
                    panel.add(new JLabel("Patient Name:"));
                    panel.add(txtName);
                    panel.add(new JLabel("Patient Age:"));
                    panel.add(txtAge);
                    panel.add(new JLabel("Patient Phone:"));
                    panel.add(txtPhone);
                    panel.add(new JLabel("Patient Gender:"));
                    panel.add(txtGender);

                    int result = JOptionPane.showConfirmDialog(this, panel,
                            "Update Patient ID: " + selectedId,
                            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                    if (result == JOptionPane.OK_OPTION) {
                        String name = txtName.getText().trim();
                        String age = txtAge.getText().trim();
                        String phone = txtPhone.getText().trim();
                        String gender = txtGender.getText().trim();

                        if (name.isEmpty() || age.isEmpty() || phone.isEmpty() || gender.isEmpty()) {
                            JOptionPane.showMessageDialog(this, "⚠ Please fill all fields before updating.");
                            return;
                        }

                        String updateSql = "UPDATE patients SET name=?, age=?, phone=?, gender=? WHERE id=?";
                        PreparedStatement pst = conn.prepareStatement(updateSql);

                        pst.setString(1, name);
                        pst.setInt(2, Integer.parseInt(age));
                        pst.setString(3, phone);
                        pst.setString(4, gender);
                        pst.setInt(5, Integer.parseInt(selectedId));

                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            JOptionPane.showMessageDialog(this, "✅ Patient Updated Successfully!");
                        }
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        });
    }
}