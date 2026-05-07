package School_Attendnace_System;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentPanel extends JPanel {
    private JTable studentTable;
    private DefaultTableModel tableModel;

    // Declare globally so buttons can be used
    private JTextField nameField, rollNumberField, classField;

    public StudentPanel() {
        setLayout(new BorderLayout());

        setBackground(new Color(211, 196, 118)); // Light background

        Font font = new Font("Segoe UI", Font.PLAIN, 14);

        // Top panel for student input
        JPanel topPanel = new JPanel(new GridLayout(2, 1));

         topPanel.setBackground(new Color(0,128,128));

        // First row - Input Fields
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.setBackground(new Color(24, 128, 133));
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(new Color(255, 255, 255));
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        nameField = new JTextField(15);
        JLabel rollNumberLabel = new JLabel("Roll Number:");
        rollNumberLabel.setForeground(new Color(255, 255, 255));
        rollNumberLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        rollNumberField = new JTextField(10);
        JLabel classNameLabel = new JLabel("Class:");
        classNameLabel.setForeground(new Color(255, 255, 255));
        classNameLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        classField = new JTextField(10);


        nameLabel.setFont(font);
        rollNumberLabel.setFont(font);
        classNameLabel.setFont(font);
        nameField.setFont(font);
        rollNumberField.setFont(font);
        classField.setFont(font);


        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(rollNumberLabel);
        inputPanel.add(rollNumberField);
        inputPanel.add(classNameLabel);
        inputPanel.add(classField);

        // Second row - Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.setBackground(new Color(166, 246, 222));

        JButton addButton = new JButton("Add Student");
        JButton deleteButton = new JButton("Delete Student");
        JButton viewButton = new JButton("View Students");
        JButton updateButton = new JButton("Update Student");
        JButton searchButton = new JButton("Search Student");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(searchButton);

        topPanel.add(inputPanel);
        topPanel.add(buttonPanel);

        // Table setup
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Roll Number", "Class"}, 0);
        studentTable = new JTable(tableModel);

        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentTable.setRowHeight(22);
        studentTable.setGridColor(new Color(255, 121, 25));
        studentTable.setBackground(new Color(211, 196, 118));

        studentTable.setEnabled(false); // Make it uneditable
        JScrollPane scrollPane = new JScrollPane(studentTable);

        // Add to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button Actions

        // Add Student button
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String rollNumber = rollNumberField.getText().trim();
                String className = classField.getText().trim();

                if (name.isEmpty() || rollNumber.isEmpty() || className.isEmpty()) {
                    JOptionPane.showMessageDialog(StudentPanel.this, "Please fill in all fields.");
                    return;
                }

                //  Name validation (only letters and spaces allowed)
                if (!name.matches("[a-zA-Z ]+")) {
                    JOptionPane.showMessageDialog(StudentPanel.this, "Name must contain only alphabets!");
                    return;
                }

                addStudent(name, rollNumber, className);
                clearFields();
                viewStudents();
            }
        });

        // Delete Student button
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String rollNumber = JOptionPane.showInputDialog(StudentPanel.this, "Enter Roll Number to Delete:");
                if (rollNumber != null && !rollNumber.trim().isEmpty()) {
                    deleteStudent(rollNumber.trim());
                    viewStudents();
                }
            }
        });

        // View Students button
        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewStudents();
            }
        });

        // Update Student button
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String rollNumber = JOptionPane.showInputDialog(StudentPanel.this, "Enter Roll Number to Update:");
                if (rollNumber != null && !rollNumber.trim().isEmpty()) {
                    String newName = JOptionPane.showInputDialog(StudentPanel.this, "Enter New Name:");
                    String newClassName = JOptionPane.showInputDialog(StudentPanel.this, "Enter New Class:");
                    if (newName != null && newClassName != null && !newName.trim().isEmpty() && !newClassName.trim().isEmpty()) {
                        updateStudent(rollNumber.trim(), newName.trim(), newClassName.trim());
                        viewStudents();
                    }
                }
            }
        });

        // Search Student button
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String rollNumber = JOptionPane.showInputDialog(StudentPanel.this, "Enter Roll Number to Search:");
                if (rollNumber != null && !rollNumber.trim().isEmpty()) {
                    searchStudent(rollNumber.trim());
                }
            }
        });
    }

     private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(220, 53, 69)); // Cornflower Blue
        button.setForeground(Color.white);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        return button;
    }


    // Method to add student
    private void addStudent(String name, String rollNumber, String className) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBConnection.getConnection();
            String query = "INSERT INTO students (name, roll_number, class_name) VALUES (?, ?, ?)";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, name);
            stmt.setString(2, rollNumber);
            stmt.setString(3, className);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            closeConnection(conn, stmt, null);
        }
    }

    // Method to delete student
    private void deleteStudent(String rollNumber) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBConnection.getConnection();
            String query = "DELETE FROM students WHERE roll_number = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, rollNumber);
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Student not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            closeConnection(conn, stmt, null);
        }
    }

    // Method to update student
    private void updateStudent(String rollNumber, String newName, String newClassName) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBConnection.getConnection();
            String query = "UPDATE students SET name = ?, class_name = ? WHERE roll_number = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, newName);
            stmt.setString(2, newClassName);
            stmt.setString(3, rollNumber);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Student not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            closeConnection(conn, stmt, null);
        }
    }

    // Method to search student
    private void searchStudent(String rollNumber) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            String query = "SELECT * FROM students WHERE roll_number = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, rollNumber);
            rs = stmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("student_id");
                String name = rs.getString("name");
                String className = rs.getString("class_name");

                JOptionPane.showMessageDialog(this, "Student Found:\nID: " + id + "\nName: " + name + "\nClass: " + className);
            } else {
                JOptionPane.showMessageDialog(this, "Student not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            closeConnection(conn, stmt, rs);
        }
    }

    // Method to view students
    private void viewStudents() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            String query = "SELECT * FROM students";
            stmt = conn.prepareStatement(query);
            rs = stmt.executeQuery();

            tableModel.setRowCount(0); // Clear table
            while (rs.next()) {
                int id = rs.getInt("student_id");
                String name = rs.getString("name");
                String rollNumber = rs.getString("roll_number");
                String className = rs.getString("class_name");
                tableModel.addRow(new Object[]{id, name, rollNumber, className});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            closeConnection(conn, stmt, rs);
        }
    }

    // Method to close resources
    private void closeConnection(Connection conn, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException ignore) {}
    }

    // Clear input fields
    private void clearFields() {
        nameField.setText("");
        rollNumberField.setText("");
        classField.setText("");
    }
}
