package com.fitsmart.ui;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class GymAccessoriesPanel extends JPanel {

    private final JComboBox<String> categoryComboBox;
    private final JComboBox<String> subCategoryComboBox;
    private final JComboBox<String> detailComboBox;
    private final JTextArea equipmentTextArea;

    // Data Structure: Category -> SubCategory -> Detail -> Equipment List
    private Map<String, Map<String, Map<String, String>>> equipmentMap;

    public GymAccessoriesPanel(JPanel cards, CardLayout layout) {
        setLayout(new BorderLayout(10, 20));
        setBackground(new Color(30, 30, 30));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- Header Panel with Back Button ---
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JButton backButton = new JButton("← Back to Home");
        backButton.addActionListener(e -> layout.show(cards, "home"));
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("Fitness Equipment Guide", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.CENTER);

        // --- Selection (ComboBox) Panel ---
        JPanel selectionPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        selectionPanel.setOpaque(false);
        selectionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        categoryComboBox = new JComboBox<>();
        subCategoryComboBox = new JComboBox<>();
        detailComboBox = new JComboBox<>();
        
        selectionPanel.add(createStyledLabel("Select Fitness Category:"));
        selectionPanel.add(categoryComboBox);
        selectionPanel.add(createStyledLabel("Select Subcategory / Split:"));
        selectionPanel.add(subCategoryComboBox);
        selectionPanel.add(createStyledLabel("Select Muscle Group / Detail:"));
        selectionPanel.add(detailComboBox);
        
        topPanel.add(selectionPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // --- Text Area for Equipment Details ---
        equipmentTextArea = new JTextArea();
        equipmentTextArea.setLineWrap(true);
        equipmentTextArea.setWrapStyleWord(true);
        equipmentTextArea.setEditable(false);
        equipmentTextArea.setBackground(new Color(45, 45, 45));
        equipmentTextArea.setForeground(Color.WHITE);
        equipmentTextArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        equipmentTextArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JScrollPane scrollPane = new JScrollPane(equipmentTextArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));
        add(scrollPane, BorderLayout.CENTER);
        
        // Initialize data and listeners
        initializeData();
        addListeners();

        // Populate the top-level category combo box
        for (String cat : equipmentMap.keySet()) {
            categoryComboBox.addItem(cat);
        }
    }
    
    private void addListeners() {
        categoryComboBox.addActionListener(e -> {
            String selectedCat = (String) categoryComboBox.getSelectedItem();
            updateSubCategories(selectedCat);
        });

        subCategoryComboBox.addActionListener(e -> {
            String selectedCat = (String) categoryComboBox.getSelectedItem();
            String selectedSub = (String) subCategoryComboBox.getSelectedItem();
            updateDetails(selectedCat, selectedSub);
        });

        detailComboBox.addActionListener(e -> {
            String selectedCat = (String) categoryComboBox.getSelectedItem();
            String selectedSub = (String) subCategoryComboBox.getSelectedItem();
            String selectedDetail = (String) detailComboBox.getSelectedItem();
            updateEquipmentText(selectedCat, selectedSub, selectedDetail);
        });
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Poppins", Font.PLAIN, 14));
        return label;
    }

    private void initializeData() {
        equipmentMap = new LinkedHashMap<>();

        // 1. Gym with splits and muscle groups
        Map<String, Map<String, String>> gymSplits = new LinkedHashMap<>();
        Map<String, String> pplDetails = new LinkedHashMap<>();
        pplDetails.put("Push (Chest, Shoulders, Triceps)", "Chest:\n- Bench press (barbell or dumbbell)...\n\nShoulders:\n- Overhead press...\n\nTriceps:\n- Cable machine (pushdowns)...");
        pplDetails.put("Pull (Back, Biceps)", "Back:\n- Pull-up bar\n- Lat pulldown machine...\n\nBiceps:\n- Barbell (curls)\n- Dumbbells...");
        pplDetails.put("Legs", "Quads:\n- Squat rack\n- Leg press machine\n\nHamstrings:\n- Romanian deadlift...");
        gymSplits.put("Push / Pull / Legs (PPL)", pplDetails);

        Map<String, String> broSplitDetails = new LinkedHashMap<>();
        broSplitDetails.put("Chest Day", "- Bench press\n- Incline dumbbell press\n- Cable crossover machine...");
        broSplitDetails.put("Back Day", "- Pull-up bar\n- Barbell/dumbbells (rows)\n- Lat pulldown machine...");
        broSplitDetails.put("Shoulder Day", "- Overhead press\n- Dumbbell lateral raises\n- Rear delt fly machine...");
        gymSplits.put("Bro Split (Body-Part Split)", broSplitDetails);
        equipmentMap.put("Gym (All Splits)", gymSplits);

        // 2. Yoga category
        Map<String, Map<String, String>> yogaMap = new LinkedHashMap<>();
        Map<String, String> yogaPoses = new LinkedHashMap<>();
        yogaPoses.put("Hatha Yoga", "Equipment:\n- Yoga mat\n- Yoga blocks\n- Yoga strap (optional)");
        yogaPoses.put("Vinyasa Yoga", "Equipment:\n- Yoga mat\n- Breathable clothing");
        yogaMap.put("Yoga Styles", yogaPoses);
        equipmentMap.put("Yoga", yogaMap);

        // 3. Cardiovascular Training
        Map<String, Map<String, String>> cardioMap = new LinkedHashMap<>();
        Map<String, String> cardioActivities = new LinkedHashMap<>();
        cardioActivities.put("Running / Jogging", "- Running shoes\n- Breathable clothing");
        cardioActivities.put("Cycling", "- Bike\n- Helmet\n- Padded shorts");
        cardioActivities.put("Swimming", "- Swimsuit\n- Goggles\n- Swim cap");
        cardioMap.put("Cardio Activities", cardioActivities);
        equipmentMap.put("Cardiovascular Training", cardioMap);
        
        // (Add more categories like Functional Fitness, Pilates, etc. here in the same pattern)
    }

    private void updateSubCategories(String category) {
        subCategoryComboBox.removeAllItems();
        if (category == null) return;

        Map<String, Map<String, String>> subCats = equipmentMap.get(category);
        if (subCats == null) return;

        for (String subCat : subCats.keySet()) {
            subCategoryComboBox.addItem(subCat);
        }
    }

    private void updateDetails(String category, String subCategory) {
        detailComboBox.removeAllItems();
        if (category == null || subCategory == null) return;

        Map<String, Map<String, String>> subCats = equipmentMap.get(category);
        if (subCats == null) return;

        Map<String, String> details = subCats.get(subCategory);
        if (details == null) return;

        for (String detail : details.keySet()) {
            detailComboBox.addItem(detail);
        }
    }

    private void updateEquipmentText(String category, String subCategory, String detail) {
        if (category == null || subCategory == null || detail == null) {
            equipmentTextArea.setText("");
            return;
        }

        String equipment = equipmentMap.get(category)
                                     .get(subCategory)
                                     .get(detail);
        
        equipmentTextArea.setText(equipment != null ? equipment : "No equipment information available.");
        equipmentTextArea.setCaretPosition(0); // Scroll to top
    }
}

