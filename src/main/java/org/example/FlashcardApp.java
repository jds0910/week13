package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import java.io.*;
import java.util.*;

public class FlashcardApp extends Application {

    private ArrayList<String[]> cards = new ArrayList<>();
    private int index = 0;
    private boolean showingQuestion = true;

    private Label indexLabel = new Label();
    private Label cardLabel = new Label();

    private Button flipBtn = new Button("Flip");
    private Button nextBtn = new Button("Next");
    private Button prevBtn = new Button("Previous");

    @Override
    public void start(Stage stage) {

        loadCards();

        if (cards.isEmpty()) {
            System.out.println("No cards found. Add cards to cards.txt and restart.");
            return;
        }

        indexLabel.setStyle("-fx-font-size: 14px;");

        cardLabel.setWrapText(true);

        flipBtn.setOnAction(e -> {
            showingQuestion = !showingQuestion;
            updateDisplay();
        });

        nextBtn.setOnAction(e -> {
            index = (index + 1) % cards.size();
            showingQuestion = true;
            updateDisplay();
        });

        prevBtn.setOnAction(e -> {
            index = (index - 1 + cards.size()) % cards.size();
            showingQuestion = true;
            updateDisplay();
        });

        VBox buttons = new VBox(10, flipBtn, nextBtn, prevBtn);

        VBox root = new VBox(16, indexLabel, cardLabel, buttons);
        root.setStyle("-fx-padding: 30; -fx-alignment: center;");

        Scene scene = new Scene(root, 480, 300);

        updateDisplay();

        stage.setTitle("Flashcards");
        stage.setScene(scene);
        stage.show();
    }

    private void updateDisplay() {

        String[] card = cards.get(index);

        indexLabel.setText("Card " + (index + 1) + " / " + cards.size());

        if (showingQuestion) {
            cardLabel.setText(card[0]);
            cardLabel.setStyle(
                    "-fx-font-size: 20px; -fx-font-weight: bold; " +
                            "-fx-background-color: lightblue; -fx-padding: 10;"
            );
        } else {
            cardLabel.setText(card[1]);
            cardLabel.setStyle(
                    "-fx-font-size: 20px; -fx-font-weight: bold; " +
                            "-fx-background-color: lightgreen; -fx-padding: 10;"
            );
        }
    }

    private void loadCards() {
        try (BufferedReader br = new BufferedReader(new FileReader("cards.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length == 2) {
                    cards.add(parts);
                }
            }

        } catch (IOException e) {
            System.out.println("No cards found. Add cards to cards.txt and restart.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}