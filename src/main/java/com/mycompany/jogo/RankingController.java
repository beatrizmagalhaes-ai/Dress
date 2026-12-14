package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.model.Jogador;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class RankingController {

    private static class LookSalvo {
        Roupa roupa;
        Roupa calca;
        Roupa sapato;
        Roupa acessorio;
    }

    private static final Map<String, Integer> moedasMemoria = new HashMap<>();
    private static final Map<String, Integer> pontosMemoria = new HashMap<>();
    private static final Map<String, LookSalvo> looksMemoria = new HashMap<>();

    public static void registrarResultadoDesfile(String nome, int moedasGanhas, int pontosGanhos,
                                                 Roupa roupa, Roupa calca, Roupa sapato, Roupa acessorio) {
        if (nome == null) return;
        String key = nome.toUpperCase();
        int moedasBase = "CELESTE".equals(key) ? 2500 : 1000;
        int pontosBase = "CELESTE".equals(key) ? 500 : 0;

        int moedasAtuais = moedasMemoria.getOrDefault(key, moedasBase);
        int pontosAtuais = pontosMemoria.getOrDefault(key, pontosBase);

        moedasMemoria.put(key, moedasAtuais + moedasGanhas);
        pontosMemoria.put(key, pontosAtuais + pontosGanhos);

        LookSalvo look = new LookSalvo();
        look.roupa = roupa;
        look.calca = calca;
        look.sapato = sapato;
        look.acessorio = acessorio;
        looksMemoria.put(key, look);
    }

    public static void registrarLookRival(String nome, int moedasGanhas, int pontosGanhos,
                                          Roupa roupa, Roupa calca, Roupa sapato) {
        if (nome == null) return;
        String key = nome.toUpperCase();
        int moedasAtuais = moedasMemoria.getOrDefault(key, 1000);
        int pontosAtuais = pontosMemoria.getOrDefault(key, 0);

        moedasMemoria.put(key, moedasAtuais + moedasGanhas);
        pontosMemoria.put(key, pontosAtuais + pontosGanhos);

        LookSalvo look = new LookSalvo();
        look.roupa = roupa;
        look.calca = calca;
        look.sapato = sapato;
        looksMemoria.put(key, look);
    }

    @FXML private StackPane rootStack;
    @FXML private Pane podioLayer;
    @FXML private Button btnVoltar;
    @FXML private Button btnExportar;

    @FXML private VBox boxPodio1;
    @FXML private Label lblNome1;
    @FXML private Label lblPontos1;
    @FXML private ImageView imgAvatar1;
    @FXML private ImageView imgSapato1;
    @FXML private ImageView imgCalca1;
    @FXML private ImageView imgRoupa1;
    @FXML private ImageView imgAcessorio1;

    @FXML private VBox boxPodio2;
    @FXML private Label lblNome2;
    @FXML private Label lblPontos2;
    @FXML private ImageView imgAvatar2;
    @FXML private ImageView imgSapato2;
    @FXML private ImageView imgCalca2;
    @FXML private ImageView imgRoupa2;
    @FXML private ImageView imgAcessorio2;

    @FXML private VBox boxPodio3;
    @FXML private Label lblNome3;
    @FXML private Label lblPontos3;
    @FXML private ImageView imgAvatar3;
    @FXML private ImageView imgSapato3;
    @FXML private ImageView imgCalca3;
    @FXML private ImageView imgRoupa3;
    @FXML private ImageView imgAcessorio3;

    @FXML private VBox boxPodio4;
    @FXML private Label lblNome4;
    @FXML private Label lblPontos4;
    @FXML private ImageView imgAvatar4;
    @FXML private ImageView imgSapato4;
    @FXML private ImageView imgCalca4;
    @FXML private ImageView imgRoupa4;
    @FXML private ImageView imgAcessorio4;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private List<Jogador> rankingAtual = new ArrayList<>();

    @FXML
    private void initialize() {
        configurarLayoutResponsivo();
        carregarDadosRanking();
        atualizarPosicoes();
    }

    private void configurarLayoutResponsivo() {
        if (rootStack == null) return;

        rootStack.widthProperty().addListener((obs, oldVal, newVal) -> atualizarPosicoes());
        rootStack.heightProperty().addListener((obs, oldVal, newVal) -> atualizarPosicoes());
    }

    private void atualizarPosicoes() {
        double w = rootStack.getWidth() > 0 ? rootStack.getWidth() : 1280.0;
        double h = rootStack.getHeight() > 0 ? rootStack.getHeight() : 720.0;

        if (btnVoltar != null) {
            btnVoltar.setLayoutX(w * 0.015);
            btnVoltar.setLayoutY(h * 0.025);
            btnVoltar.setPrefWidth(w * 0.085);
            btnVoltar.setPrefHeight(h * 0.13);
        }

        if (btnExportar != null) {
            btnExportar.setLayoutX(w * 0.85);
            btnExportar.setLayoutY(h * 0.045);
        }

        double alturaBoneco = h * 0.28;
        ImageView[][] todasCamadas = {
            {imgAvatar1, imgSapato1, imgCalca1, imgRoupa1, imgAcessorio1},
            {imgAvatar2, imgSapato2, imgCalca2, imgRoupa2, imgAcessorio2},
            {imgAvatar3, imgSapato3, imgCalca3, imgRoupa3, imgAcessorio3},
            {imgAvatar4, imgSapato4, imgCalca4, imgRoupa4, imgAcessorio4}
        };

        for (ImageView[] camadas : todasCamadas) {
            for (ImageView iv : camadas) {
                if (iv != null) {
                    iv.setFitHeight(alturaBoneco);
                }
            }
        }

        posicionarNoDegrau(boxPodio2, w * 0.23, h * 0.71);
        posicionarNoDegrau(boxPodio1, w * 0.43, h * 0.64);
        posicionarNoDegrau(boxPodio3, w * 0.62, h * 0.72);
        posicionarNoDegrau(boxPodio4, w * 0.79, h * 0.80);
    }

    private void posicionarNoDegrau(VBox box, double centroX, double baseY) {
        if (box == null) return;
        box.applyCss();
        box.layout();
        double largura = box.getBoundsInLocal().getWidth();
        double altura = box.getBoundsInLocal().getHeight();
        box.setLayoutX(centroX - (largura / 2.0));
        box.setLayoutY(baseY - altura);
    }

    private List<Jogador> montarRankingConsolidado() {
        Map<String, Jogador> mapaJogadores = new HashMap<>();

        try {
            List<Jogador> doBanco = jogadorDAO.obterRankingPorMoedas();
            if (doBanco != null) {
                for (Jogador j : doBanco) {
                    if (j.getNome() != null) {
                        mapaJogadores.put(j.getNome().toUpperCase(), j);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Aviso ao carregar ranking do banco: " + e.getMessage());
        }

        String[] todos = {"MARIANA", "BEATRIZ", "MAYARA", "MARCO", "CELESTE"};
        int[] moedasIniciais = {1000, 1000, 1000, 1000, 2500};
        int[] pontosIniciais = {0, 0, 0, 0, 500};
        List<Jogador> ranking = new ArrayList<>();

        for (int idx = 0; idx < todos.length; idx++) {
            String nome = todos[idx];
            Jogador j = mapaJogadores.getOrDefault(nome, new Jogador());
            j.setNome(nome);

            int moedasMem = moedasMemoria.getOrDefault(nome, moedasIniciais[idx]);
            int pontosMem = pontosMemoria.getOrDefault(nome, pontosIniciais[idx]);

            j.setMoedas(Math.max(j.getMoedas(), moedasMem));
            j.setPontosEstilo(Math.max(j.getPontosEstilo(), pontosMem));
            ranking.add(j);
        }

        ranking.sort((a, b) -> {
            int cmpPontos = Integer.compare(b.getPontosEstilo(), a.getPontosEstilo());
            if (cmpPontos != 0) return cmpPontos;
            return Integer.compare(b.getMoedas(), a.getMoedas());
        });

        return ranking;
    }

    private void carregarDadosRanking() {
        rankingAtual = montarRankingConsolidado();

        Label[] nomes = {lblNome1, lblNome2, lblNome3, lblNome4};
        Label[] pontos = {lblPontos1, lblPontos2, lblPontos3, lblPontos4};
        ImageView[] avatares = {imgAvatar1, imgAvatar2, imgAvatar3, imgAvatar4};
        ImageView[] sapatos = {imgSapato1, imgSapato2, imgSapato3, imgSapato4};
        ImageView[] calcas = {imgCalca1, imgCalca2, imgCalca3, imgCalca4};
        ImageView[] roupas = {imgRoupa1, imgRoupa2, imgRoupa3, imgRoupa4};
        ImageView[] acessorios = {imgAcessorio1, imgAcessorio2, imgAcessorio3, imgAcessorio4};

        for (int i = 0; i < 4 && i < rankingAtual.size(); i++) {
            Jogador j = rankingAtual.get(i);
            String nomePersonagem = j.getNome().toUpperCase();

            if (nomes[i] != null) {
                String prefixo = "CELESTE".equals(nomePersonagem) ? "👑 " : "";
                nomes[i].setText((i + 1) + "º " + prefixo + nomePersonagem);
            }
            if (pontos[i] != null) {
                pontos[i].setText(j.getMoedas() + " moedas | " + j.getPontosEstilo() + " pts");
            }

            String arquivoBoneco = "CELESTE".equals(nomePersonagem)
                    ? "bossBaseLimpa.png"
                    : nomePersonagem.toLowerCase() + "BaseLimpa.png";
            carregarImagem(avatares[i], arquivoBoneco);

            if (sapatos[i] != null) sapatos[i].setImage(null);
            if (calcas[i] != null) calcas[i].setImage(null);
            if (roupas[i] != null) roupas[i].setImage(null);
            if (acessorios[i] != null) acessorios[i].setImage(null);

            LookSalvo look = obterOuGerarLook(nomePersonagem);
            if (look.sapato != null) {
                carregarImagem(sapatos[i], DesfileController.resolverCaminho(look.sapato, nomePersonagem));
            }
            if (look.calca != null) {
                carregarImagem(calcas[i], DesfileController.resolverCaminho(look.calca, nomePersonagem));
            }
            if (look.roupa != null) {
                carregarImagem(roupas[i], DesfileController.resolverCaminho(look.roupa, nomePersonagem));
            }
            if (look.acessorio != null) {
                carregarImagem(acessorios[i], DesfileController.resolverCaminho(look.acessorio, nomePersonagem));
            }
        }
    }

    private LookSalvo obterOuGerarLook(String personagem) {
        if (personagem.equalsIgnoreCase(GameController.personagemAtual)
                && (DesfileController.roupaJogador != null || DesfileController.calcaJogador != null)) {
            LookSalvo lookAtual = new LookSalvo();
            lookAtual.roupa = DesfileController.roupaJogador;
            lookAtual.calca = DesfileController.calcaJogador;
            lookAtual.sapato = DesfileController.sapatoJogador;
            lookAtual.acessorio = DesfileController.acessorioJogador;
            looksMemoria.put(personagem, lookAtual);
            return lookAtual;
        }

        if (looksMemoria.containsKey(personagem)) {
            return looksMemoria.get(personagem);
        }

        if ("CELESTE".equalsIgnoreCase(personagem)) {
            LookSalvo lookBoss = new LookSalvo();
            lookBoss.roupa = buscarMelhorPecaValida("VESTIDO");
            lookBoss.sapato = buscarMelhorPecaValida("SAPATO");
            lookBoss.acessorio = buscarMelhorPecaValida("ACESSORIO");
            looksMemoria.put(personagem, lookBoss);
            return lookBoss;
        }

        Random random = new Random();
        LookSalvo look = new LookSalvo();
        boolean ehMarco = "MARCO".equalsIgnoreCase(personagem);

        List<Roupa> opcoesCima = new ArrayList<>();
        if (!ehMarco) {
            opcoesCima.addAll(BancoDeRoupas.getRoupasPorCategoria("VESTIDO"));
        }
        opcoesCima.addAll(BancoDeRoupas.getRoupasPorCategoria("BLUSA"));
        if (!opcoesCima.isEmpty()) {
            look.roupa = opcoesCima.get(random.nextInt(opcoesCima.size()));
        }

        if (look.roupa == null || !"VESTIDO".equalsIgnoreCase(look.roupa.getCategoria())) {
            List<Roupa> calcas = BancoDeRoupas.getRoupasPorCategoria("CALCA");
            if (!calcas.isEmpty()) {
                look.calca = calcas.get(random.nextInt(calcas.size()));
            }
        }

        List<Roupa> sapatos = BancoDeRoupas.getRoupasPorCategoria("SAPATO");
        if (!sapatos.isEmpty()) {
            look.sapato = sapatos.get(random.nextInt(sapatos.size()));
        }

        looksMemoria.put(personagem, look);
        return look;
    }

    private Roupa buscarMelhorPecaValida(String categoria) {
        List<Roupa> lista = new ArrayList<>(BancoDeRoupas.getTodasRoupasPorCategoria(categoria));
        lista.sort((a, b) -> Integer.compare(b.getPontosEstilo(), a.getPontosEstilo()));
        for (Roupa r : lista) {
            String caminho = DesfileController.resolverCaminho(r, "CELESTE");
            String formatado = caminho.startsWith("/") ? caminho : "/com/mycompany/jogo/" + caminho;
            if (getClass().getResourceAsStream(formatado) != null || getClass().getResourceAsStream(caminho) != null) {
                return r;
            }
        }
        return lista.isEmpty() ? null : lista.get(0);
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
    private void voltarParaMenu() throws IOException {
        App.setRoot("primary");
    }

    @FXML
    private void exportarRankingCSV(ActionEvent event) {
        List<Jogador> dadosParaExportar = (rankingAtual == null || rankingAtual.isEmpty())
                ? montarRankingConsolidado()
                : rankingAtual;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Ranking MBM Dress");
        fileChooser.setInitialFileName("ranking_mbm_dress.csv");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Arquivo CSV (*.csv)", "*.csv")
        );

        Window janela = (event != null && event.getSource() instanceof Node)
                ? ((Node) event.getSource()).getScene().getWindow()
                : (rootStack != null && rootStack.getScene() != null ? rootStack.getScene().getWindow() : null);

        File arquivo = fileChooser.showSaveDialog(janela);
        if (arquivo == null) {
            return; // Usuário cancelou
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            writer.println("Posicao;Nome;Moedas;PontosEstilo");
            int pos = 1;
            for (Jogador j : dadosParaExportar) {
                writer.println(pos + ";" + j.getNome() + ";" + j.getMoedas() + ";" + j.getPontosEstilo());
                pos++;
            }

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Exportação Concluída");
            alerta.setHeaderText("Ranking exportado com sucesso!");
            alerta.setContentText("Arquivo salvo em:\n" + arquivo.getAbsolutePath());
            alerta.showAndWait();
        } catch (IOException e) {
            Alert erro = new Alert(Alert.AlertType.ERROR);
            erro.setTitle("Erro ao Exportar");
            erro.setHeaderText("Não foi possível salvar o arquivo CSV.");
            erro.setContentText(e.getMessage());
            erro.showAndWait();
        }
    }
}