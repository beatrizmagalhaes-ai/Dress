package com.mycompany.jogo.dao;

import com.mycompany.jogo.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class UpgradeDAO {

    public UpgradeDAO() {
        criarTabelaSeNaoExistir();
    }

    private void criarTabelaSeNaoExistir() {
        String sql = "CREATE TABLE IF NOT EXISTS upgrades (" +
                     "id SERIAL PRIMARY KEY, " +
                     "personagem VARCHAR(50) NOT NULL, " +
                     "tipo_upgrade VARCHAR(50) NOT NULL, " +
                     "nivel INT NOT NULL DEFAULT 0, " +
                     "UNIQUE(personagem, tipo_upgrade)" +
                     ")";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erro ao verificar tabela upgrades: " + e.getMessage());
        }
    }

    public Map<String, Integer> buscarNiveisPorPersonagem(String personagem) {
        Map<String, Integer> niveis = new HashMap<>();
        niveis.put("CARISMA", 0);
        niveis.put("PATROCINIO", 0);
        niveis.put("ESTILO", 0);

        String sql = "SELECT tipo_upgrade, nivel FROM upgrades WHERE UPPER(personagem) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, personagem);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    niveis.put(rs.getString("tipo_upgrade").toUpperCase(), rs.getInt("nivel"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar upgrades: " + e.getMessage());
        }
        return niveis;
    }

    public boolean salvarNivelUpgrade(String personagem, String tipoUpgrade, int novoNivel) {
        String sql = "INSERT INTO upgrades (personagem, tipo_upgrade, nivel) " +
                     "VALUES (?, ?, ?) " +
                     "ON CONFLICT (personagem, tipo_upgrade) " +
                     "DO UPDATE SET nivel = EXCLUDED.nivel";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, personagem.toUpperCase());
            stmt.setString(2, tipoUpgrade.toUpperCase());
            stmt.setInt(3, novoNivel);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao salvar upgrade: " + e.getMessage());
            return false;
        }
    }
}