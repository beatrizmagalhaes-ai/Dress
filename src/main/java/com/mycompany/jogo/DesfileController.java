package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.database.DatabaseConnection;
import com.mycompany.jogo.model.Jogador;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.NumberBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DesfileController {

    public static String bonecoJogador;
    public static Roupa roupaJogador;
    public static Roupa calcaJogador;
    public static Roupa sapatoJogador;
    public static Roupa acessorioJogador;
    public static String temaRodada = "GALA";

    @FXML private StackPane rootStack;
    @FXML private BorderPane desfilePane;
    @FXML private VBox painelResultado;

    @FXML private StackPane containerAvatar1;
    @FXML private ImageView imgPersonagemDesfile1;
    @FXML private ImageView imgSapatoDesfile1;
    @FXML private ImageView imgCalcaDesfile1;
    @FXML private ImageView imgRoupaDesfile1;
    @FXML private ImageView imgAcessorioDesfile1;
    @FXML private Label lblNomeJogador;

    @FXML private StackPane containerAvatar2;
    @FXML private ImageView imgPersonagemDesfile2;
    @FXML private ImageView imgSapatoDesfile2;
    @FXML private ImageView imgCalcaDesfile2;
    @FXML private ImageView imgRoupaDesfile2;
    @FXML private ImageView imgAcessorioDesfile2;
    @FXML private Label lblNomeRival;

    @FXML private Label lblPlacarDuelo;
    @FXML private Label lblMensagemJurados;
    @FXML private Label lblPontuacao;
    @FXML private Label lblMoedasGanhas;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private String nomeRivalSorteado;
    private Roupa roupaRivalSorteada;
    private Roupa calcaRivalSorteada;
    private Roupa sapatoRivalSorteada;

    @FXML
    public void initialize() {
        configurarResponsividade();

        if (painelResultado != null) {
            painelResultado.setOpacity(0);
            painelResultado.setVisible(false);
        }

        lblNomeJogador.setText(GameController.personagemAtual);
        carregarImagem(imgPersonagemDesfile1, bonecoJogador);

        if (sapatoJogador != null) {
            carregarImagem(imgSapatoDesfile1, resolverCaminho(sapatoJogador, GameController.personagemAtual));
        }
        if (calcaJogador != null) {
            carregarImagem(imgCalcaDesfile1, resolverCaminho(calcaJogador, GameController.personagemAtual));
        }
        if (roupaJogador != null) {
            carregarImagem(imgRoupaDesfile1, resolverCaminho(roupaJogador, GameController.personagemAtual));
        }
        if (acessorioJogador != null) {
            carregarImagem(imgAcessorioDesfile1, resolverCaminho(acessorioJogador, GameController.personagemAtual));
        }

        prepararRival();
        animarEntrada();
    }

    private void configurarResponsividade() {
        if (rootStack == null) return;

        NumberBinding alturaAvatar = rootStack.heightProperty().multiply(0.62);

        ImageView[] todasCamadas = {
            imgPersonagemDesfile1, imgSapatoDesfile1, imgCalcaDesfile1, imgRoupaDesfile1, imgAcessorioDesfile1,
            imgPersonagemDesfile2, imgSapatoDesfile2, imgCalcaDesfile2, imgRoupaDesfile2, imgAcessorioDesfile2
        };

        for (ImageView iv : todasCamadas) {
            if (iv != null) {
                iv.fitHeightProperty().bind(alturaAvatar);
            }
        }
    }

    public static String resolverCaminho(Roupa roupa, String personagem) {
        String caminho = roupa.getCaminhoVestida();
        if ("MARCO".equalsIgnoreCase(personagem)
                && caminho.contains("/vestidas/")
                && !caminho.contains("/vestidas/marco/")) {
            return caminho.replaceFirst("/vestidas/", "/vestidas/marco/");
        }
        if ("BEATRIZ".equalsIgnoreCase(personagem)
                && ("CALCA".equalsIgnoreCase(roupa.getCategoria()) || "SAPATO".equalsIgnoreCase(roupa.getCategoria()))
                && caminho.contains("/vestidas/")
                && !caminho.contains("/vestidas/beatriz/")) {
            return caminho.replaceFirst("/vestidas/", "/vestidas/beatriz/");
        }
        return caminho;
    }

    private void prepararRival() {
        Random random = new Random();
        String[] todosPersonagens = {"MARIANA", "MAYARA", "BEATRIZ", "MARCO"};
        List<String> candidatos = new ArrayList<>();

        for (String p : todosPersonagens) {
            if (!p.equalsIgnoreCase(GameController.personagemAtual)) {
                candidatos.add(p);
            }
        }

        nomeRivalSorteado = candidatos.get(random.nextInt(candidatos.size()));
        lblNomeRival.setText(nomeRivalSorteado);

        String arquivoBonecoRival = nomeRivalSorteado.toLowerCase() + "BaseLimpa.png";
        carregarImagem(imgPersonagemDesfile2, arquivoBonecoRival);

        boolean rivalEhMarco = "MARCO".equalsIgnoreCase(nomeRivalSorteado);

        List<Roupa> opcoesCima = new ArrayList<>();
        if (!rivalEhMarco) {
            opcoesCima.addAll(BancoDeRoupas.getRoupasPorCategoria("VESTIDO"));
        }
        opcoesCima.addAll(BancoDeRoupas.getRoupasPorCategoria("BLUSA"));

        List<Roupa> filtradasCima = new ArrayList<>();
        for (Roupa r : opcoesCima) {
            boolean mesmaQueJogador = (roupaJogador != null && r.getId().equals(roupaJogador.getId()));
            if (!mesmaQueJogador) {
                filtradasCima.add(r);
            }
        }

        if (!filtradasCima.isEmpty()) {
            roupaRivalSorteada = filtradasCima.get(random.nextInt(filtradasCima.size()));
            carregarImagem(imgRoupaDesfile2, resolverCaminho(roupaRivalSorteada, nomeRivalSorteado));
        }

        if (roupaRivalSorteada == null || !"VESTIDO".equalsIgnoreCase(roupaRivalSorteada.getCategoria())) {
            List<Roupa> calcas = BancoDeRoupas.getRoupasPorCategoria("CALCA");
            if (!calcas.isEmpty()) {
                calcaRivalSorteada = calcas.get(random.nextInt(calcas.size()));
                carregarImagem(imgCalcaDesfile2, resolverCaminho(calcaRivalSorteada, nomeRivalSorteado));
            }
        }

        List<Roupa> sapatos = BancoDeRoupas.getRoupasPorCategoria("SAPATO");
        if (!sapatos.isEmpty()) {
            sapatoRivalSorteada = sapatos.get(random.nextInt(sapatos.size()));
            carregarImagem(imgSapatoDesfile2, resolverCaminho(sapatoRivalSorteada, nomeRivalSorteado));
        }
    }

    private void animarEntrada() {
        containerAvatar1.setTranslateX(-450);
        containerAvatar2.setTranslateX(450);

        TranslateTransition entrada1 = new TranslateTransition(Duration.seconds(1.8), containerAvatar1);
        entrada1.setFromX(-450);
        entrada1.setToX(0);

        TranslateTransition entrada2 = new TranslateTransition(Duration.seconds(1.8), containerAvatar2);
        entrada2.setFromX(450);
        entrada2.setToX(0);

        entrada1.setOnFinished(event -> apurarVencedor());

        entrada1.play();
        entrada2.play();
    }

    private void apurarVencedor() {
        Random random = new Random();
        Jogador jogador = null;
        try {
            jogador = jogadorDAO.buscarPorNome(GameController.personagemAtual);
        } catch (Exception e) {
            System.err.println("Aviso ao buscar jogador no banco: " + e.getMessage());
        }

        int nivelCarisma = (jogador != null) ? buscarNivelUpgrade(jogador.getId(), "CARISMA") : 1;
        int nivelPatrocinio = (jogador != null) ? buscarNivelUpgrade(jogador.getId(), "PATROCINIO") : 1;

        int baseJogador = 0;
        boolean acertouTema = false;
        Roupa[] pecasJogador = {roupaJogador, calcaJogador, sapatoJogador, acessorioJogador};

        for (Roupa r : pecasJogador) {
            if (r != null) {
                baseJogador += r.getPontosEstilo();
                if (temaRodada != null && temaRodada.equalsIgnoreCase(r.getTema())) {
                    acertouTema = true;
                }
            }
        }

        int bonusTema = acertouTema ? 25 : 0;
        int bonusCarisma = (nivelCarisma - 1) * 15;
        int notaJuradosJogador = random.nextInt(21) + 10;
        int notaJogador = baseJogador + bonusTema + bonusCarisma + notaJuradosJogador;

        int baseRival = 0;
        Roupa[] pecasRival = {roupaRivalSorteada, calcaRivalSorteada, sapatoRivalSorteada};
        for (Roupa r : pecasRival) {
            if (r != null) {
                baseRival += r.getPontosEstilo();
            }
        }
        int notaRival = baseRival + (random.nextInt(21) + 10);

        lblPlacarDuelo.setText(GameController.personagemAtual + ": " + notaJogador + " pts  X  " + nomeRivalSorteado + ": " + notaRival + " pts");

        int pontosGanhos;
        int moedasGanhas;
        int bonusPatrocinio = (nivelPatrocinio - 1) * 50;

        if (notaJogador >= notaRival) {
            lblMensagemJurados.setText("VITÓRIA! Você arrasou na passarela e venceu " + nomeRivalSorteado + "!");
            pontosGanhos = notaJogador + 50;
            moedasGanhas = 150 + bonusPatrocinio;

            if (GameController.rodadaAtual < 4) {
                GameController.rodadaAtual++;
            } else {
                GameController.rodadaAtual = 1;
            }
        } else {
            lblMensagemJurados.setText(nomeRivalSorteado + " venceu desta vez! Junte moedas e compre roupas melhores na Loja!");
            pontosGanhos = Math.max(15, notaJogador / 2);
            moedasGanhas = 30;
            GameController.rodadaAtual = 1;
        }

        lblPontuacao.setText("Pontos de Estilo: +" + pontosGanhos);
        lblMoedasGanhas.setText("Moedas Ganhas: +" + moedasGanhas);

        // Atualiza o saldo global imediatamente para sincronizar Guarda-Roupa e Loja
        if (GameController.moedasGlobais < 0) {
            int base = (jogador != null) ? jogador.getMoedas() : 0;
            GameController.moedasGlobais = base + moedasGanhas;
        } else {
            GameController.moedasGlobais += moedasGanhas;
        }

        RankingController.registrarResultadoDesfile(
            GameController.personagemAtual,
            moedasGanhas,
            pontosGanhos,
            roupaJogador,
            calcaJogador,
            sapatoJogador,
            acessorioJogador
        );

        RankingController.registrarLookRival(
            nomeRivalSorteado,
            notaJogador < notaRival ? 120 : 25,
            notaRival,
            roupaRivalSorteada,
            calcaRivalSorteada,
            sapatoRivalSorteada
        );

        if (painelResultado != null) {
            painelResultado.setVisible(true);
            FadeTransition fade = new FadeTransition(Duration.seconds(0.5), painelResultado);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
        }

        if (jogador != null) {
            try {
                int novoSaldo = GameController.moedasGlobais;
                int novosPontos = jogador.getPontosEstilo() + pontosGanhos;
                jogadorDAO.atualizarRecompensaDesfile(
                    jogador.getId(),
                    jogador.getNome(),
                    novoSaldo,
                    novosPontos,
                    pontosGanhos,
                    moedasGanhas
                );
            } catch (Exception e) {
                System.err.println("Aviso ao salvar recompensa no banco: " + e.getMessage());
            }
        }
    }

    private int buscarNivelUpgrade(int idJogador, String tipoUpgrade) {
        String sql = "SELECT nivel FROM upgrades WHERE jogador_id = ? AND tipo_upgrade = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idJogador);
            stmt.setString(2, tipoUpgrade);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("nivel");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar upgrade: " + e.getMessage());
        }
        return 1;
    }

    private void carregarImagem(ImageView view, String caminho) {
        if (view == null || caminho == null || caminho.isEmpty()) return;

        String caminhoFormatado = caminho.startsWith("/")
                ? caminho
                : "/com/mycompany/jogo/" + caminho;

        InputStream is = getClass().getResourceAsStream(caminhoFormatado);
        if (is == null) {
            is = getClass().getResourceAsStream(caminho);
        }

        if (is != null) {
            view.setImage(new Image(is));
            view.setPreserveRatio(true);
        }
    }

    @FXML
    private void voltarParaVestiario() throws IOException {
        App.setRoot("game");
    }

    @FXML
    private void irParaRanking() throws IOException {
        App.setRoot("ranking");
    }
}