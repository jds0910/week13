package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;
import java.io.*;

public class Main extends Application {

    private TextField categoryField;
    private TextField amountField;
    private TextField noteField;
    private TextArea summaryArea;
    private Label statusLabel;
    private static final String FILE_NAME = "expenses.txt";

    @Override
    public void start(Stage stage) throws Exception {
        // Create form fields
        categoryField = new TextField();
        amountField = new TextField();
        noteField = new TextField();

        // Create GridPane form
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(12);
        formGrid.setPadding(new Insets(20));

        // Add labels and fields to grid
        formGrid.add(new Label("Category:"), 0, 0);
        formGrid.add(categoryField, 1, 0);
        formGrid.add(new Label("Amount:"), 0, 1);
        formGrid.add(amountField, 1, 1);
        formGrid.add(new Label("Note:"), 0, 2);
        formGrid.add(noteField, 1, 2);

        // Create buttons
        Button addButton = new Button("Add Expense");
        Button summaryButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");

        // Create status label
        statusLabel = new Label();

        // Create summary area (non-editable)
        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(200);

        // Button actions
        addButton.setOnAction(e -> addExpense());
        summaryButton.setOnAction(e -> showSummary());
        clearButton.setOnAction(e -> clearFields());

        // Create button row
        HBox buttonBox = new HBox(10, addButton, summaryButton, clearButton);
        buttonBox.setPadding(new Insets(0, 20, 0, 20));

        // Create main VBox layout
        VBox mainLayout = new VBox(12);
        mainLayout.setPadding(new Insets(20));
        mainLayout.getChildren().addAll(formGrid, buttonBox, statusLabel, summaryArea);

        // Set up scene and stage
        Scene scene = new Scene(mainLayout, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

    private void addExpense() {
        String category = categoryField.getText().trim();
        String amountText = amountField.getText().trim();
        String note = noteField.getText().trim();

        // Validate inputs
        if (category.isEmpty() || amountText.isEmpty()) {
            statusLabel.setText("Error: Category and Amount are required!");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            // Append to file
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
                bw.write(category + "|" + amount + "|" + note);
                bw.newLine();
            }

            // Success message
            statusLabel.setText("Saved! ✓");
            statusLabel.setStyle("-fx-text-fill: green;");

            // Clear input fields but keep the status message
            categoryField.clear();
            amountField.clear();
            noteField.clear();

        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Amount must be a valid number!");
            statusLabel.setStyle("-fx-text-fill: red;");
        } catch (IOException e) {
            statusLabel.setText("Error: Could not save to file!");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void showSummary() {
        StringBuilder display = new StringBuilder();
        double total = 0.0;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            boolean hasEntries = false;

            while ((line = br.readLine()) != null) {
                hasEntries = true;
                String[] parts = line.split("\\|");

                if (parts.length >= 2) {
                    String category = parts[0];
                    double amount = Double.parseDouble(parts[1]);
                    String note = (parts.length >= 3 && !parts[2].isEmpty()) ? parts[2] : "no note";

                    display.append(String.format("%s --- $%.2f (%s)%n", category, amount, note));
                    total += amount;
                }
            }

            if (!hasEntries) {
                summaryArea.setText("No expenses recorded yet.\nAdd some expenses using the form above.");
                return;
            }

            display.append(String.format("%nTotal: $%.2f", total));
            summaryArea.setText(display.toString());
            statusLabel.setText("Summary updated!");
            statusLabel.setStyle("-fx-text-fill: green;");

        } catch (FileNotFoundException e) {
            summaryArea.setText("No expenses recorded yet.\nAdd some expenses using the form above.");
        } catch (IOException e) {
            statusLabel.setText("Error: Could not read file!");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void clearFields() {
        categoryField.clear();
        amountField.clear();
        noteField.clear();
        statusLabel.setText("Fields cleared");
        statusLabel.setStyle("-fx-text-fill: #333333;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}