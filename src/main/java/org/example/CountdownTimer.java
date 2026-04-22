package org.example;


import javafx.application.Application;
import javafx.animation.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline timeline;

    @Override
    public void start(Stage stage) {

        TextField input = new TextField();
        input.setPromptText("Enter minutes");

        Button startBtn = new Button("Start");
        Button pauseBtn = new Button("Pause / Resume");
        Button resetBtn = new Button("Reset");

        Label timeLabel = new Label("00:00");
        Label errorLabel = new Label();

        timeLabel.setStyle("-fx-font-size: 52px; -fx-font-weight: bold; -fx-font-family: monospace;");

        startBtn.setOnAction(e -> {
            try {
                int minutes = Integer.parseInt(input.getText().trim());

                if (minutes <= 0) {
                    errorLabel.setText("Enter a value greater than 0");
                    return;
                }

                errorLabel.setText("");
                startTimer(minutes * 60, timeLabel);

            } catch (Exception ex) {
                errorLabel.setText("Invalid input");
            }
        });

        pauseBtn.setOnAction(e -> {
            if (timeline == null) return;

            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
            } else {
                timeline.play();
            }
        });

        resetBtn.setOnAction(e -> {
            if (timeline != null) timeline.stop();
            remainingSeconds = 0;
            timeLabel.setText("00:00");
            timeLabel.setStyle("-fx-font-size: 52px; -fx-font-weight: bold; -fx-font-family: monospace; -fx-text-fill: black;");
        });

        VBox root = new VBox(16, input, startBtn, pauseBtn, resetBtn, timeLabel, errorLabel);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 30;");

        Scene scene = new Scene(root, 340, 260);

        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void startTimer(int seconds, Label label) {

        if (timeline != null) timeline.stop();

        remainingSeconds = seconds;

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {

            remainingSeconds--;

            int min = remainingSeconds / 60;
            int sec = remainingSeconds % 60;

            label.setText(String.format("%02d:%02d", min, sec));

            if (remainingSeconds <= 0) {
                timeline.stop();

                label.setText("00:00");
                label.setStyle(
                        "-fx-font-size: 52px; -fx-font-weight: bold; -fx-font-family: monospace; -fx-text-fill: red;"
                );

                FadeTransition fade = new FadeTransition(Duration.seconds(0.5), label);
                fade.setFromValue(1.0);
                fade.setToValue(0.1);
                fade.setAutoReverse(true);
                fade.setCycleCount(Animation.INDEFINITE);
                fade.play();
            }
        }));

        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        label.setStyle("-fx-font-size: 52px; -fx-font-weight: bold; -fx-font-family: monospace; -fx-text-fill: black;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}