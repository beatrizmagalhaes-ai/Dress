package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.dao.UpgradeDAO;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FinalController {

    private static final String NOME_BOSS = "CELESTE";
    private static final String ARQUIVO_BONECO_BOSS = "bossBaseLimpa.png";
    public static boolean modoBossAtivo = false;

    @FXML private StackPane rootStack;
    @FXML private BorderPane desfilePane;
    @FXML private VBox painelResultado;

    @FXML private VBox boxCompetidor1;
    @FXML private StackPane containerAvatar1;
    @FXML private ImageView imgPersonagemDesfile1;
    @FXML private ImageView imgSapatoDesfile1;
    @FXML private ImageView imgCalcaDesfile1;
    @FXML private ImageView imgRoupaDesfile1;
    @FXML private ImageView imgAcessorioDesfile1;
    @FXML private Label lblNomeJogador;

    @FXML private VBox boxCompetidor2;
    @FXML private StackPane containerAvatar2;
    @FXML private ImageView imgPersonagemDesfile2;
    @FXML private ImageView imgSapatoDesfile2;
    @FXML private ImageView imgCalcaDesfile2;
    @FXML private ImageView imgRoupaDesfile2;
    @FXML private ImageView imgAcessorioDesfile2;
    @FXML private Label lblNomeBoss;

    @FXML private Label lblPlacarDuelo;
    @FXML private Label lblMensagemJurados;
    @FXML private Label lblPontuacao;
    @FXML private Label lblMoedasGanhas;

    private final JogadorDAO jogadorDAO = new JogadorDAO();
    private Roupa vestidoBoss;
    private Roupa sapatoBoss;
    private Roupa acessorioBoss;

    @FXML
    public void initialize() {
        configurarResponsividade();

        if (painelResultado != null) {
            painelResultado.setOpacity(0);
            painelResultado.setVisible(false);
        }

        String jogadorAtual = GameController.personagemAtual.toUpperCase();
        lblNomeJogador.setText(jogadorAtual);

        String boneco = (DesfileController.bonecoJogador != null && !DesfileController.bonecoJogador.isEmpty())
                ? DesfileController.bonecoJogador
                : jogadorAtual.toLowerCase() + "BaseLimpa.png";

        carregarImagem(imgPersonagemDesfile1, boneco);

        if (DesfileController.sapatoJogador != null) {
            carregarImagem(imgSapatoDesfile1, DesfileController.resolverCaminho(DesfileController.sapatoJogador, jogadorAtual));
        }
        if (DesfileController.calcaJogador != null) {
            carregarImagem(imgCalcaDesfile1, DesfileController.resolverCaminho(DesfileController.calcaJogador, jogadorAtual));
        }
        if (DesfileController.roupaJogador != null) {
            carregarImagem(imgRoupaDesfile1, DesfileController.resolverCaminho(DesfileController.roupaJogador, jogadorAtual));
        }
        if (DesfileController.acessorioJogador != null) {
            carregarImagem(imgAcessorioDesfile1, DesfileController.resolverCaminho(DesfileController.acessorioJogador, jogadorAtual));
        }

        prepararBoss();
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

    private void prepararBoss() {
        lblNomeBoss.setText("👑 BOSS: " + NOME_BOSS);
        carregarImagem(imgPersonagemDesfile2, ARQUIVO_BONECO_BOSS);

        // 1. Melhor VESTIDO (incluindo os exclusivos da Loja) com imagem válida
        vestidoBoss = escolherMelhorPecaComImagem("VESTIDO");
        if (vestidoBoss != null) {
            carregarImagem(imgRoupaDesfile2, DesfileController.resolverCaminho(vestidoBoss, NOME_BOSS));
        }

        // 2. Melhor SAPATO (incluindo os exclusivos da Loja) com imagem válida — garante que nunca vem descalça
        sapatoBoss = escolherMelhorPecaComImagem("SAPATO");
        if (sapatoBoss != null) {
            carregarImagem(imgSapatoDesfile2, DesfileController.resolverCaminho(sapatoBoss, NOME_BOSS));
        }

        // 3. Melhor ACESSÓRIO (incluindo os exclusivos da Loja) com imagem válida
        acessorioBoss = escolherMelhorPecaComImagem("ACESSORIO");
        if (acessorioBoss != null) {
            carregarImagem(imgAcessorioDesfile2, DesfileController.resolverCaminho(acessorioBoss, NOME_BOSS));
        }
    }

    private Roupa escolherMelhorPecaComImagem(String categoria) {
        List<Roupa> todas = new ArrayList<>(BancoDeRoupas.getTodasRoupasPorCategoria(categoria));
        todas.sort((a, b) -> Integer.compare(b.getPontosEstilo(), a.getPontosEstilo()));

        for (Roupa r : todas) {
            String caminho = DesfileController.resolverCaminho(r, NOME_BOSS);
            if (imagemExiste(caminho)) {
                return r;
            }
        }
        return todas.isEmpty() ? null : todas.get(0);
    }

    private boolean imagemExiste(String caminho) {
        if (caminho == null || caminho.isEmpty()) return false;
        String formatado = caminho.startsWith("/") ? caminho : "/com/mycompany/jogo/" + caminho;
        try (InputStream is = getClass().getResourceAsStream(formatado)) {
            if (is != null) return true;
        } catch (Exception ignored) {
        }
        try (InputStream is2 = getClass().getResourceAsStream(caminho)) {
            return is2 != null;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void animarEntrada() {
        boxCompetidor1.setTranslateX(-450);
        boxCompetidor2.setTranslateX(450);

        TranslateTransition entrada1 = new TranslateTransition(Duration.seconds(1.8), boxCompetidor1);
        entrada1.setFromX(-450);
        entrada1.setToX(0);

        TranslateTransition entrada2 = new TranslateTransition(Duration.seconds(1.8), boxCompetidor2);
        entrada2.setFromX(450);
        entrada2.setToX(0);

        entrada1.setOnFinished(event -> apurarVencedorFinal());

        entrada1.play();
        entrada2.play();
    }

    private void apurarVencedorFinal() {
        String jogadorAtual = GameController.personagemAtual.toUpperCase();
        Jogador jogador = null;
        try {
            jogador = jogadorDAO.buscarPorNome(jogadorAtual);
        } catch (Exception e) {
            System.err.println("Aviso ao buscar jogador no banco: " + e.getMessage());
        }

        int baseJogador = 0;
        int pecasEquipadas = 0;
        Roupa[] pecasJogador = {
            DesfileController.roupaJogador,
            DesfileController.calcaJogador,
            DesfileController.sapatoJogador,
            DesfileController.acessorioJogador
        };
        for (Roupa r : pecasJogador) {
            if (r != null) {
                baseJogador += r.getPontosEstilo();
                pecasEquipadas++;
            }
        }

        int bonusLookCompleto = (pecasEquipadas >= 3) ? 25 : 0;
        int bonusCarisma = UpgradesController.getBonusPontosCarisma(jogadorAtual);
        int bonusMoedas = UpgradesController.getBonusMoedasPatrocinio(jogadorAtual);
        Map<String, Integer> niveisUp = new UpgradeDAO().buscarNiveisPorPersonagem(jogadorAtual);
        int nivelEstilo = niveisUp.getOrDefault("ESTILO", 0);

        int bonusConsultoria = (int) Math.round(baseJogador * (nivelEstilo * 0.10));
        int notaJogador = baseJogador + bonusLookCompleto + bonusCarisma + bonusConsultoria + 20;

        int baseBoss = 0;
        Roupa[] pecasBoss = {vestidoBoss, sapatoBoss, acessorioBoss};
        for (Roupa r : pecasBoss) {
            if (r != null) {
                baseBoss += r.getPontosEstilo();
            }
        }
        int notaBoss = Math.max(420, baseBoss + 60);

        lblPlacarDuelo.setText(jogadorAtual + ": " + notaJogador + " pts  X  " + NOME_BOSS + ": " + notaBoss + " pts");

        int pontosGanhos;
        int moedasGanhas;
        int pontosBossGanhos;
        int moedasBossGanhas;

        if (notaJogador >= notaBoss) {
            lblMensagemJurados.setText("🏆 VITÓRIA LENDÁRIA! Seu look impecável superou " + NOME_BOSS + " e você zerou a temporada!");
            pontosGanhos = notaJogador + 300;
            moedasGanhas = 1500 + bonusMoedas;
            pontosBossGanhos = notaBoss / 2;
            moedasBossGanhas = 100;
        } else {
            int diferenca = notaBoss - notaJogador;
            lblMensagemJurados.setText(NOME_BOSS + " dominou a passarela (faltaram " + diferenca + " pts)! Compre roupas mais raras na Loja, equipe vestido/sapato/acessório e evolua mais upgrades!");
            pontosGanhos = Math.max(30, notaJogador / 3);
            moedasGanhas = 50;
            pontosBossGanhos = notaBoss + 150;
            moedasBossGanhas = 800;
        }

        lblPontuacao.setText("Pontos de Estilo: +" + pontosGanhos);
        lblMoedasGanhas.setText("Moedas Ganhas: +" + moedasGanhas);

        if (GameController.moedasGlobais < 0) {
            int base = (jogador != null) ? jogador.getMoedas() : 0;
            GameController.moedasGlobais = base + moedasGanhas;
        } else {
            GameController.moedasGlobais += moedasGanhas;
        }

        // Registra o Jogador e também a CELESTE no Ranking
        RankingController.registrarResultadoDesfile(
            jogadorAtual,
            moedasGanhas,
            pontosGanhos,
            DesfileController.roupaJogador,
            DesfileController.calcaJogador,
            DesfileController.sapatoJogador,
            DesfileController.acessorioJogador
        );

        RankingController.registrarResultadoDesfile(
            NOME_BOSS,
            moedasBossGanhas,
            pontosBossGanhos,
            vestidoBoss,
            null,
            sapatoBoss,
            acessorioBoss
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
                System.err.println("Aviso ao salvar recompensa final no banco: " + e.getMessage());
            }
        }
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
        modoBossAtivo = true;
        App.setRoot("game");
    }

    @FXML
    private void irParaRanking() throws IOException {
        modoBossAtivo = false;
        App.setRoot("ranking");
    }
}