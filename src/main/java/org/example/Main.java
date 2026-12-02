package org.example;
import javafx.application.Application;
import javafx.stage.Stage;
import org.example.views.Login;
/** Main: componente de Código Vital. */
public class Main extends Application {
    public void start(Stage stage) {
        new Login().show(stage);
    } public static void main(String[] args) {
        launch(args);
    }
}
