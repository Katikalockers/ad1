package se233.audioconverter;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se233.audioconverter.view.MainView;

public class Launcher extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainView mainView = new MainView();

        Scene scene = new Scene(mainView, 700, 500);
        primaryStage.setTitle("Audio Converter");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

