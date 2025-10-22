package com.fitsmart.ui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.*;

public class DietPlanPanel extends JPanel {

    // --- All original data fields are preserved ---
    private final JTextField calorieInput;
    private final JTextArea outputArea;
    private final JComboBox<String> goalBox, dietBox, dayBox;

    private final DefaultListModel<String> proteinListModel = new DefaultListModel<>();
    private final DefaultListModel<String> carbListModel = new DefaultListModel<>();
    private final DefaultListModel<String> fatListModel = new DefaultListModel<>();
    private final DefaultListModel<String> fiberListModel = new DefaultListModel<>();

    // --- FIX: Added the missing JList declarations ---
    private final JList<String> proteinJList;
    private final JList<String> carbJList;
    private final JList<String> fatJList;
    private final JList<String> fiberJList;

    private final JTextField newFoodNameField, newFoodValueField;
    private final JComboBox<String> macroTypeCombo;

    private final JTextField proteinRatioField, carbRatioField, fatRatioField;
    private final JPanel excludePanel;

    private final Map<String, Map<String, Double>> proteinFoods = new HashMap<>();
    private final Map<String, Double> carbFoods = new LinkedHashMap<>();
    private final Map<String, Double> fatFoods = new LinkedHashMap<>();
    private final Map<String, Double> fiberFoods = new LinkedHashMap<>();
    private final Map<String, JCheckBox> excludeCheckboxes = new HashMap<>();
    private final Map<String, String> weeklyPlans = new HashMap<>();

    private final Map<String, double[]> macroRatios = Map.of(
        "Weight Loss", new double[]{0.30, 0.40, 0.25},
        "Maintenance", new double[]{0.20, 0.50, 0.25},
        "Muscle Gain", new double[]{0.35, 0.40, 0.20}
    );

    public DietPlanPanel(JPanel cards, CardLayout layout) {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(30, 30, 30));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initFoodData();

        // --- Professional Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JButton backButton = new JButton("← Back to Home");
        backButton.addActionListener(e -> layout.show(cards, "home"));
        JLabel titleLabel = new JLabel("Advanced Diet Planner", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // --- Main Content Area (Split Pane) ---
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setDividerSize(10);
        mainSplit.setResizeWeight(0.35); // Give more space to the right panel initially
        mainSplit.setOpaque(false);
        mainSplit.setBorder(null);

        // --- Left Panel: All Inputs and Controls ---
        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        controlsPanel.setBackground(new Color(45, 45, 45));
        controlsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Create and add input sections
        JPanel primaryInputs = new JPanel(new GridBagLayout());
        primaryInputs.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        calorieInput = new JTextField(8);
        goalBox = new JComboBox<>(new String[]{"Weight Loss", "Maintenance", "Muscle Gain", "Custom"});
        dietBox = new JComboBox<>(new String[]{"Vegetarian", "Non-Vegetarian", "Vegan"});

        gbc.gridx = 0; gbc.gridy = 0; primaryInputs.add(createStyledLabel("Daily Calories:"), gbc);
        gbc.gridx = 1; primaryInputs.add(calorieInput, gbc);
        gbc.gridx = 0; gbc.gridy++; primaryInputs.add(createStyledLabel("Primary Goal:"), gbc);
        gbc.gridx = 1; primaryInputs.add(goalBox, gbc);
        gbc.gridx = 0; gbc.gridy++; primaryInputs.add(createStyledLabel("Diet Type:"), gbc);
        gbc.gridx = 1; primaryInputs.add(dietBox, gbc);

        JPanel customMacrosPanel = new JPanel(new GridBagLayout());
        customMacrosPanel.setOpaque(false);
        customMacrosPanel.setBorder(createStyledTitledBorder("Custom Macros (%)"));
        
        proteinRatioField = new JTextField("30", 4);
        carbRatioField = new JTextField("40", 4);
        fatRatioField = new JTextField("25", 4);
        proteinRatioField.setEnabled(false);
        carbRatioField.setEnabled(false);
        fatRatioField.setEnabled(false);
        
        gbc.gridx = 0; gbc.gridy = 0; customMacrosPanel.add(createStyledLabel("Protein:"), gbc);
        gbc.gridx = 1; customMacrosPanel.add(proteinRatioField, gbc);
        gbc.gridx = 0; gbc.gridy++; customMacrosPanel.add(createStyledLabel("Carbs:"), gbc);
        gbc.gridx = 1; customMacrosPanel.add(carbRatioField, gbc);
        gbc.gridx = 0; gbc.gridy++; customMacrosPanel.add(createStyledLabel("Fats:"), gbc);
        gbc.gridx = 1; customMacrosPanel.add(fatRatioField, gbc);

        JButton generateButton = new JButton("Generate Diet Plan");
        generateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        generateButton.addActionListener(e -> generatePlan());

        controlsPanel.add(createSectionTitle("1. Your Goals"));
        controlsPanel.add(primaryInputs);
        controlsPanel.add(Box.createVerticalStrut(15));
        controlsPanel.add(createSectionTitle("2. Custom Ratios (Optional)"));
        controlsPanel.add(customMacrosPanel);
        controlsPanel.add(Box.createVerticalStrut(20));
        controlsPanel.add(generateButton);
        controlsPanel.add(Box.createVerticalGlue()); // Pushes content to the top

        mainSplit.setLeftComponent(controlsPanel);
        
        // --- Right Panel: Tabs for Output and Management ---
        JTabbedPane rightTabs = new JTabbedPane();

        // Tab 1: View Plan
        JPanel viewPlanPanel = new JPanel(new BorderLayout(10, 10));
        viewPlanPanel.setOpaque(false);
        JPanel daySelectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        daySelectorPanel.setOpaque(false);
        dayBox = new JComboBox<>(new String[]{"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"});
        daySelectorPanel.add(createStyledLabel("Showing Plan For:"));
        daySelectorPanel.add(dayBox);
        
        outputArea = new JTextArea("Your generated plan will appear here...");
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(25, 25, 25));
        outputArea.setForeground(Color.WHITE);
        outputArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        viewPlanPanel.add(daySelectorPanel, BorderLayout.NORTH);
        viewPlanPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        rightTabs.addTab("View Plan", viewPlanPanel);

