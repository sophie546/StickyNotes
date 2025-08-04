module com.example.stickynotes {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.stickynotes to javafx.fxml;
    exports com.example.stickynotes;
}