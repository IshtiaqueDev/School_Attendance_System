package School_Attendnace_System;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ReportsPanel extends JPanel {
    private JTable reportTable;
    private DefaultTableModel reportTableModel;

    public ReportsPanel() {
        setLayout(new BorderLayout());

        // Top panel for selecting report filters
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridBagLayout());
        topPanel.setBackground(new Color(24, 128, 133));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel reportLabel = new JLabel("Generate Report by:");
        JComboBox<String> reportTypeComboBox = new JComboBox<>(new String[]{"By Class", "By Student"});
        reportLabel.setForeground(new Color(255, 255, 255));
        reportLabel.setFont(new Font("SansSerif", Font.BOLD, 17));

        JLabel classLabel = new JLabel("Class Name:");
        JTextField classField = new JTextField(15);
        classLabel.setForeground(new Color(255, 255, 255));
        classLabel.setFont(new Font("SansSerif", Font.BOLD, 17));

        JLabel studentLabel = new JLabel("Student Roll Number:");
        JTextField studentField = new JTextField(10);
        studentLabel.setForeground(new Color(255, 255, 255));
        studentLabel.setFont(new Font("SansSerif", Font.BOLD, 17));

        JLabel dateLabel = new JLabel("Date (Optional):");
        JTextField dateField = new JTextField(10);
        dateLabel.setForeground(new Color(255, 255, 255));
        dateLabel.setFont(new Font("SansSerif", Font.BOLD, 17));

        JButton generateButton = new JButton("Generate Report");

        gbc.gridx = 0; gbc.gridy = 0; topPanel.add(reportLabel, gbc);
        gbc.gridx = 1; topPanel.add(reportTypeComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; topPanel.add(classLabel, gbc);
        gbc.gridx = 1; topPanel.add(classField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; topPanel.add(studentLabel, gbc);
        gbc.gridx = 1; topPanel.add(studentField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; topPanel.add(dateLabel, gbc);
        gbc.gridx = 1; topPanel.add(dateField, gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.anchor = GridBagConstraints.CENTER;
        topPanel.add(generateButton, gbc);

        // Table to display the generated report
        reportTableModel = new DefaultTableModel(new String[]{"Class Name", "Roll Number", "Date", "Status"}, 0);
        reportTable = new JTable(reportTableModel);
        reportTable.setBackground(new Color(211, 196, 118));
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(reportTable);

        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Action for generating reports
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String reportType = (String) reportTypeComboBox.getSelectedItem();
                String className = classField.getText();
                String rollNumber = studentField.getText();
                String date = dateField.getText();
                generateReport(reportType, className, rollNumber, date);
            }
        });
    }

    // Generate report based on selected filters - ONLY THIS METHOD IS MODIFIED
    private void generateReport(String reportType, String className, String rollNumber, String date) {
        try (Connection conn = DBConnection.getConnection()) {
            // Add connection check
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Could not connect to database", "Connection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String query;
            PreparedStatement stmt;

            if ("By Class".equals(reportType)) {
                query = "SELECT * FROM attendance WHERE class_name = ?";
                if (!date.isEmpty()) {
                    query += " AND attendance_date = ?";
                    stmt = conn.prepareStatement(query);
                    stmt.setString(1, className);
                    stmt.setString(2, date);
                } else {
                    stmt = conn.prepareStatement(query);
                    stmt.setString(1, className);
                }
            } else {
                query = "SELECT * FROM attendance WHERE roll_number = ?";
                if (!date.isEmpty()) {
                    query += " AND attendance_date = ?";
                    stmt = conn.prepareStatement(query);
                    stmt.setString(1, rollNumber);
                    stmt.setString(2, date);
                } else {
                    stmt = conn.prepareStatement(query);
                    stmt.setString(1, rollNumber);
                }
            }

            ResultSet rs = stmt.executeQuery();
            reportTableModel.setRowCount(0);

            // Add check for empty results
            boolean hasResults = false;
            while (rs.next()) {
                hasResults = true;
                String reportClassName = rs.getString("class_name");
                String reportRollNumber = rs.getString("roll_number");
                String reportDate = rs.getString("attendance_date");
                String status = rs.getString("status");
                reportTableModel.addRow(new Object[]{reportClassName, reportRollNumber, reportDate, status});
            }

            // Show message if no results found
            if (!hasResults) {
                JOptionPane.showMessageDialog(this, "No attendance records found", "Information", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            // Show error message to user
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}