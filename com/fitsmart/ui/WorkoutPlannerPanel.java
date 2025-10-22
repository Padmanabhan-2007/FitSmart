package com.fitsmart.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorkoutPlannerPanel extends JPanel {

    // --- Data Models (inner classes) ---
    // All original data models are preserved.
    static class Workout {
        String name;
        String description;
        boolean done;

        Workout(String name, String description) {
            this.name = name;
            this.description = description;
            this.done = false;
        }
    }

    static class Split {
        String name;
        List<Workout> workouts;

        Split(String name, List<Workout> workouts) {
            this.name = name;
            this.workouts = workouts;
        }
    }

    static class Category {
        String name;
        String description;
        List<Split> splits;

        Category(String name, String description, List<Split> splits) {
            this.name = name;
            this.description = description;
            this.splits = splits;
        }
    }

    // --- UI Components ---
    private final JTextField searchField = new JTextField();
    private final DefaultListModel<String> categoryModel = new DefaultListModel<>();
    private final JList<String> categoryList = new JList<>(categoryModel);
    private final DefaultListModel<String> splitModel = new DefaultListModel<>();
    private final JList<String> splitList = new JList<>(splitModel);
    private final DefaultListModel<String> workoutModel = new DefaultListModel<>();
    private final JList<String> workoutList = new JList<>(workoutModel);
    private final JTextPane infoPane = new JTextPane();
    private final JButton markDoneBtn = new JButton("Mark as Done");
    private final JButton markUndoneBtn = new JButton("Mark as Not Done");

    private final Map<String, Category> categories = new LinkedHashMap<>();

    // --- State Variables ---
    private Category selectedCategory = null;
    private Split selectedSplit = null;
    private Workout selectedWorkout = null;

    public WorkoutPlannerPanel(JPanel cards, CardLayout layout) {
        // Main panel setup with professional dark theme
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(30, 30, 30));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initData();
        setupUI(cards, layout);
        updateCategoryList("");
    }
    
    // The initData method is unchanged.
    private void initData() {
        categories.clear();

        categories.put("Gym", new Category("Gym", null, List.of(
                new Split("Push / Pull / Legs (PPL)", List.of(
                        new Workout("Push Day", "Chest:\n- Bench Press\n- Incline Dumbbell Press\n- Chest Fly\n\nShoulders:\n- Overhead Press\n- Lateral Raises\n\nTriceps:\n- Triceps Pushdown\n- Skull Crushers"),
                        new Workout("Pull Day", "Back:\n- Deadlifts\n- Pull-ups or Lat Pulldown\n- Barbell Rows\n\nBiceps:\n- Barbell Curl\n- Hammer Curl"),
                        new Workout("Leg Day", "Quads:\n- Squats\n- Leg Press\n\nHamstrings:\n- Romanian Deadlifts\n- Leg Curls\n\nCalves:\n- Standing Calf Raise")
                )),
                new Split("Bro Split", List.of(
                        new Workout("Chest Day", "- Bench Press\n- Incline Dumbbell Press\n- Cable Crossover\n- Chest Dips"),
                        new Workout("Back Day", "- Pull-ups\n- Barbell Rows\n- Lat Pulldown\n- Seated Row"),
                        new Workout("Shoulder Day", "- Overhead Press\n- Dumbbell Lateral Raise\n- Rear Delt Fly\n- Arnold Press"),
                        new Workout("Arm Day", "Biceps:\n- EZ Bar Curl\n- Dumbbell Curl\n\nTriceps:\n- Close-Grip Bench Press\n- Rope Pushdown"),
                        new Workout("Leg Day", "- Squats\n- Lunges\n- Leg Press\n- Hamstring Curl")
                )),
                new Split("Upper / Lower Split", List.of(
                        new Workout("Upper Day", "Chest: Bench Press\nBack: Pull-ups, Row\nShoulders: Overhead Press\nBiceps: Curl\nTriceps: Pushdown"),
                        new Workout("Lower Day", "Quads: Squats, Leg Press\nHamstrings: RDLs, Leg Curl\nCalves: Calf Raises")
                )),
                new Split("Full Body Split", List.of(
                        new Workout("Full Body Workout A", "Squats 3x5\nBench Press 3x5\nBarbell Row 3x5\nOverhead Press 3x8\nPull-ups 3xAMRAP"),
                        new Workout("Full Body Workout B", "Deadlift 1x5\nIncline Press 3x8\nLeg Press 3x10\nLat Pulldown 3x10\nDips 3xAMRAP")
                ))
        )));
        categories.put("Yoga", new Category("Yoga", "Key Styles:\n- Hatha (Gentle)\n- Vinyasa (Flow)\n- Ashtanga (Powerful)\n\nCore Poses:\n- Downward Dog\n- Warrior II\n- Triangle Pose\n- Child’s Pose", null));
        categories.put("Cardiovascular Training", new Category("Cardiovascular Training", "Methods:\n- LISS (Low-Intensity Steady State): 30-60 mins of walking, cycling.\n- HIIT (High-Intensity Interval Training): 20 mins of 30s sprint / 90s walk.", null));
        categories.put("Functional Fitness", new Category("Functional Fitness", "Key Exercises:\n- Kettlebell Swings\n- Box Jumps\n- Burpees\n- Farmer’s Walk\n- Medicine Ball Slams", null));
        categories.put("Pilates", new Category("Pilates", "Key Mat Exercises:\n- The Hundred\n- Roll-Up\n- Single Leg Circles\n- Spine Stretch Forward\n- Teaser", null));
        categories.put("Martial Arts", new Category("Martial Arts", "Core Drills:\n- Shadowboxing\n- Heavy bag work\n- Pad drills with a partner\n- Sparring (controlled)\n- Grappling drills", null));
        categories.put("Flexibility / Mobility", new Category("Flexibility / Mobility", "Key Drills:\n- Dynamic Warm-up (leg swings, arm circles)\n- Static Stretching (hold 30-60s post-workout)\n- Foam Rolling\n- Hip Flexor Stretch", null));
    }

    private void setupUI(JPanel cards, CardLayout layout) {
        // --- Professional Header ---
        JPanel headerPanel = new JPanel(new BorderLayout(20, 10));
        headerPanel.setOpaque(false);
        JButton backButton = new JButton("← Back to Home");
        backButton.addActionListener(e -> layout.show(cards, "home"));
        
        JLabel titleLabel = new JLabel("Workout Planner", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(searchPanel, BorderLayout.SOUTH);
        
        // --- Component Styling ---
        styleComponent(categoryList);
        styleComponent(splitList);
        styleComponent(workoutList);
        styleComponent(markDoneBtn, new Color(40, 167, 69), Color.WHITE); // Green
        styleComponent(markUndoneBtn, new Color(220, 53, 69), Color.WHITE); // Red
        
        infoPane.setContentType("text/html");
        infoPane.setEditable(false);
        infoPane.setBackground(new Color(45, 45, 45));
        infoPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(markDoneBtn);
        buttonsPanel.add(markUndoneBtn);
        markDoneBtn.setEnabled(false);
        markUndoneBtn.setEnabled(false);

        // --- Layout Panels with SplitPanes ---
        JPanel categoryPanel = createTitledPanel("Categories", new JScrollPane(categoryList));
        JPanel splitPanel = createTitledPanel("Splits / Styles", new JScrollPane(splitList));
        JPanel workoutPanel = createTitledPanel("Workouts", new JScrollPane(workoutList));
        
        JSplitPane listsSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, categoryPanel, new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, splitPanel, workoutPanel));
        listsSplit.setResizeWeight(0.33);
        listsSplit.setBorder(null);

        JPanel infoContainer = new JPanel(new BorderLayout(5, 10));
        infoContainer.setOpaque(false);
        infoContainer.add(createTitledPanel("Details", new JScrollPane(infoPane)), BorderLayout.CENTER);
        infoContainer.add(buttonsPanel, BorderLayout.SOUTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, listsSplit, infoContainer);
        mainSplit.setResizeWeight(0.5);
        mainSplit.setBorder(null);

        // Add main components to this panel
        add(headerPanel, BorderLayout.NORTH);
        add(mainSplit, BorderLayout.CENTER);

        addEventListeners();
    }
    
    // --- Helper Methods for UI and Logic ---

    private void addEventListeners() {
        categoryList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) onCategorySelected(); });
        splitList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) onSplitSelected(); });
        workoutList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) onWorkoutSelected(); });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filterCategories(); }
            public void removeUpdate(DocumentEvent e) { filterCategories(); }
            public void insertUpdate(DocumentEvent e) { filterCategories(); }
        });

        markDoneBtn.addActionListener(e -> updateWorkoutStatus(true));
        markUndoneBtn.addActionListener(e -> updateWorkoutStatus(false));
    }
    
    // Styling helper for JList
    private void styleComponent(JList<String> list) {
        list.setBackground(new Color(45, 45, 45));
        list.setForeground(Color.WHITE);
        list.setSelectionBackground(new Color(0, 120, 215)); // A vibrant blue for selection
        list.setSelectionForeground(Color.WHITE);
        list.setFont(new Font("Poppins", Font.PLAIN, 14));
        list.setFixedCellHeight(30);
        list.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }
    
    // Styling helper for JButton
    private void styleComponent(JButton button, Color bgColor, Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("Poppins", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }

    private JPanel createTitledPanel(String title, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Poppins", Font.BOLD, 16));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(0, 5, 5, 0));
        panel.add(label, BorderLayout.NORTH);
        
        JScrollPane scrollPane = (JScrollPane) component;
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60,60,60)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // --- All original logic methods are preserved without change ---
    
    private void filterCategories() {
        String filter = searchField.getText().toLowerCase().trim();
        updateCategoryList(filter);
    }

    private void updateCategoryList(String filter) {
        categoryModel.clear();
        categories.keySet().stream()
            .filter(key -> key.toLowerCase().contains(filter))
            .forEach(categoryModel::addElement);
        
        clearSelectionState();
    }
    
    private void clearSelectionState() {
        selectedCategory = null;
        selectedSplit = null;
        selectedWorkout = null;

        splitModel.clear();
        workoutModel.clear();
        infoPane.setText("<html><body style='color:gray; font-family:Poppins; padding:10px;'>Select a category to begin.</body></html>");
        splitList.setEnabled(false);
        workoutList.setEnabled(false);
        updateButtons();
    }

    private void onCategorySelected() {
        String catName = categoryList.getSelectedValue();
        if (catName == null) {
            clearSelectionState();
            return;
        }

        selectedCategory = categories.get(catName);
        selectedSplit = null;
        selectedWorkout = null;
        
        splitModel.clear();
        workoutModel.clear();

        if (selectedCategory.splits != null && !selectedCategory.splits.isEmpty()) {
            selectedCategory.splits.forEach(s -> splitModel.addElement(s.name));
            splitList.setEnabled(true);
            workoutList.setEnabled(false);
            infoPane.setText("<html><body style='color:gray; font-family:Poppins; padding:10px;'>Select a split to see workouts.</body></html>");
        } else {
            splitList.setEnabled(false);
            workoutList.setEnabled(false);
            infoPane.setText("<html><body style='color:white; font-family:Poppins; padding:10px;'><pre>" + selectedCategory.description + "</pre></body></html>");
        }
        updateButtons();
    }

    private void onSplitSelected() {
        String splitName = splitList.getSelectedValue();
        if (splitName == null || selectedCategory == null) return;

        selectedSplit = selectedCategory.splits.stream()
            .filter(s -> s.name.equals(splitName))
            .findFirst().orElse(null);
        
        selectedWorkout = null;
        updateWorkoutList();

        if (selectedSplit != null) {
            workoutList.setEnabled(true);
            infoPane.setText("<html><body style='color:gray; font-family:Poppins; padding:10px;'>Select a workout to see details.</body></html>");
        } else {
            workoutList.setEnabled(false);
        }
        updateButtons();
    }

    private void onWorkoutSelected() {
        String rawValue = workoutList.getSelectedValue();
        if (rawValue == null || selectedSplit == null) {
            selectedWorkout = null;
        } else {
            String cleanName = rawValue.replace("✔ ", "");
            selectedWorkout = selectedSplit.workouts.stream()
                .filter(w -> w.name.equals(cleanName))
                .findFirst().orElse(null);
        }
        updateInfoPane();
        updateButtons();
    }

    private void updateWorkoutStatus(boolean isDone) {
        if (selectedWorkout != null) {
            selectedWorkout.done = isDone;
            int selectedIndex = workoutList.getSelectedIndex();
            updateWorkoutList();
            workoutList.setSelectedIndex(selectedIndex);
            updateInfoPane();
            updateButtons();
        }
    }
    
    private void updateWorkoutList() {
        if (selectedSplit == null) {
            workoutModel.clear();
            return;
        }
        workoutModel.clear();
        selectedSplit.workouts.forEach(w -> {
            String doneMark = w.done ? "✔ " : "";
            workoutModel.addElement(doneMark + w.name);
        });
    }

    private void updateInfoPane() {
        if (selectedWorkout != null) {
            Color textColor = selectedWorkout.done ? new Color(40, 167, 69) : Color.WHITE; // Green if done
            String status = selectedWorkout.done ? "<b>COMPLETED ✓</b><br><br>" : "";
            String html = String.format("<html><body style='color:rgb(%d,%d,%d); font-family:Poppins; padding:10px;'>%s<pre>%s</pre></body></html>",
                    textColor.getRed(), textColor.getGreen(), textColor.getBlue(),
                    status, selectedWorkout.description);
            infoPane.setText(html);
        } else if (selectedSplit != null) {
             infoPane.setText("<html><body style='color:gray; font-family:Poppins; padding:10px;'>Select a workout to see details.</body></html>");
        }
    }

    private void updateButtons() {
        if (selectedWorkout != null) {
            markDoneBtn.setEnabled(!selectedWorkout.done);
            markUndoneBtn.setEnabled(selectedWorkout.done);
        } else {
            markDoneBtn.setEnabled(false);
            markUndoneBtn.setEnabled(false);
        }
    }
}

