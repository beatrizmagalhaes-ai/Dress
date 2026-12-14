package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.model.Jogador;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class LojaController {

    @FXML private AnchorPane lojaPane;
    @FXML private Button btnVoltar;
    @FXML private Button btnVerInventario;
    @FXML private Label lblMoedas;
    @FXML private Label lblFeedback;

    @FXML private VBox slotBox1, slotBox2, slotBox3, slotBox4;
    @FXML private VBox slotBox5, slotBox6, slotBox7, slotBox8;

    @FXML private ImageView imgItem1, imgItem2, imgItem3, imgItem4;
    @FXML private ImageView imgItem5, imgItem6, imgItem7, imgItem8;

    @FXML private Button btnComprar1, btnComprar2, btnComprar3, btnComprar4;
    @FXML private Button btnComprar5, btnComprar6, btnComprar7, btnComprar8;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private Jogador jogadorLogado;
    private List<Roupa> itensLoja = new ArrayList<>();
    private Stage stageInventarioAberto;

    @FXML
    public void initialize() {
        carregarFundoPorPersonagem();
        atualizarDadosJogador();
        carregarItensDaLoja();

        lojaPane.widthProperty().addListener((obs, o, n) -> reposicionarElementos());
        lojaPane.heightProperty().addListener((obs, o, n) -> reposicionarElementos());
        Platform.runLater(this::reposicionarElementos);
    }

    private void carregarFundoPorPersonagem() {
        String arquivoFundo;
        switch (GameController.personagemAtual.toUpperCase()) {
            case "MARIANA":
                arquivoFundo = "fundoLojaMariana.png";
                break;
            case "BEATRIZ":
                arquivoFundo = "fundoLojaBeatriz.png";
                break;
            case "MARCO":
                arquivoFundo = "fundoLojaMarco.png";
                break;
            case "MAYARA":
            default:
                arquivoFundo = "fundoLojaMayara.png";
                break;
        }

        try {
            String imagePath = getClass().getResource(arquivoFundo).toExternalForm();
            lojaPane.setStyle("-fx-background-image: url('" + imagePath + "'); " +
                              "-fx-background-size: 100% 100%; " +
                              "-fx-background-position: center; " +
                              "-fx-background-repeat: no-repeat;");
        } catch (Exception e) {
            System.err.println("Aviso: " + arquivoFundo + " não encontrado.");
            lojaPane.setStyle("-fx-background-color: linear-gradient(to bottom, #FFC4DF, #F89AC4);");
        }
    }

    private void reposicionarElementos() {
        double w = lojaPane.getWidth();
        double h = lojaPane.getHeight();
        if (w <= 0 || h <= 0) return;

        // 1. Botão Voltar (seta no canto superior esquerdo)
        if (btnVoltar != null) {
            btnVoltar.setLayoutX(w * 0.045);
            btnVoltar.setLayoutY(h * 0.045);
            btnVoltar.setPrefWidth(w * 0.088);
            btnVoltar.setPrefHeight(h * 0.115);
        }

        // 2. Placar de Moedas (dentro da placa marrom)
        if (lblMoedas != null) {
            lblMoedas.setLayoutX(w * 0.785);
            lblMoedas.setLayoutY(h * 0.068);
            lblMoedas.setPrefWidth(w * 0.150);
            lblMoedas.setPrefHeight(h * 0.075);
            lblMoedas.setStyle(String.format(
                "-fx-font-size: %.1fpx; -fx-alignment: center; -fx-text-fill: #FF70B8; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, #3D1A00, 3, 0.8, 0, 1);",
                Math.max(14, w * 0.024)
            ));
        }

        // 3. Feedback de compra
        if (lblFeedback != null) {
            lblFeedback.setLayoutX(w * 0.25);
            lblFeedback.setLayoutY(h * 0.145);
            lblFeedback.setPrefWidth(w * 0.50);
            lblFeedback.setPrefHeight(h * 0.035);
        }

        // 4. Botão invisível em cima do botão dourado "Ver Inventário" (centro inferior)
        if (btnVerInventario != null) {
            btnVerInventario.setLayoutX(w * 0.395);
            btnVerInventario.setLayoutY(h * 0.780);
            btnVerInventario.setPrefWidth(w * 0.210);
            btnVerInventario.setPrefHeight(h * 0.100);
        }

        // 5. Os 8 Slots das Molduras Douradas
        VBox[] boxes = {slotBox1, slotBox2, slotBox3, slotBox4, slotBox5, slotBox6, slotBox7, slotBox8};
        ImageView[] imgs = {imgItem1, imgItem2, imgItem3, imgItem4, imgItem5, imgItem6, imgItem7, imgItem8};
        Button[] botoes = {btnComprar1, btnComprar2, btnComprar3, btnComprar4, btnComprar5, btnComprar6, btnComprar7, btnComprar8};

        double[] slotsX = {0.062, 0.370, 0.688,  0.062, 0.370, 0.688,  0.062, 0.688};
        double[] slotsY = {0.185, 0.185, 0.185,  0.445, 0.445, 0.445,  0.705, 0.705};
        double boxW = w * 0.255;
        double boxH = h * 0.230;
        double fonteBtn = Math.max(11, w * 0.012);

        for (int i = 0; i < 8; i++) {
            if (boxes[i] != null) {
                boxes[i].setLayoutX(w * slotsX[i]);
                boxes[i].setLayoutY(h * slotsY[i]);
                boxes[i].setPrefWidth(boxW);
                boxes[i].setPrefHeight(boxH);
            }
            if (imgs[i] != null) {
                imgs[i].setFitWidth(boxW * 0.72);
                imgs[i].setFitHeight(boxH * 0.65);
            }
            if (botoes[i] != null) {
                botoes[i].setPrefWidth(boxW * 0.62);
                botoes[i].setPrefHeight(boxH * 0.22);
                aplicarEstiloBotao(botoes[i], i, fonteBtn);
            }
        }
    }

    private void aplicarEstiloBotao(Button btn, int indice, double fonte) {
        boolean comprada = (indice < itensLoja.size()) && itensLoja.get(indice).isComprada();
        if (comprada) {
            btn.setStyle(String.format(
                "-fx-background-color: #2E8B57; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: %.1fpx; -fx-background-radius: 15;",
                fonte
            ));
        } else {
            btn.setStyle(String.format(
                "-fx-background-color: linear-gradient(to bottom, #FF85C1, #FF1493); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: %.1fpx; -fx-background-radius: 15; -fx-border-color: #D4AF37; -fx-border-width: 2; -fx-border-radius: 15; -fx-cursor: hand;",
                fonte
            ));
        }
    }

    private void atualizarDadosJogador() {
        try {
            jogadorLogado = jogadorDAO.buscarPorNome(GameController.personagemAtual.toUpperCase());
        } catch (Exception e) {
            System.err.println("Erro ao buscar jogador na loja: " + e.getMessage());
        }

        if (jogadorLogado != null) {
            if (jogadorLogado.getMoedas() == 0 && GameController.moedasGlobais <= 0) {
                GameController.moedasGlobais = 1000;
                jogadorLogado.setMoedas(1000);
                jogadorDAO.atualizarMoedas(jogadorLogado.getId(), 1000);
            } else if (GameController.moedasGlobais <= 0) {
                GameController.moedasGlobais = jogadorLogado.getMoedas();
            } else {
                jogadorLogado.setMoedas(GameController.moedasGlobais);
            }
        } else {
            if (GameController.moedasGlobais <= 0) {
                GameController.moedasGlobais = 1000;
            }
        }

        if (lblMoedas != null) {
            lblMoedas.setText(String.valueOf(GameController.moedasGlobais));
        }
    }

    private void carregarItensDaLoja() {
        itensLoja.clear();
        String[] categorias = "MARCO".equalsIgnoreCase(GameController.personagemAtual)
                ? new String[]{"CONJUNTO_M", "CAMISA_M", "CALCA_M", "ACESSORIO_M", "SAPATO_M"}
                : new String[]{"ACESSORIO", "SAPATO", "VESTIDO"};

        for (String cat : categorias) {
            itensLoja.addAll(BancoDeRoupas.getRoupasLojaPorCategoria(cat));
        }

        // Ordena do mais barato (350) para o mais caro (1000)
        itensLoja.sort((a, b) -> Integer.compare(a.getPreco(), b.getPreco()));

        VBox[] boxes = {slotBox1, slotBox2, slotBox3, slotBox4, slotBox5, slotBox6, slotBox7, slotBox8};
        ImageView[] imgs = {imgItem1, imgItem2, imgItem3, imgItem4, imgItem5, imgItem6, imgItem7, imgItem8};
        Button[] botoes = {btnComprar1, btnComprar2, btnComprar3, btnComprar4, btnComprar5, btnComprar6, btnComprar7, btnComprar8};

        for (int i = 0; i < 8; i++) {
            if (i < itensLoja.size()) {
                Roupa r = itensLoja.get(i);
                if (boxes[i] != null) boxes[i].setVisible(true);
                carregarIconeSlot(imgs[i], r.getCaminhoIcone());

                if (botoes[i] != null) {
                    if (r.isComprada()) {
                        botoes[i].setText("COMPRADO ✓");
                        botoes[i].setDisable(true);
                    } else {
                        botoes[i].setText("🪙 " + r.getPreco());
                        botoes[i].setDisable(false);
                    }
                }
            } else {
                if (boxes[i] != null) boxes[i].setVisible(false);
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
            } else {
                container.setImage(null);
            }
        } catch (Exception e) {
            container.setImage(null);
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

    @FXML private void comprarItem1() { comprarItem(0); }
    @FXML private void comprarItem2() { comprarItem(1); }
    @FXML private void comprarItem3() { comprarItem(2); }
    @FXML private void comprarItem4() { comprarItem(3); }
    @FXML private void comprarItem5() { comprarItem(4); }
    @FXML private void comprarItem6() { comprarItem(5); }
    @FXML private void comprarItem7() { comprarItem(6); }
    @FXML private void comprarItem8() { comprarItem(7); }

    private void comprarItem(int indice) {
        if (indice >= itensLoja.size()) return;
        Roupa item = itensLoja.get(indice);
        if (item.isComprada()) return;

        int saldoAtual = GameController.moedasGlobais >= 0 ? GameController.moedasGlobais : 0;
        try {
            saldoAtual = Integer.parseInt(lblMoedas.getText().trim());
        } catch (NumberFormatException ignored) {
        }

        if (saldoAtual < item.getPreco()) {
            mostrarFeedback("Moedas insuficientes! Precisa de " + item.getPreco() + " moedas.", "#B22222");
            return;
        }

        int novoSaldo = saldoAtual - item.getPreco();
        GameController.moedasGlobais = novoSaldo;
        lblMoedas.setText(String.valueOf(novoSaldo));

        if (jogadorLogado != null) {
            jogadorLogado.setMoedas(novoSaldo);
            jogadorDAO.atualizarMoedas(jogadorLogado.getId(), novoSaldo);
        }

        item.setComprada(true);
        carregarItensDaLoja();
        reposicionarElementos();
        mostrarFeedback("'" + item.getNome() + "' comprada! Veja no Inventário.", "#006400");
    }

    private void mostrarFeedback(String texto, String corHex) {
        if (lblFeedback == null) return;
        lblFeedback.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + corHex + "; -fx-effect: dropshadow(gaussian, white, 4, 0.9, 0, 0);");
        lblFeedback.setText(texto);

        PauseTransition pausa = new PauseTransition(Duration.seconds(2.5));
        pausa.setOnFinished(e -> lblFeedback.setText(""));
        pausa.play();
    }

    @FXML
    private void abrirInventario() throws IOException {
        if (stageInventarioAberto != null && stageInventarioAberto.isShowing()) {
            stageInventarioAberto.toFront();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("inventario.fxml"));
        Parent root = loader.load();

        stageInventarioAberto = new Stage();
        stageInventarioAberto.setTitle("Inventário - " + GameController.personagemAtual);
        stageInventarioAberto.setScene(new Scene(root, 1024, 640));

        if (lojaPane != null && lojaPane.getScene() != null) {
            stageInventarioAberto.initOwner(lojaPane.getScene().getWindow());
        }

        stageInventarioAberto.show();
    }

    @FXML
    private void voltarParaGuardaRoupa() throws IOException {
        if (stageInventarioAberto != null && stageInventarioAberto.isShowing()) {
            stageInventarioAberto.close();
        }
        App.setRoot("game");
    }
}