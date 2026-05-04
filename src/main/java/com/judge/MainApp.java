package com.judge;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlLocation = getClass().getResource("/fxml/Main.fxml");
        if (fxmlLocation == null) {
            System.err.println("Không tìm thấy file fxml/Main.fxml! Đảm bảo file nằm trong thư mục src hoặc classpath.");
            System.exit(1);
        }
        
        Parent root = FXMLLoader.load(fxmlLocation);
        Scene scene = new Scene(root, 1000, 600);
        
        primaryStage.setTitle("AI Online Judge System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
