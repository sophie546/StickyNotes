package com.example.stickynotes;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class HelloController {
    @FXML private VBox notesContainer;
    @FXML private Button addNoteButton;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button exitButton;

    private final String FILE_NAME = "notes.txt";
    private HBox currentlyEditingNote = null;
    private static final String NOTE_SEPARATOR = "---NOTE_END---";

    @FXML
    public void initialize() {
        loadNotes();

        addNoteButton.setOnAction(e -> {
            currentlyEditingNote = null;
            showNoteEditor("");
        });
        searchButton.setOnAction(e -> searchNotes());
        exitButton.setOnAction(e -> System.exit(0));

        styleButton(addNoteButton, "#FFC107", "#FFB300");
        styleButton(searchButton, "#2196F3", "#1976D2");
        styleButton(exitButton, "#424242", "#333333");

        searchField.setStyle("-fx-background-color: #2A2A2A; -fx-text-fill: #E0E0E0; -fx-font-size: 14;");
        searchField.setOnMouseEntered(e -> searchField.setStyle("-fx-background-color: #333333; -fx-text-fill: #E0E0E0; -fx-font-size: 14;"));
        searchField.setOnMouseExited(e -> searchField.setStyle("-fx-background-color: #2A2A2A; -fx-text-fill: #E0E0E0; -fx-font-size: 14;"));
    }

    private void showNoteEditor(String currentText) {
        try {
            Stage editorStage = new Stage();
            editorStage.initModality(Modality.APPLICATION_MODAL);
            editorStage.initStyle(StageStyle.UTILITY);
            editorStage.setTitle(currentlyEditingNote == null ? "New Note" : "Edit Note");

            TextArea editorArea = new TextArea(currentText);
            editorArea.setWrapText(true);
            editorArea.setStyle("-fx-control-inner-background: #2A2A2A; " +
                    "-fx-text-fill: #E0E0E0; " +
                    "-fx-font-size: 14;");

            HBox buttonBox = new HBox(10);
            Button saveButton = new Button("Save");
            styleButton(saveButton, "#4CAF50", "#3e9142");
            Button deleteButton = new Button("Delete");
            styleButton(deleteButton, "#F44336", "#D32F2F");
            buttonBox.getChildren().addAll(saveButton, deleteButton);

            VBox editorLayout = new VBox(10);
            editorLayout.setStyle("-fx-background-color: #1E1E1E; -fx-padding: 15;");
            editorLayout.getChildren().addAll(editorArea, buttonBox);

            saveButton.setOnAction(e -> {
                String newText = editorArea.getText().trim();
                if (!newText.isEmpty()) {
                    if (currentlyEditingNote == null) {
                        addNoteToUI(newText);
                    } else {
                        updateNote(currentlyEditingNote, newText);
                    }
                    saveNotes();
                }
                editorStage.close();
            });

            deleteButton.setOnAction(e -> {
                if (currentlyEditingNote != null) {
                    deleteNote(currentlyEditingNote);
                }
                editorStage.close();
            });

            editorStage.setScene(new Scene(editorLayout, 350, 250));
            editorStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addNoteToUI(String text) {
        HBox noteBox = new HBox(10);
        noteBox.setStyle("-fx-background-color: #2A2A2A; " +
                "-fx-background-radius: 5; " +
                "-fx-padding: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 1, 1);");

        noteBox.setOnMouseEntered(e -> noteBox.setStyle(
                "-fx-background-color: #333333; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 1, 1);"));

        noteBox.setOnMouseExited(e -> noteBox.setStyle(
                "-fx-background-color: #2A2A2A; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 1, 1);"));

        Label noteLabel = new Label(text);
        noteLabel.setStyle("-fx-text-fill: #E0E0E0; -fx-font-size: 14;");
        noteLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(noteLabel, Priority.ALWAYS);

        Button deleteButton = new Button("✖");
        deleteButton.setStyle("-fx-text-fill: white; -fx-background-color: transparent;");
        deleteButton.setOnMouseEntered(e -> deleteButton.setStyle(
                "-fx-text-fill: #F44336; " +
                        "-fx-background-color: transparent; " +
                        "-fx-font-weight: bold;"));
        deleteButton.setOnMouseExited(e -> deleteButton.setStyle(
                "-fx-text-fill: white; " +
                        "-fx-background-color: transparent;"));

        deleteButton.setOnAction(e -> {
            notesContainer.getChildren().remove(noteBox);
            saveNotes();
        });

        noteBox.getChildren().addAll(noteLabel, deleteButton);

        noteBox.setOnMouseClicked(e -> {
            if (e.getClickCount() == 1) {
                currentlyEditingNote = noteBox;
                showNoteEditor(noteLabel.getText());
            }
        });

        notesContainer.getChildren().add(noteBox);
    }

    private void updateNote(HBox noteBox, String newText) {
        Label noteLabel = (Label) noteBox.getChildren().get(0);
        noteLabel.setText(newText);
    }

    private void deleteNote(HBox noteBox) {
        notesContainer.getChildren().remove(noteBox);
        saveNotes();
    }

    private void searchNotes() {
        String query = searchField.getText().toLowerCase();
        for (var node : notesContainer.getChildren()) {
            HBox noteBox = (HBox) node;
            Label noteLabel = (Label) noteBox.getChildren().get(0);
            boolean matches = noteLabel.getText().toLowerCase().contains(query);
            noteBox.setVisible(matches);
            noteBox.setManaged(matches);
        }
    }

    private void loadNotes() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            StringBuilder noteBuilder = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.equals(NOTE_SEPARATOR)) {
                    if (noteBuilder.length() > 0) {
                        addNoteToUI(noteBuilder.toString());
                        noteBuilder = new StringBuilder();
                    }
                } else {
                    if (noteBuilder.length() > 0) {
                        noteBuilder.append("\n");
                    }
                    noteBuilder.append(line);
                }
            }
            // Add the last note if exists
            if (noteBuilder.length() > 0) {
                addNoteToUI(noteBuilder.toString());
            }
        } catch (IOException e) {
            // File doesn't exist yet
        }
    }

    private void saveNotes() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (var node : notesContainer.getChildren()) {
                HBox noteBox = (HBox) node;
                Label noteLabel = (Label) noteBox.getChildren().get(0);
                writer.write(noteLabel.getText());
                writer.newLine();
                writer.write(NOTE_SEPARATOR);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void styleButton(Button button, String normalColor, String hoverColor) {
        button.setStyle("-fx-background-color: " + normalColor + "; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 14; " +
                "-fx-background-radius: 5; " +
                "-fx-padding: 8 15;");

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-background-color: " + hoverColor + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 8 15;")
        );

        button.setOnMouseExited(e ->
                button.setStyle("-fx-background-color: " + normalColor + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-background-radius: 5; " +
                        "-fx-padding: 8 15;")
        );
    }
}