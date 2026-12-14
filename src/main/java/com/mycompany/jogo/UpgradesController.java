package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.dao.UpgradeDAO;
import com.mycompany.jogo.model.Jogador;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class UpgradesController {

    private static final int NIVEL_MAXIMO = 5;
    private static final Map<String, Map<String, Integer>> cacheUpgrades = new HashMap<>();

    @FXML private AnchorPane upgradesPane;
    @FXML private VBox mainContainer;
    @FXML private HBox headerBox;
    @FXML private HBox cardsBox;

    @FXML private VBox cardCarisma;
    @FXML private VBox cardPatrocinio;
    @FXML private VBox cardEstilo;

    @FXML private Button btnVoltar;
    @FXML private Button btnDesfileFinal;
    @FXML private Label lblTitulo;
    @FXML private Label lblSaldo;
    @FXML private Label lblSubtitulo;
    @FXML private Label lblFeedback;

    @FXML private Label lblCardTitulo1, lblDesc1, lblNivelCarisma, lblBonusCarisma;
    @FXML private Button btnUpCarisma;

    @FXML private Label lblCardTitulo2, lblDesc2, lblNivelPatrocinio, lblBonusPatrocinio;
    @FXML private Button btnUpPatrocinio;

    @FXML private Label lblCardTitulo3, lblDesc3, lblNivelEstilo, lblBonusEstilo;
    @FXML private Button btnUpEstilo;

    private final JogadorDAO jogadorDAO = new JogadorDAO();
    private final UpgradeDAO upgradeDAO = new UpgradeDAO();

    private ImageView fundoImageView;

    private Jogador jogadorAtual;
    private int moedasDisponiveis = 1000;
    private int pontosEstilo = 0;

    private int nivelCarisma = 0;
    private int nivelPatrocinio = 0;
    private int nivelEstilo = 0;

    @FXML
    public void initialize() {
        carregarFundoResponsivo();

        String personagem = GameController.personagemAtual.toUpperCase();
        lblTitulo.setText("UPGRADES PERMANENTES - " + personagem);

        carregarDadosJogador(personagem);
        carregarNiveisUpgrades(personagem);
        atualizarInterface();

        upgradesPane.widthProperty().addListener((obs, o, n) -> ajustarLayoutResponsivo());
        upgradesPane.heightProperty().addListener((obs, o, n) -> ajustarLayoutResponsivo());
        Platform.runLater(this::ajustarLayoutResponsivo);
    }

    private void carregarFundoResponsivo() {
        upgradesPane.setStyle("-fx-background-color: #D8B4F8;");

        String[] candidatos = {
            "/com/mycompany/jogo/fundoUpgrade.png",
            "/com/mycompany/jogo/fundoUpgrades.png",
            "/com/mycompany/jogo/fundoupgrade.png",
            "/com/mycompany/jogo/fundoUpgrade.jpg"
        };

        Image imagemFundo = null;
        for (String caminho : candidatos) {
            try (InputStream is = getClass().getResourceAsStream(caminho)) {
                if (is != null) {
                    Image img = new Image(is);
                    if (!img.isError()) {
                        imagemFundo = img;
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }

        if (imagemFundo != null) {
            fundoImageView = new ImageView(imagemFundo);
            fundoImageView.setPreserveRatio(false);
            fundoImageView.setMouseTransparent(true);
            fundoImageView.fitWidthProperty().bind(upgradesPane.widthProperty());
            fundoImageView.fitHeightProperty().bind(upgradesPane.heightProperty());
            upgradesPane.getChildren().add(0, fundoImageView);
        } else {
            System.err.println("Aviso: Imagem fundoUpgrade.png não encontrada em /com/mycompany/jogo/");
            upgradesPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #D8B4F8, #A879E0);");
        }
    }

    private void ajustarLayoutResponsivo() {
        double w = upgradesPane.getWidth();
        double h = upgradesPane.getHeight();
        if (w <= 0 || h <= 0) return;

        double margemLateral = w * 0.065;
        double topo = h * 0.245;
        double base = h * 0.065;

        mainContainer.setLayoutX(margemLateral);
        mainContainer.setLayoutY(topo);
        mainContainer.setPrefWidth(w - (margemLateral * 2));
        mainContainer.setPrefHeight(h - topo - base);
        mainContainer.setSpacing(h * 0.018);

        double larguraUtil = w - (margemLateral * 2);
        double espacoCards = larguraUtil * 0.025;
        cardsBox.setSpacing(espacoCards);

        double cardW = (larguraUtil - (espacoCards * 2)) / 3.0;
        double cardH = h * 0.43;

        VBox[] cards = {cardCarisma, cardPatrocinio, cardEstilo};
        for (VBox card : cards) {
            if (card != null) {
                card.setPrefWidth(cardW);
                card.setPrefHeight(cardH);
                card.setSpacing(h * 0.013);
            }
        }

        double fTitulo = Math.max(14, w * 0.016);
        double fSaldo = Math.max(12, w * 0.0115);
        double fSub = Math.max(11, w * 0.0105);
        double fCardTitulo = Math.max(13, w * 0.012);
        double fDesc = Math.max(11, w * 0.0095);
        double fNivel = Math.max(12, w * 0.011);
        double fBtn = Math.max(11, w * 0.010);

        lblTitulo.setStyle("-fx-font-family: 'Arial Black'; -fx-text-fill: #5B2C6F; -fx-font-size: " + fTitulo + "px;");
        lblSaldo.setStyle("-fx-background-color: #6B3E26; -fx-border-color: #D4AF37; -fx-border-width: 2.5px; -fx-background-radius: 20px; -fx-border-radius: 20px; -fx-text-fill: #FF70B8; -fx-font-family: 'Arial Black'; -fx-padding: 8 18 8 18; -fx-font-size: " + fSaldo + "px;");
        lblSubtitulo.setStyle("-fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #4A1E64; -fx-background-color: rgba(255,255,255,0.65); -fx-background-radius: 15px; -fx-padding: 5 16 5 16; -fx-font-size: " + fSub + "px;");
        btnVoltar.setStyle("-fx-background-color: linear-gradient(to bottom, #E4C4FA, #BA8CE2); -fx-border-color: #D4AF37; -fx-border-width: 2px; -fx-background-radius: 20px; -fx-border-radius: 20px; -fx-text-fill: #5B2C6F; -fx-font-family: 'Arial Black'; -fx-cursor: hand; -fx-padding: 8 18 8 18; -fx-font-size: " + fSaldo + "px;");

        for (Label l : new Label[]{lblCardTitulo1, lblCardTitulo2, lblCardTitulo3}) {
            l.setStyle("-fx-font-family: 'Arial Black'; -fx-text-fill: #5B2C6F; -fx-font-size: " + fCardTitulo + "px;");
        }
        for (Label l : new Label[]{lblDesc1, lblDesc2, lblDesc3}) {
            l.setStyle("-fx-text-fill: #4A235A; -fx-font-size: " + fDesc + "px;");
        }
        for (Label l : new Label[]{lblNivelCarisma, lblNivelPatrocinio, lblNivelEstilo}) {
            l.setStyle("-fx-font-family: 'Arial Black'; -fx-text-fill: #8E44AD; -fx-font-size: " + fNivel + "px;");
        }
        for (Label l : new Label[]{lblBonusCarisma, lblBonusPatrocinio, lblBonusEstilo}) {
            l.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E8449; -fx-font-size: " + fDesc + "px;");
        }
        for (Button b : new Button[]{btnUpCarisma, btnUpPatrocinio, btnUpEstilo}) {
            b.setPrefWidth(cardW * 0.82);
            b.setPrefHeight(h * 0.052);
            b.setStyle("-fx-background-color: linear-gradient(to bottom, #D7B4F3, #A569BD); -fx-border-color: #D4AF37; -fx-border-width: 2.5px; -fx-background-radius: 25px; -fx-border-radius: 25px; -fx-text-fill: white; -fx-font-family: 'Arial Black'; -fx-cursor: hand; -fx-font-size: " + fBtn + "px;");
        }
    }

    private void carregarDadosJogador(String personagem) {
        jogadorAtual = jogadorDAO.buscarPorNome(personagem);
        if (jogadorAtual != null) {
            if (jogadorAtual.getMoedas() == 0 && GameController.moedasGlobais <= 0) {
                moedasDisponiveis = 1000;
                jogadorAtual.setMoedas(1000);
                jogadorDAO.atualizarMoedas(jogadorAtual.getId(), 1000);
            } else {
                moedasDisponiveis = jogadorAtual.getMoedas();
            }
            pontosEstilo = jogadorAtual.getPontosEstilo();
        } else if (GameController.moedasGlobais > 0) {
            moedasDisponiveis = GameController.moedasGlobais;
        }
        GameController.moedasGlobais = moedasDisponiveis;
    }

    private void carregarNiveisUpgrades(String personagem) {
        Map<String, Integer> niveis = upgradeDAO.buscarNiveisPorPersonagem(personagem);
        Map<String, Integer> cache = cacheUpgrades.computeIfAbsent(personagem, k -> new HashMap<>());

        nivelCarisma = Math.max(niveis.getOrDefault("CARISMA", 0), cache.getOrDefault("CARISMA", 0));
        nivelPatrocinio = Math.max(niveis.getOrDefault("PATROCINIO", 0), cache.getOrDefault("PATROCINIO", 0));
        nivelEstilo = Math.max(niveis.getOrDefault("ESTILO", 0), cache.getOrDefault("ESTILO", 0));
    }

    private int calcularCusto(int base, int nivelAtual) {
        return base + (nivelAtual * 80);
    }

    private void atualizarInterface() {
        lblSaldo.setText("Moedas: " + moedasDisponiveis + " | Estilo: " + pontosEstilo + " pts");

        lblNivelCarisma.setText("Nível Atual: " + nivelCarisma + " / " + NIVEL_MAXIMO);
        lblBonusCarisma.setText("Bônus Ativo: +" + (nivelCarisma * 15) + " pontos por desfile");
        if (nivelCarisma >= NIVEL_MAXIMO) {
            btnUpCarisma.setText("NÍVEL MÁXIMO");
            btnUpCarisma.setDisable(true);
        } else {
            btnUpCarisma.setText("MELHORAR (" + calcularCusto(100, nivelCarisma) + " moedas)");
            btnUpCarisma.setDisable(false);
        }

        lblNivelPatrocinio.setText("Nível Atual: " + nivelPatrocinio + " / " + NIVEL_MAXIMO);
        lblBonusPatrocinio.setText("Bônus Ativo: +" + (nivelPatrocinio * 50) + " moedas por run");
        if (nivelPatrocinio >= NIVEL_MAXIMO) {
            btnUpPatrocinio.setText("NÍVEL MÁXIMO");
            btnUpPatrocinio.setDisable(true);
        } else {
            btnUpPatrocinio.setText("MELHORAR (" + calcularCusto(120, nivelPatrocinio) + " moedas)");
            btnUpPatrocinio.setDisable(false);
        }

        lblNivelEstilo.setText("Nível Atual: " + nivelEstilo + " / " + NIVEL_MAXIMO);
        lblBonusEstilo.setText("Bônus Ativo: +" + (nivelEstilo * 10) + "% bônus de tema");
        if (nivelEstilo >= NIVEL_MAXIMO) {
            btnUpEstilo.setText("NÍVEL MÁXIMO");
            btnUpEstilo.setDisable(true);
        } else {
            btnUpEstilo.setText("MELHORAR (" + calcularCusto(150, nivelEstilo) + " moedas)");
            btnUpEstilo.setDisable(false);
        }

        if (btnDesfileFinal != null) {
            boolean desbloqueado = (nivelCarisma >= NIVEL_MAXIMO)
                    || (nivelPatrocinio >= NIVEL_MAXIMO)
                    || (nivelEstilo >= NIVEL_MAXIMO);
            btnDesfileFinal.setDisable(!desbloqueado);
            if (desbloqueado) {
                btnDesfileFinal.setText("👑 DESFILE FINAL (BOSS)");
                btnDesfileFinal.setStyle("-fx-background-color: linear-gradient(to bottom, #FFD700, #DAA520); -fx-border-color: #5B2C6F; -fx-border-width: 2.5px; -fx-background-radius: 20px; -fx-border-radius: 20px; -fx-text-fill: #3B0A45; -fx-font-family: 'Arial Black'; -fx-cursor: hand; -fx-padding: 8 18 8 18; -fx-font-size: 14px;");
            } else {
                btnDesfileFinal.setText("🔒 FINAL (Requer Nível 5)");
                btnDesfileFinal.setStyle("-fx-background-color: #BDC3C7; -fx-border-color: #7F8C8D; -fx-border-width: 2px; -fx-background-radius: 20px; -fx-border-radius: 20px; -fx-text-fill: #2C3E50; -fx-font-family: 'Arial Black'; -fx-padding: 8 18 8 18; -fx-font-size: 13px;");
            }
        }
    }

    @FXML private void comprarCarisma() { processarCompra("CARISMA", 100, nivelCarisma); }
    @FXML private void comprarPatrocinio() { processarCompra("PATROCINIO", 120, nivelPatrocinio); }
    @FXML private void comprarEstilo() { processarCompra("ESTILO", 150, nivelEstilo); }

    private void processarCompra(String tipo, int custoBase, int nivelAtual) {
        if (nivelAtual >= NIVEL_MAXIMO) return;

        int custo = calcularCusto(custoBase, nivelAtual);
        if (moedasDisponiveis < custo) {
            lblFeedback.setStyle("-fx-font-family: 'Arial Black'; -fx-font-size: 16px; -fx-text-fill: #C0392B; -fx-background-color: rgba(255,255,255,0.75); -fx-background-radius: 15px; -fx-padding: 5 15 5 15;");
            lblFeedback.setText("Moedas insuficientes! Participe de mais desfiles para ganhar moedas.");
            return;
        }

        String personagem = GameController.personagemAtual.toUpperCase();
        int novoNivel = nivelAtual + 1;
        moedasDisponiveis -= custo;
        GameController.moedasGlobais = moedasDisponiveis;

        if ("CARISMA".equals(tipo)) nivelCarisma = novoNivel;
        if ("PATROCINIO".equals(tipo)) nivelPatrocinio = novoNivel;
        if ("ESTILO".equals(tipo)) nivelEstilo = novoNivel;

        cacheUpgrades.computeIfAbsent(personagem, k -> new HashMap<>()).put(tipo, novoNivel);
        upgradeDAO.salvarNivelUpgrade(personagem, tipo, novoNivel);

        if (jogadorAtual != null) {
            jogadorAtual.setMoedas(moedasDisponiveis);
            jogadorDAO.atualizarMoedas(jogadorAtual.getId(), moedasDisponiveis);
        }

        lblFeedback.setStyle("-fx-font-family: 'Arial Black'; -fx-font-size: 16px; -fx-text-fill: #1E8449; -fx-background-color: rgba(255,255,255,0.75); -fx-background-radius: 15px; -fx-padding: 5 15 5 15;");
        lblFeedback.setText("Upgrade " + tipo + " evoluído para o Nível " + novoNivel + " e salvo no banco!");
        atualizarInterface();
    }

    public static int getBonusPontosCarisma(String personagem) {
        Map<String, Integer> niveis = new UpgradeDAO().buscarNiveisPorPersonagem(personagem);
        int dbNivel = niveis.getOrDefault("CARISMA", 0);
        int cacheNivel = cacheUpgrades.getOrDefault(personagem.toUpperCase(), new HashMap<>()).getOrDefault("CARISMA", 0);
        return Math.max(dbNivel, cacheNivel) * 15;
    }

    public static int getBonusMoedasPatrocinio(String personagem) {
        Map<String, Integer> niveis = new UpgradeDAO().buscarNiveisPorPersonagem(personagem);
        int dbNivel = niveis.getOrDefault("PATROCINIO", 0);
        int cacheNivel = cacheUpgrades.getOrDefault(personagem.toUpperCase(), new HashMap<>()).getOrDefault("PATROCINIO", 0);
        return Math.max(dbNivel, cacheNivel) * 50;
    }

    @FXML
    private void abrirDesfileFinal() throws IOException {
        FinalController.modoBossAtivo = false;
        App.setRoot("final");
    }

    @FXML
    private void voltarParaInventario() throws IOException {
        App.setRoot("inventario");
    }
}