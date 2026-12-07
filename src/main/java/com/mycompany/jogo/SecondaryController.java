package com.mycompany.jogo;

import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;

public class SecondaryController {

    @FXML
    private AnchorPane secondaryPane;

    @FXML
    private Button btnVoltar;

    @FXML
    private Button btnMariana;

    @FXML
    private Button btnMayara;

    @FXML
    private Button btnBeatriz;

    @FXML
    private Button btnMarco;

    @FXML
    public void initialize() {
        secondaryPane.widthProperty().addListener((obs, o, n) -> reposicionarElementos());
        secondaryPane.heightProperty().addListener((obs, o, n) -> reposicionarElementos());
        Platform.runLater(this::reposicionarElementos);
    }

    private void reposicionarElementos() {
        double w = secondaryPane.getWidth();
        double h = secondaryPane.getHeight();
        if (w <= 0 || h <= 0) return;

        // Botão Voltar (seta rosa no canto superior esquerdo)
        btnVoltar.setLayoutX(w * 0.015);
        btnVoltar.setLayoutY(h * 0.030);
        btnVoltar.setPrefWidth(w * 0.075);
        btnVoltar.setPrefHeight(h * 0.115);

        // Posição e tamanho proporcionais às 4 placas douradas dos personagens
        double y = h * 0.927;
        double largura = w * 0.145;
        double altura = h * 0.048;
        double tamanhoFonte = Math.max(9, w * 0.0135);

        String estilo = String.format(
            "-fx-font-size: %.1fpx; -fx-padding: 0 4px 0 4px; -fx-alignment: center;",
            tamanhoFonte
        );

        configurarBotao(btnMariana, w * 0.055, y, largura, altura, estilo);
        configurarBotao(btnMayara,  w * 0.305, y, largura, altura, estilo);
        configurarBotao(btnBeatriz, w * 0.555, y, largura, altura, estilo);
        configurarBotao(btnMarco,   w * 0.805, y, largura, altura, estilo);
    }

    private void configurarBotao(Button btn, double x, double y, double w, double h, String estilo) {
        btn.setLayoutX(x);
        btn.setLayoutY(y);
        btn.setPrefWidth(w);
        btn.setPrefHeight(h);
        btn.setStyle(estilo);
    }

    @FXML
    private void voltarTela() throws IOException {
        App.setRoot("primary");
    }

    @FXML
    private void selecionarMariana() throws IOException {
        GameController.personagemAtual = "MARIANA";
        GameController.fundoAtual = "fundoMariana.png";
        GameController.imagemBonecoAtual = "marianaBase.png";
        App.setRoot("game");
    }

    @FXML
    private void selecionarMayara() throws IOException {
        GameController.personagemAtual = "MAYARA";
        GameController.fundoAtual = "fundoMayara.png";
        GameController.imagemBonecoAtual = "mayaraBase.png";
        App.setRoot("game");
    }

    @FXML
    private void selecionarBeatriz() throws IOException {
        GameController.personagemAtual = "BEATRIZ";
        GameController.fundoAtual = "fundoBeatriz.png";
        GameController.imagemBonecoAtual = "beatrizBase.png";
        App.setRoot("game");
    }

    @FXML
    private void selecionarMarco() throws IOException {
        GameController.personagemAtual = "MARCO";
        GameController.fundoAtual = "fundoMarco.png";
        GameController.imagemBonecoAtual = "marcoBase.png";
        App.setRoot("game");
    }

    @FXML
    private void voltarParaMenu() throws IOException {
        App.setRoot("primary");
    }
}