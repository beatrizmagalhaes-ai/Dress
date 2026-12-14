package com.mycompany.jogo;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class InventarioController {

    @FXML private AnchorPane inventarioPane;
    @FXML private Button btnVoltar;
    @FXML private Button btnUpgrades;

    @FXML private ImageView imgInv1, imgInv2, imgInv3;
    @FXML private ImageView imgInv4, imgInv5, imgInv6;
    @FXML private ImageView imgInv7, imgInv8, imgInv9;

    private List<Roupa> minhasRoupas = new ArrayList<>();

    @FXML
    public void initialize() {
        carregarFundoPorPersonagem();
        carregarRoupasPossuidas();

        inventarioPane.widthProperty().addListener((obs, o, n) -> reposicionarElementos());
        inventarioPane.heightProperty().addListener((obs, o, n) -> reposicionarElementos());
        Platform.runLater(this::reposicionarElementos);
    }

    private void carregarFundoPorPersonagem() {
        String arquivoFundo;
        switch (GameController.personagemAtual.toUpperCase()) {
            case "MARIANA":
                arquivoFundo = "fundoInventarioMariana.png";
                break;
            case "BEATRIZ":
                arquivoFundo = "fundoInventarioBeatriz.png";
                break;
            case "MARCO":
                arquivoFundo = "fundoInventarioMarco.png";
                break;
            case "MAYARA":
            default:
                arquivoFundo = "fundoInventarioMayara.png";
                break;
        }

        try {
            String imagePath = getClass().getResource(arquivoFundo).toExternalForm();
            inventarioPane.setStyle("-fx-background-image: url('" + imagePath + "'); " +
                                    "-fx-background-size: 100% 100%; " +
                                    "-fx-background-position: center; " +
                                    "-fx-background-repeat: no-repeat;");
        } catch (Exception e) {
            System.err.println("Aviso: " + arquivoFundo + " não encontrado.");
            inventarioPane.setStyle("-fx-background-color: linear-gradient(to bottom, #FFC4DF, #F89AC4);");
        }
    }

    private void reposicionarElementos() {
        double w = inventarioPane.getWidth();
        double h = inventarioPane.getHeight();
        if (w <= 0 || h <= 0) return;

        if (btnVoltar != null) {
            btnVoltar.setLayoutX(w * 0.048);
            btnVoltar.setLayoutY(h * 0.048);
            btnVoltar.setPrefWidth(w * 0.088);
            btnVoltar.setPrefHeight(h * 0.115);
        }

        if (btnUpgrades != null) {
            btnUpgrades.setLayoutX(w * 0.775);
            btnUpgrades.setLayoutY(h * 0.072);
            btnUpgrades.setPrefWidth(w * 0.140);
            btnUpgrades.setPrefHeight(h * 0.062);

            double fonte = Math.max(10, w * 0.0115);
            btnUpgrades.setStyle(String.format(
                "-fx-background-color: linear-gradient(to bottom, #E4C4FA, #BA8CE2); " +
                "-fx-border-color: #D4AF37; " +
                "-fx-border-width: 2.5px; " +
                "-fx-background-radius: 25px; " +
                "-fx-border-radius: 25px; " +
                "-fx-text-fill: #5B2C6F; " +
                "-fx-font-family: 'Arial Black'; " +
                "-fx-font-size: %.1fpx; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(61,26,0,0.45), 4, 0.5, 0, 2);",
                fonte
            ));
        }

        ImageView[] slots = {imgInv1, imgInv2, imgInv3, imgInv4, imgInv5, imgInv6, imgInv7, imgInv8, imgInv9};
        double[] colsX = {0.062, 0.370, 0.688};
        double[] rowsY = {0.185, 0.435, 0.688};
        double slotW = w * 0.255;
        double slotH = h * 0.220;

        for (int i = 0; i < 9; i++) {
            int col = i % 3;
            int row = i / 3;
            if (slots[i] != null) {
                slots[i].setFitWidth(slotW * 0.78);
                slots[i].setFitHeight(slotH * 0.82);
                slots[i].setLayoutX(w * colsX[col] + (slotW * 0.11));
                slots[i].setLayoutY(h * rowsY[row] + (slotH * 0.09));
            }
        }
    }

    private void carregarRoupasPossuidas() {
        minhasRoupas.clear();
        String[] categorias = "MARCO".equalsIgnoreCase(GameController.personagemAtual)
                ? new String[]{"CONJUNTO_M", "CAMISA_M", "CALCA_M", "ACESSORIO_M", "SAPATO_M"}
                : new String[]{"ACESSORIO", "SAPATO", "VESTIDO"};

        for (String cat : categorias) {
            for (Roupa r : BancoDeRoupas.getRoupasLojaPorCategoria(cat)) {
                if (r.isComprada()) {
                    minhasRoupas.add(r);
                }
            }
        }

        minhasRoupas.sort((a, b) -> Integer.compare(a.getPreco(), b.getPreco()));

        ImageView[] slots = {imgInv1, imgInv2, imgInv3, imgInv4, imgInv5, imgInv6, imgInv7, imgInv8, imgInv9};
        for (int i = 0; i < 9; i++) {
            if (slots[i] == null) continue;
            if (i < minhasRoupas.size()) {
                carregarIconeSlot(slots[i], minhasRoupas.get(i).getCaminhoIcone());
            } else {
                slots[i].setImage(null);
            }
        }
    }

    private void carregarIconeSlot(ImageView container, String caminho) {
        if (container == null || caminho == null || caminho.isEmpty()) return;
        try {
            InputStream is = getClass().getResourceAsStream(caminho);
            if (is != null) {
                Image img = new Image(is);
                container.setImage(img);
                container.setViewport(calcularAreaVisivel(img));
            }
        } catch (Exception ignored) {
        }
    }

    private Rectangle2D calcularAreaVisivel(Image img) {
        PixelReader reader = img.getPixelReader();
        int width = (int) img.getWidth();
        int height = (int) img.getHeight();
        if (reader == null || width <= 0 || height <= 0) {
            return new Rectangle2D(0, 0, Math.max(1, width), Math.max(1, height));
        }
        int minX = width, minY = height, maxX = 0, maxY = 0;
        boolean encontrou = false;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (((reader.getArgb(x, y) >>> 24) & 0xff) > 15) {
                    encontrou = true;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (!encontrou) return new Rectangle2D(0, 0, width, height);
        int margem = 6;
        minX = Math.max(0, minX - margem);
        minY = Math.max(0, minY - margem);
        maxX = Math.min(width - 1, maxX + margem);
        maxY = Math.min(height - 1, maxY + margem);
        return new Rectangle2D(minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);
    }

    private void fecharJanelaSeSeparada() {
        if (inventarioPane != null && inventarioPane.getScene() != null) {
            Stage stageAtual = (Stage) inventarioPane.getScene().getWindow();
            if (stageAtual != null && stageAtual.getOwner() != null) {
                stageAtual.close();
            }
        }
    }

    @FXML private void equiparSlot1() { selecionarParaVestir(0); }
    @FXML private void equiparSlot2() { selecionarParaVestir(1); }
    @FXML private void equiparSlot3() { selecionarParaVestir(2); }
    @FXML private void equiparSlot4() { selecionarParaVestir(3); }
    @FXML private void equiparSlot5() { selecionarParaVestir(4); }
    @FXML private void equiparSlot6() { selecionarParaVestir(5); }
    @FXML private void equiparSlot7() { selecionarParaVestir(6); }
    @FXML private void equiparSlot8() { selecionarParaVestir(7); }
    @FXML private void equiparSlot9() { selecionarParaVestir(8); }

    private void selecionarParaVestir(int indice) {
        if (indice >= minhasRoupas.size()) return;
        GameController.roupaVindaDoInventario = minhasRoupas.get(indice);
        try {
            fecharJanelaSeSeparada();
            App.setRoot("game");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void voltarParaLoja() throws IOException {
        if (inventarioPane != null && inventarioPane.getScene() != null) {
            Stage stageAtual = (Stage) inventarioPane.getScene().getWindow();
            if (stageAtual != null && stageAtual.getOwner() != null) {
                stageAtual.close();
                return;
            }
        }
        App.setRoot("loja");
    }

    @FXML
    private void irParaUpgrades() throws IOException {
        fecharJanelaSeSeparada();
        App.setRoot("upgrades");
    }
}