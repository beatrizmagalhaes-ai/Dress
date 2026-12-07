package com.mycompany.jogo;

import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;

public class PrimaryController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private Button btnJogar;

    @FXML
    private Button btnRanking;

    @FXML
    private Button btnCreditos;

    @FXML
    private Button btnEncerrar;

    @FXML
    public void initialize() {
        rootPane.widthProperty().addListener((obs, o, n) -> reposicionarBotoes());
        rootPane.heightProperty().addListener((obs, o, n) -> reposicionarBotoes());
        Platform.runLater(this::reposicionarBotoes);
    }

    private void reposicionarBotoes() {
        double w = rootPane.getWidth();
        double h = rootPane.getHeight();
        if (w <= 0 || h <= 0) return;

        double x = w * 0.715;
        double largura = w * 0.245;
        double altura = h * 0.105;

        double tamanhoFonte = Math.max(10, w * 0.0165);
        double paddingEsquerda = w * 0.045; // Escala junto com o ícone da placa!

        String estilo = String.format(
            "-fx-font-size: %.1fpx; -fx-padding: 0 10px 0 %.1fpx;",
            tamanhoFonte, paddingEsquerda
        );

        configurarBotao(btnJogar, x, h * 0.340, largura, altura, estilo);
        configurarBotao(btnRanking, x, h * 0.490, largura, altura, estilo);
        configurarBotao(btnCreditos, x, h * 0.640, largura, altura, estilo);
        configurarBotao(btnEncerrar, x, h * 0.790, largura, altura, estilo);
    }

    private void configurarBotao(Button btn, double x, double y, double w, double h, String estilo) {
        btn.setLayoutX(x);
        btn.setLayoutY(y);
        btn.setPrefWidth(w);
        btn.setPrefHeight(h);
        btn.setStyle(estilo);
    }

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }

    @FXML
    private void abrirRanking(ActionEvent event) throws IOException {
        App.setRoot("ranking");
    }

    @FXML
    private void abrirCreditos(ActionEvent event) throws IOException {
        App.setRoot("creditos");
    }

    @FXML
    private void encerrarJogo(ActionEvent event) {
        Platform.exit();
        System.exit(0);
    }
}