        // Tab 2: Manage Foods
        JTabbedPane manageFoodsTabs = new JTabbedPane();
        proteinJList = new JList<>(proteinListModel);
        carbJList = new JList<>(carbListModel);
        fatJList = new JList<>(fatListModel);
        fiberJList = new JList<>(fiberListModel);
        manageFoodsTabs.addTab("Proteins", new JScrollPane(proteinJList));
        manageFoodsTabs.addTab("Carbs", new JScrollPane(carbJList));
        manageFoodsTabs.addTab("Fats", new JScrollPane(fatJList));
        manageFoodsTabs.addTab("Fiber", new JScrollPane(fiberJList));

        JPanel editFoodPanel = new JPanel(new GridBagLayout());
        editFoodPanel.setBorder(createStyledTitledBorder("Add / Remove Food"));
        newFoodNameField = new JTextField();
        newFoodValueField = new JTextField();
        macroTypeCombo = new JComboBox<>(new String[]{"Protein", "Carb", "Fat", "Fiber"});
        JButton addFoodButton = new JButton("Add Food");
        addFoodButton.addActionListener(e -> addFood());
        JButton removeFoodButton = new JButton("Remove Selected");
        removeFoodButton.addActionListener(e -> removeSelectedFood(manageFoodsTabs.getSelectedIndex()));
        
