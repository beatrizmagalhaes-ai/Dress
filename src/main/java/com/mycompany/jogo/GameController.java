package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.database.DatabaseConnection;
import com.mycompany.jogo.model.Jogador;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;

public class GameController {

    public static String personagemAtual = "MAYARA";
    public static String fundoAtual = "fundoMayara.png";
    public static String imagemBonecoAtual = "mayaraBase.png";

    @FXML private AnchorPane gamePane;
    @FXML private Label lblMoedas;
    @FXML private Label lblDesafioAtual;
    @FXML private ImageView imgPersonagem;
    @FXML private ImageView imgRoupaEquipada;
    @FXML private GridPane gridItens;

    // Ícones dos 6 slots do guarda-roupa
    @FXML private ImageView imgSlot1;
    @FXML private ImageView imgSlot2;
    @FXML private ImageView imgSlot3;
    @FXML private ImageView imgSlot4;
    @FXML private ImageView imgSlot5;
    @FXML private ImageView imgSlot6;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private Jogador jogadorLogado;
    private List<Roupa> roupasAtuais;

    // Controle da Batalha / Desfile (Bloco 3)
    private Roupa roupaAtualEquipada;
    private int rodadaAtual = 1;
    private String temaAtual = "GALA";

    @FXML
    public void initialize() {
        // 1. Aplica o fundo
        if (fundoAtual != null && !fundoAtual.isEmpty()) {
            try {
                String imagePath = getClass().getResource(fundoAtual).toExternalForm();
                gamePane.setStyle("-fx-background-image: url('" + imagePath + "'); " +
                                  "-fx-background-size: 100% 100%; " +
                                  "-fx-background-position: center; " +
                                  "-fx-background-repeat: no-repeat;");
            } catch (Exception e) {
                System.err.println("Erro ao carregar fundo: " + fundoAtual);
            }
        }

        // 2. Carrega a imagem do boneco base
        if (imagemBonecoAtual != null && !imagemBonecoAtual.isEmpty()) {
            try {
                Image boneco = new Image(getClass().getResourceAsStream(imagemBonecoAtual));
                imgPersonagem.setImage(boneco);
                imgPersonagem.setPreserveRatio(true);
            } catch (Exception e) {
                System.err.println("Erro ao carregar boneco: " + imagemBonecoAtual);
            }
        }

        // 3. Centraliza os slots e posiciona a boneca no pedestal
        configurarSlots();
        ajustarPosicoes();

        // 4. Atualiza dados do banco
        atualizarDadosJogador();

        // 5. Carrega categoria inicial e atualiza o banner da rodada
        mostrarVestidos();
        atualizarBannerDesafio();
    }

    private void configurarSlots() {
        if (gridItens != null) {
            gridItens.toFront();
        }

        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (ImageView slot : slots) {
            if (slot != null) {
                slot.setPreserveRatio(true);
                GridPane.setHalignment(slot, HPos.CENTER);
                GridPane.setValignment(slot, VPos.CENTER);
            }
        }
    }

    private void ajustarPosicoes() {
        if (imgPersonagem != null) {
            imgPersonagem.setFitWidth(280);
            imgPersonagem.setFitHeight(520);
            imgPersonagem.setPreserveRatio(true);
            imgPersonagem.setTranslateX(12);
            imgPersonagem.setTranslateY(55);
        }

        if (imgRoupaEquipada != null && imgPersonagem != null) {
            imgRoupaEquipada.setFitWidth(imgPersonagem.getFitWidth());
            imgRoupaEquipada.setFitHeight(imgPersonagem.getFitHeight());
            imgRoupaEquipada.setPreserveRatio(true);
            imgRoupaEquipada.setTranslateX(imgPersonagem.getTranslateX());
            imgRoupaEquipada.setTranslateY(imgPersonagem.getTranslateY());
            imgRoupaEquipada.toFront();
        }

        if (gridItens != null) {
            gridItens.setTranslateX(14);
            gridItens.setTranslateY(4);
            gridItens.setHgap(18);
            gridItens.setVgap(18);
        }

        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (ImageView slot : slots) {
            if (slot != null) {
                slot.setFitWidth(135);
                slot.setFitHeight(145);
                slot.setPreserveRatio(true);
            }
        }
    }

    private void atualizarDadosJogador() {
        jogadorLogado = jogadorDAO.buscarPorNome(personagemAtual);
        if (jogadorLogado != null) {
            lblMoedas.setText(String.valueOf(jogadorLogado.getMoedas()));
        } else {
            lblMoedas.setText("0");
        }
    }

    // --- FILTROS DE CATEGORIA ---

