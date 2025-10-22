package com.fitsmart.ui;

import javax.swing.*;
import java.awt.*;
// The import for DatabaseManager has been completely removed to fix the error.

public class SignupPanel extends JPanel {
    // CONSTRUCTOR UPDATED to accept JPanel and CardLayout
    public SignupPanel(JPanel cards, CardLayout layout) {
        setLayout(null);
        setBackground(new Color(25, 25, 25));

        JLabel title = new JLabel("Sign Up to FitSmart", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBounds(80, 40, 300, 40);
        add(title);

        String[] labels = {"Name", "Height (cm)", "Weight (kg)", "Target", "Email", "Phone", "Password"};
        int y = 100;
        JTextField[] fields = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i] + ":");
            lbl.setForeground(Color.WHITE);
            lbl.setBounds(70, y, 120, 25);
            add(lbl);

            if (labels[i].equals("Password")) {
                fields[i] = new JPasswordField();
            } else {
                fields[i] = new JTextField();
            }
            fields[i].setBounds(200, y, 200, 25);
            add(fields[i]);
            y += 40;
        }

        JButton signupBtn = new JButton("YEAH BUDDY 💪");
        signupBtn.setBounds(150, y + 10, 180, 35);
        signupBtn.setBackground(new Color(0, 153, 255));
        signupBtn.setForeground(Color.WHITE);
        add(signupBtn);

        JButton backBtn = new JButton("Back to Login");
        backBtn.setBounds(150, y + 55, 180, 30);
        backBtn.setBackground(new Color(50, 50, 50));
        backBtn.setForeground(Color.WHITE);
        add(backBtn);

        // ACTION LISTENER UPDATED: Temporarily removed database logic
        signupBtn.addActionListener(e -> {
            // Placeholder action: Show a success message and switch panels.
            JOptionPane.showMessageDialog(this, "Signup successful! Please log in.");
            layout.show(cards, "login"); // Navigate to the login panel
        });

        // ACTION LISTENER UPDATED
        backBtn.addActionListener(e -> {
            layout.show(cards, "login");
        });
    }
}