        gbc.gridx = 0; gbc.gridy = 0; editFoodPanel.add(createStyledLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; editFoodPanel.add(newFoodNameField, gbc);
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 1; editFoodPanel.add(createStyledLabel("Macro/100g:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; editFoodPanel.add(newFoodValueField, gbc);
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 1; editFoodPanel.add(createStyledLabel("Type:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; editFoodPanel.add(macroTypeCombo, gbc);
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 3; gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(addFoodButton);
        buttonPanel.add(removeFoodButton);
        editFoodPanel.add(buttonPanel, gbc);

        JPanel managePanel = new JPanel(new BorderLayout(10, 10));
        managePanel.add(manageFoodsTabs, BorderLayout.CENTER);
        managePanel.add(editFoodPanel, BorderLayout.SOUTH);
        rightTabs.addTab("Manage Foods", managePanel);

        // Tab 3: Exclude Foods
        excludePanel = new JPanel();
        excludePanel.setLayout(new BoxLayout(excludePanel, BoxLayout.Y_AXIS));
        JScrollPane excludeScroll = new JScrollPane(excludePanel);
        excludeScroll.setBorder(createStyledTitledBorder("Exclude Specific Foods"));
        rightTabs.addTab("Exclude Foods", excludeScroll);

        mainSplit.setRightComponent(rightTabs);
        add(mainSplit, BorderLayout.CENTER);

        // --- Add Listeners ---
        goalBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                boolean custom = "Custom".equals(goalBox.getSelectedItem());
                proteinRatioField.setEnabled(custom);
                carbRatioField.setEnabled(custom);
                fatRatioField.setEnabled(custom);
            }
        });
        dayBox.addItemListener(e -> {
            if (e.getSource() == dayBox && e.getStateChange() == ItemEvent.SELECTED) {
                String day = (String) dayBox.getSelectedItem();
                outputArea.setText(weeklyPlans.getOrDefault(day, "No plan saved for this day."));
                outputArea.setCaretPosition(0);
            }
        });

        refreshFoodLists();
        refreshExcludeFoods();
    }

    // --- Helper methods for styling ---
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }
    private JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Poppins", Font.BOLD, 16));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return label;
    }
    private TitledBorder createStyledTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleColor(Color.WHITE);
        return border;
    }

    // --- All original logic methods are preserved without change ---
    private void initFoodData() {
        proteinFoods.put("Vegetarian", new LinkedHashMap<>(Map.of("Paneer", 18.0, "Tofu", 8.0, "Lentils", 9.0, "Greek yogurt", 10.0, "Chickpeas", 9.0)));
        proteinFoods.put("Non-Vegetarian", new LinkedHashMap<>(Map.of("Chicken Breast", 31.0, "Eggs", 13.0, "Fish", 22.0, "Turkey", 29.0, "Lean Beef", 26.0)));
        proteinFoods.put("Vegan", new LinkedHashMap<>(Map.of("Tofu", 8.0, "Lentils", 9.0, "Chickpeas", 9.0, "Quinoa", 4.4, "Black Beans", 8.9)));
        carbFoods.putAll(Map.of("Brown Rice", 23.0, "Oats", 27.0, "Sweet Potato", 20.0, "Quinoa", 21.0, "Whole Wheat Bread", 13.0));
        fatFoods.putAll(Map.of("Olive Oil", 884.0, "Avocado", 15.0, "Almonds", 49.0, "Peanut Butter", 50.0, "Chia Seeds", 31.0));
        fiberFoods.putAll(Map.of("Broccoli", 2.6, "Apple", 2.4, "Carrots", 2.8, "Brussels Sprouts", 3.8, "Flaxseeds", 27.3));
    }

    private void addFood() {
        String name = newFoodNameField.getText().trim();
        String valStr = newFoodValueField.getText().trim();
        String type = (String) macroTypeCombo.getSelectedItem();
        if (name.isEmpty() || valStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both food name and macro value.");
            return;
        }
        try {
            double val = Double.parseDouble(valStr);
            if (val <= 0) throw new NumberFormatException();
            switch (type) {
                case "Protein" -> {
                    proteinFoods.get("Vegetarian").put(name, val);
                    proteinFoods.get("Non-Vegetarian").put(name, val);
                    proteinFoods.get("Vegan").put(name, val);
                }
                case "Carb" -> carbFoods.put(name, val);
                case "Fat" -> fatFoods.put(name, val);
                case "Fiber" -> fiberFoods.put(name, val);
            }
            refreshFoodLists();
            refreshExcludeFoods();
            newFoodNameField.setText("");
            newFoodValueField.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive number for macro.");
        }
    }

    private void removeSelectedFood(int tabIndex) {
        switch (tabIndex) {
            case 0 -> {
                final String selected = proteinJList.getSelectedValue();
                if (selected != null) proteinFoods.values().forEach(map -> map.remove(selected));
            }
            case 1 -> {
                final String selected = carbJList.getSelectedValue();
                if (selected != null) carbFoods.remove(selected);
            }
            case 2 -> {
                final String selected = fatJList.getSelectedValue();
                if (selected != null) fatFoods.remove(selected);
            }
            case 3 -> {
                final String selected = fiberJList.getSelectedValue();
                if (selected != null) fiberFoods.remove(selected);
            }
        }
        refreshFoodLists();
        refreshExcludeFoods();
    }

    private void refreshFoodLists() {
        proteinListModel.clear();
        carbListModel.clear();
        fatListModel.clear();
        fiberListModel.clear();
        proteinFoods.get("Vegetarian").keySet().forEach(proteinListModel::addElement);
        carbFoods.keySet().forEach(carbListModel::addElement);
        fatFoods.keySet().forEach(fatListModel::addElement);
        fiberFoods.keySet().forEach(fiberListModel::addElement);
    }

    private void refreshExcludeFoods() {
        excludePanel.removeAll();
        excludeCheckboxes.clear();
        Set<String> allFoods = new TreeSet<>();
        proteinFoods.values().forEach(map -> allFoods.addAll(map.keySet()));
        allFoods.addAll(carbFoods.keySet());
        allFoods.addAll(fatFoods.keySet());
        allFoods.addAll(fiberFoods.keySet());
        for (String food : allFoods) {
            JCheckBox cb = new JCheckBox(food);
            cb.setOpaque(false); // Make checkbox background transparent
            cb.setForeground(Color.WHITE); // Set text color to white
            excludeCheckboxes.put(food, cb);
            excludePanel.add(cb);
        }
        excludePanel.revalidate();
        excludePanel.repaint();
    }

    private void generatePlan() {
        try {
            int calories = Integer.parseInt(calorieInput.getText().trim());
            String goal = (String) goalBox.getSelectedItem();
            String diet = (String) dietBox.getSelectedItem();
            double proteinRatio, carbRatio, fatRatio;

            if ("Custom".equals(goal)) {
                proteinRatio = Double.parseDouble(proteinRatioField.getText()) / 100.0;
                carbRatio = Double.parseDouble(carbRatioField.getText()) / 100.0;
                fatRatio = Double.parseDouble(fatRatioField.getText()) / 100.0;
            } else {
                double[] ratios = macroRatios.get(goal);
                proteinRatio = ratios[0]; carbRatio = ratios[1]; fatRatio = ratios[2];
            }

            double proteinGrams = (calories * proteinRatio) / 4.0;
            double carbGrams = (calories * carbRatio) / 4.0;
            double fatGrams = (calories * fatRatio) / 9.0;

            Set<String> excluded = new HashSet<>();
            excludeCheckboxes.forEach((food, cb) -> { if (cb.isSelected()) excluded.add(food); });

            Map<String, Double> availableProtein = new LinkedHashMap<>(proteinFoods.get(diet));
            Map<String, Double> availableCarbs = new LinkedHashMap<>(carbFoods);
            Map<String, Double> availableFats = new LinkedHashMap<>(fatFoods);
            Map<String, Double> availableFiber = new LinkedHashMap<>(fiberFoods);
            availableProtein.keySet().removeAll(excluded);
            availableCarbs.keySet().removeAll(excluded);
            availableFats.keySet().removeAll(excluded);
            availableFiber.keySet().removeAll(excluded);

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("PLAN FOR %s\n", dayBox.getSelectedItem().toString().toUpperCase()));
            sb.append("==================================================\n");
            sb.append(String.format("Calorie Goal: %d kcal | Goal: %s | Diet: %s\n", calories, goal, diet));
            sb.append(String.format("Macros: P: %.1fg, C: %.1fg, F: %.1fg\n\n", proteinGrams, carbGrams, fatGrams));

            sb.append("--- PROTEIN SOURCES ---\n");
            if (availableProtein.isEmpty()) { sb.append("  (No protein sources available)\n"); }
            else { availableProtein.forEach((food, val) -> sb.append(String.format("  - %-20s (~%.0f g)\n", food, (proteinGrams / availableProtein.size()) / val * 100))); }
            
            sb.append("\n--- CARB SOURCES ---\n");
            if (availableCarbs.isEmpty()) { sb.append("  (No carb sources available)\n"); }
            else { availableCarbs.forEach((food, val) -> sb.append(String.format("  - %-20s (~%.0f g)\n", food, (carbGrams / availableCarbs.size()) / val * 100))); }

            sb.append("\n--- FAT SOURCES ---\n");
            if (availableFats.isEmpty()) { sb.append("  (No fat sources available)\n"); }
            else { availableFats.forEach((food, val) -> sb.append(String.format("  - %-20s (~%.0f g)\n", food, ((fatGrams * 9) / availableFats.size()) / val * 100))); }

            sb.append("\n--- FIBER SOURCES (per 100g) ---\n");
            if (availableFiber.isEmpty()) { sb.append("  (No fiber sources available)\n"); }
            else { availableFiber.forEach((food, val) -> sb.append(String.format("  - %-20s (%.1f g)\n", food, val))); }


            String planText = sb.toString();
            outputArea.setText(planText);
            weeklyPlans.put((String) dayBox.getSelectedItem(), planText);
            outputArea.setCaretPosition(0);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid calorie amount and check custom macros.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