    @FXML private void mostrarVestidos() { carregarCategoria("VESTIDO"); }
    @FXML private void mostrarBlusas() { carregarCategoria("BLUSA"); }
    @FXML private void mostrarCalcas() { carregarCategoria("CALCA"); }
    @FXML private void mostrarAcessorios() { carregarCategoria("ACESSORIO"); }
    @FXML private void mostrarSapatos() { carregarCategoria("SAPATO"); }

    private void carregarCategoria(String categoria) {
        roupasAtuais = BancoDeRoupas.getRoupasPorCategoria(categoria);
        limparSlots();

        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (int i = 0; i < roupasAtuais.size() && i < 6; i++) {
            carregarImagem(slots[i], roupasAtuais.get(i).getCaminhoIcone());
        }
    }

    // --- TELAS DO BLOCO 2 (LOJA, UPGRADES E INVENTÁRIO EM NOVO STAGE) ---

    @FXML
    private void sairOuAbrirLoja() throws IOException {
        App.setRoot("loja");
    }

    @FXML
    private void abrirUpgrades() throws IOException {
        App.setRoot("upgrades");
    }

    @FXML
    private void abrirInventario() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("inventario.fxml"));
            Parent root = loader.load();
            Stage stageInventario = new Stage();
            stageInventario.setTitle("MBM Dress - Inventário de " + personagemAtual);
            stageInventario.setScene(new Scene(root));
            stageInventario.setResizable(false);
            stageInventario.show();
        } catch (IOException e) {
            System.err.println("Erro ao abrir janela de inventário: " + e.getMessage());
        }
    }

    // --- CLIQUE NAS CAIXINHAS DO GUARDA-ROUPA ---

    @FXML private void equiparSlot1() { vestirRoupa(0); }
    @FXML private void equiparSlot2() { vestirRoupa(1); }
    @FXML private void equiparSlot3() { vestirRoupa(2); }
    @FXML private void equiparSlot4() { vestirRoupa(3); }
    @FXML private void equiparSlot5() { vestirRoupa(4); }
    @FXML private void equiparSlot6() { vestirRoupa(5); }

    private void vestirRoupa(int indice) {
        if (roupasAtuais != null && indice < roupasAtuais.size()) {
            Roupa roupaSelecionada = roupasAtuais.get(indice);
            this.roupaAtualEquipada = roupaSelecionada;
            carregarImagem(imgRoupaEquipada, roupaSelecionada.getCaminhoVestida());
            if (imgRoupaEquipada != null) {
                imgRoupaEquipada.setPreserveRatio(true);
                imgRoupaEquipada.toFront();
            }
        }
    }

    private void limparSlots() {
        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (ImageView slot : slots) {
            if (slot != null) {
                slot.setImage(null);
            }
        }
    }

    private void carregarImagem(ImageView container, String caminho) {
        if (container == null || caminho == null || caminho.isEmpty()) return;
        try {
            InputStream is = getClass().getResourceAsStream(caminho);
            if (is != null) {
                container.setImage(new Image(is));
            } else {
                System.err.println("ERRO: Ficheiro de imagem não encontrado: " + caminho);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- SISTEMA DE BATALHA / DESFILE + BOSS FINAL (BLOCO 3) ---

    private void atualizarBannerDesafio() {
        if (lblDesafioAtual == null) return;
        int meta = 25 + (rodadaAtual * 25);
        String tituloRodada = (rodadaAtual == 4) ? "RODADA FINAL (BOSS)" : ("RODADA " + rodadaAtual + "/4");
        lblDesafioAtual.setText(tituloRodada + "  |  TEMA: " + temaAtual + "  |  META: " + meta + " PTS");
    }

    private int buscarNivelUpgrade(String tipoUpgrade) {
        if (jogadorLogado == null) return 1;
        String sql = "SELECT nivel FROM upgrades WHERE jogador_id = ? AND tipo_upgrade = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jogadorLogado.getId());
            stmt.setString(2, tipoUpgrade);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("nivel");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao consultar upgrade: " + e.getMessage());
        }
        return 1;
    }

    private void registrarPartidaNoBanco(int pontuacaoFinal, int moedasGanhas) {
        if (jogadorLogado == null) return;
        String sqlPartida = "INSERT INTO partida (jogador_id, pontuacao_final, moedas_ganhas) VALUES (?, ?, ?)";
        String sqlJogador = "UPDATE jogador SET moedas = ?, pontos_estilo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psPartida = conn.prepareStatement(sqlPartida)) {
                psPartida.setInt(1, jogadorLogado.getId());
                psPartida.setInt(2, pontuacaoFinal);
                psPartida.setInt(3, moedasGanhas);
                psPartida.executeUpdate();
            }
            try (PreparedStatement psJogador = conn.prepareStatement(sqlJogador)) {
                psJogador.setInt(1, jogadorLogado.getMoedas());
                psJogador.setInt(2, jogadorLogado.getPontosEstilo());
                psJogador.setInt(3, jogadorLogado.getId());
                psJogador.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao registrar partida no banco: " + e.getMessage());
        }
    }

    @FXML
    private void salvarLook() {
        if (jogadorLogado == null) return;

        if (roupaAtualEquipada == null) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Look Incompleto");
            aviso.setHeaderText(null);
            aviso.setContentText("Vista uma peça de roupa antes de entrar na passarela!");
            aviso.showAndWait();
            return;
        }

        // 1. Define o rival da rodada ou o Boss Final na rodada 4
        String[] personagens = {"MARIANA", "MAYARA", "BEATRIZ", "MARCO"};
        String rival = "ESTILISTA SUPREMA (BOSS)";
        if (rodadaAtual < 4) {
            for (String p : personagens) {
                if (!p.equalsIgnoreCase(personagemAtual)) {
                    rival = p;
                    break;
                }
            }
        }

        // 2. Calcula pontuação considerando peça, tema e upgrades permanentes do jogador
        int nivelCarisma = buscarNivelUpgrade("CARISMA");
        int nivelPatrocinio = buscarNivelUpgrade("PATROCINIO");

        int pontosBase = roupaAtualEquipada.getPontosEstilo();
        boolean acertouTema = roupaAtualEquipada.getTema().equalsIgnoreCase(temaAtual);
        int bonusTema = acertouTema ? 30 : 0;
        int bonusCarisma = (nivelCarisma - 1) * 15;

        int notaJogador = pontosBase + bonusTema + bonusCarisma;
        int metaRival = 25 + (rodadaAtual * 25); // R1: 50 | R2: 75 | R3: 100 | Boss: 125

        boolean venceu = notaJogador >= metaRival;
        int bonusPatrocinio = (nivelPatrocinio - 1) * 50;
        int moedasGanhas = venceu ? ((100 * rodadaAtual) + bonusPatrocinio) : 25;
        int pontosGanhos = venceu ? notaJogador : (notaJogador / 2);

        // 3. Atualiza jogador e grava histórico na tabela 'partida' (PostgreSQL)
        int novoSaldo = jogadorLogado.getMoedas() + moedasGanhas;
        int novosPontos = jogadorLogado.getPontosEstilo() + pontosGanhos;
        jogadorLogado.setMoedas(novoSaldo);
        jogadorLogado.setPontosEstilo(novosPontos);
        lblMoedas.setText(String.valueOf(novoSaldo));
        registrarPartidaNoBanco(pontosGanhos, moedasGanhas);

        // 4. Sorteia o próximo tema e exibe o resultado da batalha
        String[] temas = {"GALA", "CASUAL", "FESTA", "URBANO"};
        String proximoTema = temas[new Random().nextInt(temas.length)];

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if (venceu) {
            if (rodadaAtual == 4) {
                alert.setTitle("CAMPEÃ SUPREMA DO MBM DRESS!");
                alert.setHeaderText("PARABÉNS! Você derrotou o BOSS FINAL (" + rival + ")!");
                alert.setContentText(
                    "Sua Nota Final: " + notaJogador + " pts  |  Nota do Boss: " + metaRival + " pts\n" +
                    "Recompensa Máxima: +" + moedasGanhas + " moedas!\n\n" +
                    "Você completou toda a temporada! Uma nova Run começará na Rodada 1."
                );
                rodadaAtual = 1;
            } else {
                alert.setTitle("VITÓRIA NA PASSARELA! (Rodada " + rodadaAtual + "/4)");
                alert.setHeaderText(personagemAtual + " venceu " + rival + "!");
                alert.setContentText(
                    "Tema: " + temaAtual + (acertouTema ? " (+30 pts Bônus!)" : "") +
                    (bonusCarisma > 0 ? " | Carisma: +" + bonusCarisma + " pts" : "") + "\n" +
                    "Sua Nota: " + notaJogador + " pts  |  Meta do Rival: " + metaRival + " pts\n" +
                    "Recompensa: +" + moedasGanhas + " moedas!\n\n" +
                    "Avançando para a Rodada " + (rodadaAtual + 1) + "!"
                );
                rodadaAtual++;
            }
        } else {
            alert.setTitle("FIM DA RUN - DERROTA!");
            alert.setHeaderText(rival + " superou o seu look!");
            alert.setContentText(
                "Sua Nota: " + notaJogador + " pts  |  Nota Necessária: " + metaRival + " pts\n" +
                "Ganhou +" + moedasGanhas + " moedas de consolação.\n\n" +
                "Dica: Compre peças melhores na Loja ou evolua no Ateliê de Upgrades!\n" +
                "A Run reiniciou na Rodada 1."
            );
            rodadaAtual = 1;
        }

        temaAtual = proximoTema;
        atualizarBannerDesafio();
        alert.showAndWait();
    }

    @FXML
    private void voltarParaSelecao() throws IOException {
        App.setRoot("secondary");
    }
}