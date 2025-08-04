package com.example.stickynotes;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import javafx.scene.control.Button;

public class NoteController {

    @FXML
    private TextArea noteTextArea;

    @FXML
    private Button closeButton;

    private String noteText;

    @FXML
    public void initialize() {
        closeButton.setOnAction(e -> ((Stage) closeButton.getScene().getWindow()).close());
    }

    public void setNoteText(String text) {
        this.noteText = text;
        noteTextArea.setText(text);
    }

    public String getUpdatedText() {
        return noteTextArea.getText();
    }
}
