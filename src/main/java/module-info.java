module org.example.recipemanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.recipemanagementsystem to javafx.fxml;
    exports org.example.recipemanagementsystem;
}