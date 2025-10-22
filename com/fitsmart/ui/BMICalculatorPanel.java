package com.fitsmart.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BMICalculatorPanel extends JPanel implements ActionListener {

    
    private final JTextField weightField;
    private final JTextField heightField;
    private final JTextField ageField; // New field for age
    private final JComboBox<String> weightUnitBox;
    private final JComboBox<String> heightUnitBox;
    private final JComboBox<String> genderBox; // New field for gender
    private final JLabel resultLabel;
    private final JLabel categoryLabel;
    private final JPanel resultPanel;

    public BMICalculatorPanel(JPanel cards, CardLayout layout) {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(255, 0, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- Top Panel for Title and Back Button ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        // Back Button (moved to top-left)
        JButton backButton = new JButton("← Back");
        backButton.setFont(new Font("Poppins", Font.PLAIN, 12));
        backButton.setForeground(Color.WHITE);
        backButton.setBackground(new Color(70, 70, 70));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> layout.show(cards, "home"));
        topPanel.add(backButton, BorderLayout.WEST);

        // Title
        JLabel titleLabel = new JLabel("BMI Calculator", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Age Input (New)
        JLabel ageLabel = new JLabel("Your Age:");
        ageLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(ageLabel, gbc);

        ageField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridwidth = 2; // Span 2 columns
        inputPanel.add(ageField, gbc);

        // Gender Input (New)
        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1; // Reset width
        inputPanel.add(genderLabel, gbc);

        String[] genders = {"Male", "Female"};
        genderBox = new JComboBox<>(genders);
        gbc.gridx = 1;
        gbc.gridwidth = 2; // Span 2 columns
        inputPanel.add(genderBox, gbc);

        // Weight Input
        JLabel weightLabel = new JLabel("Your Weight:");
        weightLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1; // Reset width
        inputPanel.add(weightLabel, gbc);

        weightField = new JTextField(10);
        gbc.gridx = 1;
        inputPanel.add(weightField, gbc);

        String[] weightUnits = {"kg", "pounds"};
        weightUnitBox = new JComboBox<>(weightUnits);
        gbc.gridx = 2;
        inputPanel.add(weightUnitBox, gbc);

        // Height Input
        JLabel heightLabel = new JLabel("Your Height:");
        heightLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 3;
        inputPanel.add(heightLabel, gbc);

        heightField = new JTextField(10);
        gbc.gridx = 1;
        inputPanel.add(heightField, gbc);

        String[] heightUnits = {"cm", "inches"};
        heightUnitBox = new JComboBox<>(heightUnits);
        gbc.gridx = 2;
        inputPanel.add(heightUnitBox, gbc);
        
        add(inputPanel, BorderLayout.CENTER);

        // --- Result and Action Panel ---
        JPanel actionPanel = new JPanel(new BorderLayout(10, 10));
        actionPanel.setOpaque(false);

        JButton calculateBtn = new JButton("Calculate My BMI");
        calculateBtn.setFont(new Font("Poppins", Font.BOLD, 16));
        calculateBtn.setBackground(new Color(0, 255, 0));
        calculateBtn.setForeground(Color.WHITE);
        calculateBtn.addActionListener(this);
        actionPanel.add(calculateBtn, BorderLayout.NORTH);
        
        // Visually appealing result panel
        resultPanel = new JPanel(new GridLayout(2, 1));
        resultPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        resultPanel.setBackground(new Color(50, 50, 50));
        
        resultLabel = new JLabel("Your BMI will appear here", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Poppins", Font.BOLD, 24));
        resultLabel.setForeground(Color.WHITE);
        
        categoryLabel = new JLabel("Category", SwingConstants.CENTER);
        categoryLabel.setFont(new Font("Poppins", Font.PLAIN, 16));
        categoryLabel.setForeground(Color.LIGHT_GRAY);

        resultPanel.add(resultLabel);
        resultPanel.add(categoryLabel);
        actionPanel.add(resultPanel, BorderLayout.CENTER);

        add(actionPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            // Read all values, including new ones
            double weight = Double.parseDouble(weightField.getText().trim());
            double height = Double.parseDouble(heightField.getText().trim());
            int age = Integer.parseInt(ageField.getText().trim()); // Get age

            if (weight <= 0 || height <= 0 || age <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter positive values for weight, height, and age.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String weightUnit = (String) weightUnitBox.getSelectedItem();
            String heightUnit = (String) heightUnitBox.getSelectedItem();

            // Convert all units to metric (kg and meters) for calculation
            if ("pounds".equals(weightUnit)) {
                weight *= 0.453592;
            }
            if ("inches".equals(heightUnit)) {
                height *= 0.0254;
            } else if ("cm".equals(heightUnit)) {
                height /= 100.0;
            }

            double bmi = weight / (height * height);
            displayResult(bmi);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for all fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayResult(double bmi) {
        String message;
        Color bgColor;

        if (bmi < 18.5) {
            message = "Underweight: Consider a diet plan.";
            bgColor = new Color(100, 180, 255); // Blue
        } else if (bmi < 25) {
            message = "You're good to go, buddy! 💪"; // New message
            bgColor = new Color(76, 175, 80);   // Green
        } else if (bmi < 30) {
            message = "Overweight: Consider a workout plan.";
            bgColor = new Color(255, 193, 7);    // Yellow
        } else {
            message = "Obese: Consult a professional.";
            bgColor = new Color(244, 67, 54);     // Red
        }

        resultLabel.setText(String.format("BMI: %.2f", bmi));
        categoryLabel.setText(message);
        resultPanel.setBackground(bgColor);
    }
}


