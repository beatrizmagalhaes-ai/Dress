package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.model.Jogador;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RankingController {

    @FXML private Label lblNome1;
    @FXML private Label lblPontos1;
    @FXML private Label lblNome2;
    @FXML private Label lblPontos2;
    @FXML private Label lblNome3;
    @FXML private Label lblPontos3;
    @FXML private Label lblQuartoLugar;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private List<Jogador> rankingAtual;

    @FXML
    private void initialize() {
        rankingAtual = jogadorDAO.obterRankingPorMoedas();
        atualizarPodioNaTela();
    }

    private void atualizarPodioNaTela() {
        if (rankingAtual == null || rankingAtual.isEmpty()) return;

        if (rankingAtual.size() >= 1) {
            Jogador j1 = rankingAtual.get(0);
            lblNome1.setText(j1.getNome());
            lblPontos1.setText(j1.getPontosEstilo() + " pts | " + j1.getMoedas() + " moedas");
        }
        if (rankingAtual.size() >= 2) {
            Jogador j2 = rankingAtual.get(1);
            lblNome2.setText(j2.getNome());
            lblPontos2.setText(j2.getPontosEstilo() + " pts | " + j2.getMoedas() + " moedas");
        }
        if (rankingAtual.size() >= 3) {
            Jogador j3 = rankingAtual.get(2);
            lblNome3.setText(j3.getNome());
            lblPontos3.setText(j3.getPontosEstilo() + " pts | " + j3.getMoedas() + " moedas");
        }
        if (rankingAtual.size() >= 4) {
            Jogador j4 = rankingAtual.get(3);
            lblQuartoLugar.setText("4º Lugar: " + j4.getNome() + " (" + j4.getPontosEstilo() + " pts | " + j4.getMoedas() + " moedas)");
        }
    }

    @FXML
    private void voltarParaMenu() throws IOException {
        App.setRoot("primary");
    }

    @FXML
    private void exportarRankingCSV(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Ranking em CSV");
        fileChooser.setInitialFileName("ranking_mbm_dress.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo CSV (*.csv)", "*.csv"));

        Window janela = ((Node) event.getSource()).getScene().getWindow();
        File arquivo = fileChooser.showSaveDialog(janela);

        if (arquivo != null) {
            boolean exportou = jogadorDAO.exportarRankingParaCSV(arquivo.getAbsolutePath());
            if (exportou) {
                mostrarAlerta("Exportação Concluída", "Ranking exportado em CSV com sucesso para:\n" + arquivo.getAbsolutePath());
            } else {
                mostrarAlerta("Erro na Exportação", "Não foi possível salvar o arquivo CSV.");
            }
        }
    }

    @FXML
    private void exportarRankingTXT(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Ranking em TXT");
        fileChooser.setInitialFileName("ranking_mbm_dress.txt");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo de Texto (*.txt)", "*.txt"));

        Window janela = ((Node) event.getSource()).getScene().getWindow();
        File arquivo = fileChooser.showSaveDialog(janela);

        if (arquivo != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo))) {
                String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
                writer.write("==================================================\n");
                writer.write("        RELATÓRIO DE RANKING - MBM DRESS          \n");
                writer.write("        Gerado em: " + dataHora + "\n");
                writer.write("==================================================\n\n");

                for (int i = 0; i < rankingAtual.size(); i++) {
                    Jogador j = rankingAtual.get(i);
                    writer.write(String.format("%dº LUGAR - %-10s | Pontos de Estilo: %4d | Moedas: %5d\n",
                            (i + 1), j.getNome(), j.getPontosEstilo(), j.getMoedas()));
                }

                writer.write("\n==================================================\n");
                mostrarAlerta("Exportação Concluída", "Relatório TXT formatado salvo com sucesso em:\n" + arquivo.getAbsolutePath());
            } catch (IOException e) {
                mostrarAlerta("Erro na Exportação", "Não foi possível gerar o arquivo TXT: " + e.getMessage());
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}