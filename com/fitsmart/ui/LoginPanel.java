package com.fitsmart.ui;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    // CONSTRUCTOR UPDATED
    public LoginPanel(JPanel cards, CardLayout layout) {
        setLayout(null);
        setBackground(new Color(30, 30, 30));

        JLabel title = new JLabel("FitSmart Login", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBounds(100, 60, 250, 40);
        add(title);

        JLabel emailLabel = new JLabel("Email / Phone:");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setBounds(80, 150, 120, 25);
        add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(200, 150, 180, 25);
        add(emailField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(80, 200, 120, 25);
        add(passLabel);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(200, 200, 180, 25);
        add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(150, 270, 180, 35);
        loginBtn.setBackground(new Color(0, 204, 102));
        loginBtn.setForeground(Color.WHITE);
        add(loginBtn);

        JButton signupLink = new JButton("Create New Account");
        signupLink.setBounds(150, 320, 180, 30);
        signupLink.setForeground(Color.WHITE);
        signupLink.setBackground(new Color(50, 50, 50));
        add(signupLink);

        loginBtn.addActionListener(e -> {
            // Add your validation logic here, then switch panel
            layout.show(cards, "home"); // NAVIGATION LOGIC UPDATED
        });

        signupLink.addActionListener(e -> {
            layout.show(cards, "signup"); // NAVIGATION LOGIC UPDATED
        });
    }
}