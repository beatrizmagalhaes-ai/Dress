package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.model.Jogador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class LojaController {

    @FXML private Label lblMoedasLoja;
    @FXML private Label lblFeedback;

    @FXML private Button btnAbaVestidos;
    @FXML private Button btnAbaBlusas;
    @FXML private Button btnAbaCalcas;
    @FXML private Button btnAbaAcessorios;
    @FXML private Button btnAbaSapatos;

    @FXML private VBox card1;
    @FXML private VBox card2;
    @FXML private VBox card3;

    @FXML private Label lblNome1;
    @FXML private Label lblNome2;
    @FXML private Label lblNome3;

    @FXML private ImageView imgItem1;
    @FXML private ImageView imgItem2;
    @FXML private ImageView imgItem3;

    @FXML private Label lblPontos1;
    @FXML private Label lblPontos2;
    @FXML private Label lblPontos3;

    @FXML private Button btnComprar1;
    @FXML private Button btnComprar2;
    @FXML private Button btnComprar3;

    private JogadorDAO jogadorDAO;
    private Jogador jogadorLogado;
    private List<Roupa> itensVitrine;

    @FXML
    public void initialize() {
        try {
            jogadorDAO = new JogadorDAO();
        } catch (Exception e) {
            System.err.println("Aviso DAO na loja: " + e.getMessage());
        }
        configurarNomesAbas();
        atualizarMoedas();
        mostrarVestidos();
    }

    private void configurarNomesAbas() {
        if ("MARCO".equalsIgnoreCase(GameController.personagemAtual)) {
            btnAbaVestidos.setText("CONJUNTOS");
            btnAbaBlusas.setText("CAMISAS");
            btnAbaCalcas.setText("CALÇAS");
            btnAbaAcessorios.setText("ACESSÓRIOS");
            btnAbaSapatos.setText("TÊNIS");
        } else {
            btnAbaVestidos.setText("VESTIDOS");
            btnAbaBlusas.setText("BLUSAS");
            btnAbaCalcas.setText("CALÇAS");
            btnAbaAcessorios.setText("ACESSÓRIOS");
            btnAbaSapatos.setText("SAPATOS");
        }
    }

    private void atualizarMoedas() {
        try {
            if (jogadorDAO != null) {
                jogadorLogado = jogadorDAO.buscarPorNome(GameController.personagemAtual);
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar moedas: " + e.getMessage());
        }
        int moedas = (jogadorLogado != null) ? jogadorLogado.getMoedas() : 0;
        lblMoedasLoja.setText("🪙 " + moedas);
    }

    @FXML
    private void mostrarVestidos() {
        carregarVitrine("MARCO".equalsIgnoreCase(GameController.personagemAtual) ? "CONJUNTO_M" : "VESTIDO");
    }

    @FXML
    private void mostrarBlusas() {
        carregarVitrine("MARCO".equalsIgnoreCase(GameController.personagemAtual) ? "CAMISA_M" : "BLUSA");
    }

    @FXML
    private void mostrarCalcas() {
        carregarVitrine("MARCO".equalsIgnoreCase(GameController.personagemAtual) ? "CALCA_M" : "CALCA");
    }

    @FXML
    private void mostrarAcessorios() {
        carregarVitrine("MARCO".equalsIgnoreCase(GameController.personagemAtual) ? "ACESSORIO_M" : "ACESSORIO");
    }

    @FXML
    private void mostrarSapatos() {
        carregarVitrine("MARCO".equalsIgnoreCase(GameController.personagemAtual) ? "SAPATO_M" : "SAPATO");
    }

    private void carregarVitrine(String categoria) {
        itensVitrine = BancoDeRoupas.getRoupasLojaPorCategoria(categoria);

        VBox[] cards = {card1, card2, card3};
        Label[] nomes = {lblNome1, lblNome2, lblNome3};
        ImageView[] imgs = {imgItem1, imgItem2, imgItem3};
        Label[] pontos = {lblPontos1, lblPontos2, lblPontos3};
        Button[] botoes = {btnComprar1, btnComprar2, btnComprar3};

        for (int i = 0; i < 3; i++) {
            if (itensVitrine != null && i < itensVitrine.size()) {
                Roupa r = itensVitrine.get(i);
                cards[i].setVisible(true);
                nomes[i].setText(r.getNome());
                pontos[i].setText("⭐ +" + r.getPontos() + " Estilo");

                try {
                    InputStream is = getClass().getResourceAsStream(r.getCaminhoIcone());
                    imgs[i].setImage(is != null ? new Image(is) : null);
                } catch (Exception e) {
                    imgs[i].setImage(null);
                }

                if (r.isComprada()) {
                    botoes[i].setText("NO GUARDA-ROUPA ✓");
                    botoes[i].setDisable(true);
                    botoes[i].setStyle("-fx-background-color: #2E8B57; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 25;");
                } else {
                    botoes[i].setText("COMPRAR (" + r.getPreco() + ")");
                    botoes[i].setDisable(false);
                    botoes[i].setStyle("-fx-background-color: #FF1493; -fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-cursor: hand;");
                }
            } else {
                cards[i].setVisible(false);
            }
        }
    }

    @FXML private void comprarItem1() { comprarItem(0); }
    @FXML private void comprarItem2() { comprarItem(1); }
    @FXML private void comprarItem3() { comprarItem(2); }

    private void comprarItem(int indice) {
        if (itensVitrine == null || indice >= itensVitrine.size()) return;
        Roupa item = itensVitrine.get(indice);

        if (item.isComprada()) return;

        int saldoAtual = (jogadorLogado != null) ? jogadorLogado.getMoedas() : 0;
        if (saldoAtual < item.getPreco()) {
            lblFeedback.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #B22222;");
            lblFeedback.setText("❌ Moedas insuficientes! Você precisa de " + item.getPreco() + " moedas.");
            return;
        }

        int novoSaldo = saldoAtual - item.getPreco();
        if (jogadorLogado != null && jogadorDAO != null) {
            jogadorLogado.setMoedas(novoSaldo);
            jogadorDAO.atualizarMoedas(jogadorLogado.getId(), novoSaldo);
        }

        item.setComprada(true);
        atualizarMoedas();
        carregarVitrine(item.getCategoria());

        lblFeedback.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #006400;");
        lblFeedback.setText("🎉 Parabéns! '" + item.getNome() + "' foi adicionada ao seu guarda-roupa!");
    }

    @FXML
    private void voltarParaGuardaRoupa() throws IOException {
        App.setRoot("game");
    }
}