package com.example.oppproj;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;



public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        HomePage homePage = new HomePage();  // our custom class for UI
        Scene scene = new Scene(homePage.getView(), 900, 600);
        stage.setTitle("EasyECE Components");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
