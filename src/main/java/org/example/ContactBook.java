package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.*;

import java.io.*;
import java.util.*;

public class ContactBook extends Application {

    private Stage stage;
    private Scene listScene, addScene;

    private ListView<String> listView = new ListView<>();
    private Label errorLabel = new Label();

    @Override
    public void start(Stage primaryStage) {

        this.stage = primaryStage;

        buildListScene();
        buildAddScene();

        stage.setTitle("Contact Book");
        stage.setScene(listScene);
        stage.show();

        loadContacts();
    }

    // ---------------- Scene 1 ----------------
    private void buildListScene() {

        Button addBtn = new Button("Add New");
        Button deleteBtn = new Button("Delete Selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> stage.setScene(addScene));

        deleteBtn.setOnAction(e -> deleteContact());

        refreshBtn.setOnAction(e -> loadContacts());

        VBox root = new VBox(10, listView, addBtn, deleteBtn, refreshBtn, errorLabel);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        listScene = new Scene(root, 480, 380);
    }

    // ---------------- Scene 2 ----------------
    private void buildAddScene() {

        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();

        Label err = new Label();

        Button saveBtn = new Button("Save");
        Button cancelBtn = new Button("Cancel");

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);

        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        grid.add(saveBtn, 0, 3);
        grid.add(cancelBtn, 1, 3);
        grid.add(err, 0, 4, 2, 1);

        saveBtn.setOnAction(e -> {

            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                err.setText("All fields required");
                return;
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter("contacts.txt", true))) {
                bw.write(name + "|" + phone + "|" + email);
                bw.newLine();
            } catch (IOException ex) {
                err.setText("Error saving file");
                return;
            }

            nameField.clear();
            phoneField.clear();
            emailField.clear();

            loadContacts();
            stage.setScene(listScene);
        });

        cancelBtn.setOnAction(e -> stage.setScene(listScene));

        addScene = new Scene(grid, 480, 380);
    }

    // ---------------- Load contacts ----------------
    private void loadContacts() {

        listView.getItems().clear();

        try (BufferedReader br = new BufferedReader(new FileReader("contacts.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] parts = line.split("\\|");

                if (parts.length == 3) {
                    listView.getItems().add(parts[0] + " --- " + parts[1] + " / " + parts[2]);
                }
            }

            errorLabel.setText("");

        } catch (IOException e) {
            errorLabel.setText("Error reading contacts.txt");
        }
    }

    // ---------------- Delete contact ----------------
    private void deleteContact() {

        int selected = listView.getSelectionModel().getSelectedIndex();

        if (selected < 0) return;

        List<String> all = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader("contacts.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {
                all.add(line);
            }

        } catch (IOException e) {
            errorLabel.setText("Error reading file");
            return;
        }

        all.remove(selected);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("contacts.txt"))) {

            for (String c : all) {
                bw.write(c);
                bw.newLine();
            }

        } catch (IOException e) {
            errorLabel.setText("Error writing file");
            return;
        }

        loadContacts();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
