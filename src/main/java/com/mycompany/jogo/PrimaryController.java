package com.mycompany.jogo;

import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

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
        double paddingEsquerda = w * 0.045;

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
    private void abrirCreditos(ActionEvent event) {
        Stage janelaCreditos = new Stage();
        janelaCreditos.initModality(Modality.APPLICATION_MODAL);
        janelaCreditos.initStyle(StageStyle.UTILITY);
        janelaCreditos.setTitle("Créditos - MBM Dress");
        janelaCreditos.setResizable(false);

        Label titulo = new Label("✨ MBM DRESS ✨");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #d63384;");

        Label subtitulo = new Label("Desenvolvido por:");
        subtitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #8a5a00;");

        Label nomes = new Label(
            "• Mariana Paula\n" +
            "• Beatriz Magalhães\n" +
            "• Mayara Vicente"
        );
        nomes.setStyle("-fx-font-size: 16px; -fx-text-fill: #4a2c3a; -fx-line-spacing: 5px;");

        Label infoAcademica = new Label(
            "Turma: 1213\n" +
            "Disciplina: Tópicos de Linguagens de Programação\n" +
            "Instituto Federal de Mato Grosso do Sul (IFMS) - 2026"
        );
        infoAcademica.setStyle("-fx-font-size: 13px; -fx-text-fill: #4a2c3a; -fx-text-alignment: center; -fx-line-spacing: 3px;");
        infoAcademica.setAlignment(Pos.CENTER);

        Label tecnologias = new Label(
            "Tecnologias utilizadas:\n" +
            "Java 21 • JavaFX 21 • FXML • Maven\n" +
            "PostgreSQL • JDBC • JLayer (Áudio MP3)"
        );
        tecnologias.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #8a5a00; -fx-text-alignment: center; -fx-line-spacing: 3px;");
        tecnologias.setAlignment(Pos.CENTER);
        tecnologias.setWrapText(true);

        Button btnFechar = new Button("FECHAR");
        btnFechar.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #ffe082, #ffca28); " +
            "-fx-border-color: #d4a017; -fx-border-width: 2px; -fx-border-radius: 15px; " +
            "-fx-background-radius: 15px; -fx-font-weight: bold; -fx-text-fill: #d63384; " +
            "-fx-font-size: 14px; -fx-padding: 8px 25px; -fx-cursor: hand;"
        );
        btnFechar.setOnAction(e -> janelaCreditos.close());

        VBox layout = new VBox(12, titulo, subtitulo, nomes, infoAcademica, tecnologias, btnFechar);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25, 30, 25, 30));
        layout.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #fff0f6, #ffe3ec); " +
            "-fx-border-color: #f3c64f; -fx-border-width: 4px;"
        );

        Scene cena = new Scene(layout, 520, 440);
        janelaCreditos.setScene(cena);
        janelaCreditos.showAndWait();
    }

    @FXML
    private void encerrarJogo(ActionEvent event) {
        Platform.exit();
        System.exit(0);
    }
}