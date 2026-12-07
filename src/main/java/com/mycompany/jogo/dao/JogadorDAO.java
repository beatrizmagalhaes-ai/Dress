package com.mycompany.jogo.dao;

import com.mycompany.jogo.database.DatabaseConnection;
import com.mycompany.jogo.model.Jogador;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JogadorDAO {

    // Fallback em memória caso o PostgreSQL esteja offline ou ainda sem os registros
    private static final Map<String, Jogador> cacheJogadores = new HashMap<>();

    static {
        String[] nomes = {"MARIANA", "MAYARA", "BEATRIZ", "MARCO"};
        for (int i = 0; i < nomes.length; i++) {
            cacheJogadores.put(nomes[i], new Jogador(i + 1, nomes[i], 1000, 0, new Timestamp(System.currentTimeMillis())));
        }
    }

    public Jogador buscarPorNome(String nome) {
        if (nome == null) return null;
        String chave = nome.toUpperCase();
        String sql = "SELECT id, nome, moedas, pontos_estilo, data_cadastro FROM jogador WHERE UPPER(nome) = UPPER(?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, chave);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Jogador j = new Jogador(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("moedas"),
                        rs.getInt("pontos_estilo"),
                        rs.getTimestamp("data_cadastro")
                    );
                    cacheJogadores.put(chave, j);
                    return j;
                }
            }

            // Se conectou no banco mas a tabela estava vazia, insere os 4 personagens
            garantirPersonagensNoBanco(conn);
            try (ResultSet rs2 = stmt.executeQuery()) {
                if (rs2.next()) {
                    Jogador j = new Jogador(
                        rs2.getInt("id"),
                        rs2.getString("nome"),
                        rs2.getInt("moedas"),
                        rs2.getInt("pontos_estilo"),
                        rs2.getTimestamp("data_cadastro")
                    );
                    cacheJogadores.put(chave, j);
                    return j;
                }
            }
        } catch (SQLException e) {
            System.err.println("Aviso PostgreSQL (usando saldo local): " + e.getMessage());
        }

        return cacheJogadores.get(chave);
    }

    private void garantirPersonagensNoBanco(Connection conn) {
        String sqlInsert = "INSERT INTO jogador (nome, moedas, pontos_estilo) VALUES (?, 1000, 0) ON CONFLICT (nome) DO NOTHING";
        String[] nomes = {"MARIANA", "MAYARA", "BEATRIZ", "MARCO"};
        try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
            for (String n : nomes) {
                stmt.setString(1, n);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Aviso ao popular jogadores iniciais: " + e.getMessage());
        }
    }

    public boolean atualizarMoedas(int jogadorId, int novasMoedas) {
        for (Jogador j : cacheJogadores.values()) {
            if (j.getId() == jogadorId) {
                j.setMoedas(novasMoedas);
            }
        }

        String sql = "UPDATE jogador SET moedas = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, novasMoedas);
            stmt.setInt(2, jogadorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar moedas no banco: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizarRecompensaDesfile(int jogadorId, String nomeJogador, int novasMoedas, int novosPontosEstilo, int pontosGanhos, int moedasGanhas) {
        if (nomeJogador != null && cacheJogadores.containsKey(nomeJogador.toUpperCase())) {
            Jogador cached = cacheJogadores.get(nomeJogador.toUpperCase());
            cached.setMoedas(novasMoedas);
            cached.setPontosEstilo(novosPontosEstilo);
        }

        String sqlJogador = "UPDATE jogador SET moedas = ?, pontos_estilo = ? WHERE UPPER(nome) = UPPER(?)";
        String sqlPartida = "INSERT INTO partida (jogador_id, pontuacao_final, moedas_ganhas) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement stmtJ = conn.prepareStatement(sqlJogador)) {
                stmtJ.setInt(1, novasMoedas);
                stmtJ.setInt(2, novosPontosEstilo);
                stmtJ.setString(3, nomeJogador);
                stmtJ.executeUpdate();
            }
            try (PreparedStatement stmtP = conn.prepareStatement(sqlPartida)) {
                stmtP.setInt(1, jogadorId);
                stmtP.setInt(2, pontosGanhos);
                stmtP.setInt(3, moedasGanhas);
                stmtP.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao salvar recompensa do desfile no banco: " + e.getMessage());
            return false;
        }
    }

    public List<Jogador> obterRankingPorPontos() {
        List<Jogador> lista = new ArrayList<>();
        String sql = "SELECT id, nome, moedas, pontos_estilo, data_cadastro FROM jogador ORDER BY pontos_estilo DESC, moedas DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Jogador(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getInt("moedas"),
                    rs.getInt("pontos_estilo"),
                    rs.getTimestamp("data_cadastro")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar ranking no banco: " + e.getMessage());
        }

        if (lista.isEmpty()) {
            lista.addAll(cacheJogadores.values());
            lista.sort((a, b) -> {
                int cmp = Integer.compare(b.getPontosEstilo(), a.getPontosEstilo());
                return (cmp != 0) ? cmp : Integer.compare(b.getMoedas(), a.getMoedas());
            });
        }
        return lista;
    }

    public List<Jogador> obterRankingPorMoedas() {
        return obterRankingPorPontos();
    }

    public boolean exportarRankingParaCSV(String caminhoArquivo) {
        List<Jogador> ranking = obterRankingPorPontos();
        try (PrintWriter writer = new PrintWriter(new FileWriter(caminhoArquivo))) {
            writer.println("Posicao,Nome,Moedas,PontosEstilo");
            int pos = 1;
            for (Jogador j : ranking) {
                writer.println(pos + "," + j.getNome() + "," + j.getMoedas() + "," + j.getPontosEstilo());
                pos++;
            }
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao gerar arquivo CSV do ranking: " + e.getMessage());
            return false;
        }
    }
}