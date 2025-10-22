package com.fitsmart.main;

import javax.swing.*;
import java.awt.*;
// Import all the necessary UI panels
import com.fitsmart.ui.BMICalculatorPanel;
import com.fitsmart.ui.DietPlanPanel;
import com.fitsmart.ui.GymAccessoriesPanel; // <-- FIX 1: Added the missing import
import com.fitsmart.ui.HomePanel;
import com.fitsmart.ui.LoginPanel;
import com.fitsmart.ui.SignupPanel;
import com.fitsmart.ui.WorkoutPlannerPanel;

public class FitSmartApp extends JFrame {
    
    public CardLayout cardLayout;
    public JPanel mainPanel;

    public FitSmartApp() {
        setTitle("FitSmart Gym App 🏋️‍♂️");
        setSize(1200, 800); // Increased size for better layout of complex panels
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true); // Allow resizing

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Instantiate all panels
        LoginPanel loginPanel = new LoginPanel(mainPanel, cardLayout);
        SignupPanel signupPanel = new SignupPanel(mainPanel, cardLayout);
        HomePanel homePanel = new HomePanel(mainPanel, cardLayout);
        WorkoutPlannerPanel workoutPanel = new WorkoutPlannerPanel(mainPanel, cardLayout);
        DietPlanPanel dietPanel = new DietPlanPanel(mainPanel, cardLayout);
        GymAccessoriesPanel gymPanel = new GymAccessoriesPanel(mainPanel, cardLayout);
        BMICalculatorPanel bmiPanel = new BMICalculatorPanel(mainPanel, cardLayout);


        // Add panels to the card layout
        mainPanel.add(loginPanel, "login");
        mainPanel.add(signupPanel, "signup");
        mainPanel.add(homePanel, "home");
        mainPanel.add(workoutPanel, "workout");
        mainPanel.add(dietPanel, "diet");
        mainPanel.add(gymPanel, "accessories"); // <-- FIX 2: Corrected the variable name and card key
        mainPanel.add(bmiPanel, "bmi");

        add(mainPanel);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FitSmartApp::new);
    }
}
