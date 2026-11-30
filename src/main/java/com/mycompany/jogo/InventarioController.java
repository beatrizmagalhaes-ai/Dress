package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.database.DatabaseConnection;
import com.mycompany.jogo.model.Jogador;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InventarioController {

    @FXML private Label lblTituloInventario;
    @FXML private ListView<String> listaInventario;

    private JogadorDAO jogadorDAO = new JogadorDAO();

    @FXML
    public void initialize() {
        Jogador jogador = jogadorDAO.buscarPorNome(GameController.personagemAtual);
        if (jogador == null) return;

        lblTituloInventario.setText("INVENTÁRIO DE " + jogador.getNome());
        listaInventario.getItems().clear();

        String sql = "SELECT i.nome, i.tipo, i.preco " +
                     "FROM inventario inv " +
                     "JOIN item i ON inv.item_id = i.id " +
                     "WHERE inv.jogador_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jogador.getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String nome = rs.getString("nome");
                String tipo = rs.getString("tipo");
                int preco = rs.getInt("preco");
                listaInventario.getItems().add("• " + nome + " (" + tipo + ") - Valor: " + preco + " moedas");
            }

            if (listaInventario.getItems().isEmpty()) {
                listaInventario.getItems().add("Nenhum item comprado ainda. Visite a Loja!");
            }
        } catch (SQLException e) {
            listaInventario.getItems().add("Erro ao carregar inventário: " + e.getMessage());
        }
    }

    @FXML
    private void fecharJanela(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}