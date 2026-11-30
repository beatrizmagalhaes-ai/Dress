package com.mycompany.jogo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    private static StackPane rootContainer;
    private static Group contentGroup;

    @Override
    public void start(Stage stage) throws IOException {
        Parent initialRoot = loadFXML("primary");

        contentGroup = new Group(initialRoot);
        rootContainer = new StackPane(contentGroup);
        rootContainer.setStyle("-fx-background-color: black;");

        scene = new Scene(rootContainer, 1280, 720);
        // Carrega o styles.css globalmente em todas as telas
        scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("MBM Dress");
        stage.setMaximized(true);
        stage.show();

        scene.widthProperty().addListener((obs, oldVal, newVal) -> ajustarEscala());
        scene.heightProperty().addListener((obs, oldVal, newVal) -> ajustarEscala());
        ajustarEscala();
    }

    public static void setRoot(String fxml) throws IOException {
        Parent newRoot = loadFXML(fxml);
        contentGroup.getChildren().setAll(newRoot);
        ajustarEscala();
    }

    private static void ajustarEscala() {
        if (contentGroup == null || contentGroup.getChildren().isEmpty() || scene == null) return;

        Parent root = (Parent) contentGroup.getChildren().get(0);
        double baseWidth = 1600.0;
        double baseHeight = 1080.0;

        if (root instanceof Region) {
            Region region = (Region) root;
            if (region.getPrefWidth() > 0) baseWidth = region.getPrefWidth();
            if (region.getPrefHeight() > 0) baseHeight = region.getPrefHeight();
            // Garante que o Group respeite o tamanho exato da tela desenhada
            region.setMinSize(baseWidth, baseHeight);
            region.setMaxSize(baseWidth, baseHeight);
        }

        double scaleX = scene.getWidth() / baseWidth;
        double scaleY = scene.getHeight() / baseHeight;
        double scale = Math.min(scaleX, scaleY);

        Scale scaleTransform = new Scale(scale, scale, 0, 0);
        contentGroup.getTransforms().setAll(scaleTransform);
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}