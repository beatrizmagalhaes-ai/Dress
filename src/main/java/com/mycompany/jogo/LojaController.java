package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.database.DatabaseConnection;
import com.mycompany.jogo.model.Jogador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LojaController {

    @FXML private Label lblSaldo;
    @FXML private ListView<String> listaItensLoja;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private Jogador jogadorLogado;
    private List<Integer> idsItens = new ArrayList<>();
    private List<Integer> precosItens = new ArrayList<>();
    private List<String> nomesItens = new ArrayList<>();

    @FXML
    public void initialize() {
        jogadorLogado = jogadorDAO.buscarPorNome(GameController.personagemAtual);
        atualizarSaldoTela();
        carregarItensDoBanco();
    }

    private void atualizarSaldoTela() {
        if (jogadorLogado != null) {
            lblSaldo.setText("Personagem: " + jogadorLogado.getNome() + "  |  Saldo: " + jogadorLogado.getMoedas() + " Moedas");
        }
    }

    private void carregarItensDoBanco() {
        listaItensLoja.getItems().clear();
        idsItens.clear();
        precosItens.clear();
        nomesItens.clear();

        String sql = "SELECT id, nome, tipo, preco FROM item ORDER BY preco ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String tipo = rs.getString("tipo");
                int preco = rs.getInt("preco");

                idsItens.add(id);
                nomesItens.add(nome);
                precosItens.add(preco);
                listaItensLoja.getItems().add(String.format("%s  [%s]  —  Preço: %d moedas", nome, tipo, preco));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao carregar itens da loja: " + e.getMessage());
        }
    }

    private boolean jogadorJaPossuiItem(int jogadorId, int itemId) {
        String sql = "SELECT 1 FROM inventario WHERE jogador_id = ? AND item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jogadorId);
            stmt.setInt(2, itemId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Erro ao verificar inventário: " + e.getMessage());
            return false;
        }
    }

    @FXML
    private void comprarItemSelecionado() {
        int indice = listaItensLoja.getSelectionModel().getSelectedIndex();
        if (indice < 0 || jogadorLogado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecione um item na lista antes de comprar!");
            return;
        }

        // Recarrega saldo atualizado do banco antes de validar
        jogadorLogado = jogadorDAO.buscarPorNome(GameController.personagemAtual);

        int itemId = idsItens.get(indice);
        int preco = precosItens.get(indice);
        String nomeItem = nomesItens.get(indice);

        if (jogadorJaPossuiItem(jogadorLogado.getId(), itemId)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Item Já Adquirido", "Você já possui " + nomeItem + " no seu inventário!");
            return;
        }

        if (jogadorLogado.getMoedas() < preco) {
            mostrarAlerta(Alert.AlertType.ERROR, "Saldo Insuficiente",
                    "Você tem " + jogadorLogado.getMoedas() + " moedas, mas " + nomeItem + " custa " + preco + " moedas.\nVença mais desfiles para ganhar dinheiro!");
            return;
        }

        String sqlInserirInventario = "INSERT INTO inventario (jogador_id, item_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlInserirInventario)) {

            stmt.setInt(1, jogadorLogado.getId());
            stmt.setInt(2, itemId);
            stmt.executeUpdate();

            int novoSaldo = jogadorLogado.getMoedas() - preco;
            jogadorDAO.atualizarMoedas(jogadorLogado.getId(), novoSaldo);
            jogadorLogado.setMoedas(novoSaldo);
            atualizarSaldoTela();

            mostrarAlerta(Alert.AlertType.INFORMATION, "Compra Realizada!",
                    "Você adquiriu: " + nomeItem + " (-" + preco + " moedas)!\nSaldo restante: " + novoSaldo + " moedas.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro no Banco", "Não foi possível registrar a compra: " + e.getMessage());
        }
    }

    @FXML
    private void voltarParaCamarim() throws IOException {
        App.setRoot("game");
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}