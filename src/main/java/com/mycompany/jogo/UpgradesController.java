package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.database.DatabaseConnection;
import com.mycompany.jogo.model.Jogador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UpgradesController {

    @FXML private Label lblSaldoUpgrades;
    @FXML private Label lblNivelPatrocinio;
    @FXML private Label lblNivelCarisma;
    @FXML private Button btnUpgradePatrocinio;
    @FXML private Button btnUpgradeCarisma;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private Jogador jogadorLogado;
    private int nivelPatrocinio = 1;
    private int nivelCarisma = 1;

    @FXML
    public void initialize() {
        jogadorLogado = jogadorDAO.buscarPorNome(GameController.personagemAtual);
        carregarUpgradesDoBanco();
        atualizarInterface();
    }

    private void carregarUpgradesDoBanco() {
        if (jogadorLogado == null) return;
        String sql = "SELECT tipo_upgrade, nivel FROM upgrades WHERE jogador_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jogadorLogado.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipo_upgrade");
                int nivel = rs.getInt("nivel");
                if ("PATROCINIO".equalsIgnoreCase(tipo)) nivelPatrocinio = nivel;
                if ("CARISMA".equalsIgnoreCase(tipo)) nivelCarisma = nivel;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao carregar upgrades: " + e.getMessage());
        }
    }

    private void atualizarInterface() {
        if (jogadorLogado != null) {
            lblSaldoUpgrades.setText("Saldo Atual: " + jogadorLogado.getMoedas() + " Moedas");
        }
        int custoPatrocinio = nivelPatrocinio * 300;
        int custoCarisma = nivelCarisma * 300;

        lblNivelPatrocinio.setText("Patrocínio VIP (Nível " + nivelPatrocinio + ")");
        btnUpgradePatrocinio.setText("EVOLUIR (" + custoPatrocinio + " Moedas)");

        lblNivelCarisma.setText("Carisma de Passarela (Nível " + nivelCarisma + ")");
        btnUpgradeCarisma.setText("EVOLUIR (" + custoCarisma + " Moedas)");
    }

    @FXML
    private void evoluirPatrocinio() {
        int custo = nivelPatrocinio * 300;
        if (processarCompraUpgrade("PATROCINIO", nivelPatrocinio + 1, custo)) {
            nivelPatrocinio++;
            atualizarInterface();
        }
    }

    @FXML
    private void evoluirCarisma() {
        int custo = nivelCarisma * 300;
        if (processarCompraUpgrade("CARISMA", nivelCarisma + 1, custo)) {
            nivelCarisma++;
            atualizarInterface();
        }
    }

    private boolean processarCompraUpgrade(String tipo, int novoNivel, int custo) {
        if (jogadorLogado == null) return false;
        if (jogadorLogado.getMoedas() < custo) {
            mostrarAlerta(Alert.AlertType.WARNING, "Moedas Insuficientes", "Você precisa de " + custo + " moedas para este upgrade.");
            return false;
        }

        String sqlDelete = "DELETE FROM upgrades WHERE jogador_id = ? AND tipo_upgrade = ?";
        String sqlInsert = "INSERT INTO upgrades (jogador_id, tipo_upgrade, nivel) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement del = conn.prepareStatement(sqlDelete)) {
                del.setInt(1, jogadorLogado.getId());
                del.setString(2, tipo);
                del.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement(sqlInsert)) {
                ins.setInt(1, jogadorLogado.getId());
                ins.setString(2, tipo);
                ins.setInt(3, novoNivel);
                ins.executeUpdate();
            }

            int novoSaldo = jogadorLogado.getMoedas() - custo;
            jogadorDAO.atualizarMoedas(jogadorLogado.getId(), novoSaldo);
            jogadorLogado.setMoedas(novoSaldo);

            mostrarAlerta(Alert.AlertType.INFORMATION, "Upgrade Evoluído!", tipo + " subiu para o Nível " + novoNivel + "!");
            return true;
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Erro no Banco", "Erro ao salvar upgrade: " + e.getMessage());
            return false;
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