package com.mycompany.jogo;

import com.mycompany.jogo.dao.JogadorDAO;
import com.mycompany.jogo.model.Jogador;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameController {

    public static String personagemAtual = "MAYARA";
    public static String fundoAtual = "fundoMayara.png";
    public static String imagemBonecoAtual = "mayaraBase.png";
    public static int rodadaAtual = 1;
    public static Roupa roupaVindaDoInventario = null;
    public static int moedasGlobais = -1;

    // Guarda o look vestido/salvo e o saldo em memória de cada personagem
    private static final Map<String, Roupa[]> looksPorPersonagem = new HashMap<>();
    public static final Map<String, Integer> saldoEmMemoria = new HashMap<>();

    @FXML private AnchorPane gamePane;
    @FXML private Button btnVoltar;
    @FXML private Label lblMoedas;

    // Botões das abas
    @FXML private Button btnVestidos;
    @FXML private Button btnBlusas;
    @FXML private Button btnCalcas;
    @FXML private Button btnAcessorios;
    @FXML private Button btnSapatos;
    @FXML private Button btnSairLoja;
    @FXML private Button btnSalvarLook;
    @FXML private Button btnDesfile;

    // Camadas do personagem (da mais baixa para a mais alta)
    @FXML private ImageView imgPersonagem;
    @FXML private ImageView imgSapatoEquipado;
    @FXML private ImageView imgCalcaEquipada;
    @FXML private ImageView imgRoupaEquipada;      // Blusas, Camisas, Vestidos e Conjuntos
    @FXML private ImageView imgAcessorioEquipado;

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
    private String categoriaAtual = "";
    private int paginaCategoria = 0;

    // Controle do que está vestido em cada camada
    private Roupa sapatoAtual = null;
    private Roupa calcaAtual = null;
    private Roupa roupaCimaAtual = null; // Blusa, Camisa, Vestido ou Conjunto
    private Roupa acessorioAtual = null;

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

        // 2. Ajusta os nomes das abas se for o Marco
        configurarNomesAbas();

        // 3. Carrega a imagem inicial do boneco (com roupa inicial)
        carregarBoneco(imagemBonecoAtual);

        // 4. Garante a ordem das camadas e proporção
        configurarCamadas();
        configurarSlots();

        // 5. Atualiza dados do banco ou memória
        atualizarDadosJogador();

        // 6. Inicia na primeira aba (Vestidos para meninas / Conjuntos para o Marco)
        categoriaAtual = "";
        mostrarVestidos();

        // 7. Restaura o look que já estava vestido/salvo neste personagem
        restaurarLookSalvo();

        // 8. Se veio uma peça clicada do Inventário, veste automaticamente por cima
        if (roupaVindaDoInventario != null) {
            Roupa peca = roupaVindaDoInventario;
            roupaVindaDoInventario = null;
            vestirPecaEspecifica(peca);
        }

        // 9. Se veio da tela do Boss para trocar o look, destaca o botão para voltar direto à Final
        if (FinalController.modoBossAtivo && btnDesfile != null) {
            btnDesfile.setText("👑 DESFILE BOSS");
        }

        // 10. Responsividade automática para qualquer resolução de janela
        gamePane.widthProperty().addListener((obs, o, n) -> reposicionarElementos());
        gamePane.heightProperty().addListener((obs, o, n) -> reposicionarElementos());
        Platform.runLater(this::reposicionarElementos);
    }

    private void salvarLookEmMemoria() {
        String chave = personagemAtual.toUpperCase();
        looksPorPersonagem.put(chave, new Roupa[]{sapatoAtual, calcaAtual, roupaCimaAtual, acessorioAtual});
        prepararDadosDesfile();
    }

    private void restaurarLookSalvo() {
        String chave = personagemAtual.toUpperCase();
        Roupa[] salvo = looksPorPersonagem.get(chave);
        if (salvo == null) return;

        sapatoAtual = salvo[0];
        calcaAtual = salvo[1];
        roupaCimaAtual = salvo[2];
        acessorioAtual = salvo[3];

        if (sapatoAtual != null) {
            carregarImagem(imgSapatoEquipado, resolverCaminhoVestida(sapatoAtual));
        }
        if (calcaAtual != null) {
            carregarImagem(imgCalcaEquipada, resolverCaminhoVestida(calcaAtual));
        }
        if (roupaCimaAtual != null) {
            carregarImagem(imgRoupaEquipada, resolverCaminhoVestida(roupaCimaAtual));
        }
        if (acessorioAtual != null) {
            carregarImagem(imgAcessorioEquipado, resolverCaminhoVestida(acessorioAtual));
        }

        atualizarEstadoCorpoBase();
        configurarCamadas();
    }

    private void reposicionarElementos() {
        double w = gamePane.getWidth();
        double h = gamePane.getHeight();
        if (w <= 0 || h <= 0) return;

        // 1. Botão Voltar (seta rosa no canto superior esquerdo)
        if (btnVoltar != null) {
            btnVoltar.setLayoutX(w * 0.040);
            btnVoltar.setLayoutY(h * 0.055);
            btnVoltar.setPrefWidth(w * 0.095);
            btnVoltar.setPrefHeight(h * 0.125);
        }

        // 2. Contador de Moedas (subido levemente e em rosa vibrante)
        if (lblMoedas != null) {
            lblMoedas.setLayoutX(w * 0.785);
            lblMoedas.setLayoutY(h * 0.068);
            lblMoedas.setPrefWidth(w * 0.150);
            lblMoedas.setPrefHeight(h * 0.075);
            lblMoedas.setStyle(String.format(
                "-fx-font-size: %.1fpx; -fx-alignment: center; -fx-text-fill: #FF70B8; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, #3D1A00, 3, 0.8, 0, 1);",
                Math.max(14, w * 0.024)
            ));
        }

        // 3. Boneco ancorado pelos pés no centro do pedestal rosa em qualquer tamanho de janela
        double maxW = w * 0.240;
        double maxH = h * 0.560;
        double centroPedestalX = w * 0.220;
        double basePedestalY = h * 0.905;

        double realW = maxW;
        double realH = maxH;
        if (imgPersonagem != null && imgPersonagem.getImage() != null && imgPersonagem.getImage().getHeight() > 0) {
            double ratio = imgPersonagem.getImage().getWidth() / imgPersonagem.getImage().getHeight();
            realW = Math.min(maxW, maxH * ratio);
            realH = realW / ratio;
        }

        double bonecoX = centroPedestalX - (realW / 2.0);
        double bonecoY = basePedestalY - realH;

        ImageView[] camadas = {
            imgPersonagem, imgSapatoEquipado, imgCalcaEquipada, imgRoupaEquipada, imgAcessorioEquipado
        };
        for (ImageView camada : camadas) {
            if (camada != null) {
                camada.setLayoutX(bonecoX);
                camada.setLayoutY(bonecoY);
                camada.setFitWidth(realW);
                camada.setFitHeight(realH);
            }
        }

        // 4. As 6 Abas do Guarda-Roupa (centralizadas verticalmente dentro das 6 pílulas superiores)
        Button[] abas = {btnVestidos, btnBlusas, btnCalcas, btnAcessorios, btnSapatos, btnSairLoja};
        double[] abasX = {0.420, 0.506, 0.592, 0.678, 0.764, 0.850};
        double abaY = h * 0.244;
        double abaW = w * 0.080;
        double abaH = h * 0.058;
        double fonteAba = Math.max(7, w * 0.0085);
        String estiloAba = String.format(
            "-fx-font-size: %.1fpx; -fx-padding: 0 2px 0 2px; -fx-alignment: center;",
            fonteAba
        );

        for (int i = 0; i < abas.length; i++) {
            if (abas[i] != null) {
                abas[i].setLayoutX(w * abasX[i]);
                abas[i].setLayoutY(abaY);
                abas[i].setPrefWidth(abaW);
                abas[i].setPrefHeight(abaH);
                abas[i].setStyle(estiloAba);
            }
        }

        // 5. Os 6 Slots do Guarda-Roupa (2 linhas x 3 colunas dentro das molduras douradas)
        List<Button> botoesSlot = new ArrayList<>();
        for (Node node : gamePane.getChildren()) {
            if (node instanceof Button && node.getStyleClass().contains("slot-btn")) {
                botoesSlot.add((Button) node);
            }
        }

        double[] colsX = {0.422, 0.595, 0.768};
        double[] rowsY = {0.355, 0.590};
        double slotW = w * 0.162;
        double slotH = h * 0.215;

        ImageView[] imgsSlot = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (int i = 0; i < botoesSlot.size() && i < 6; i++) {
            int col = i % 3;
            int row = i / 3;
            Button b = botoesSlot.get(i);
            b.setLayoutX(w * colsX[col]);
            b.setLayoutY(h * rowsY[row]);
            b.setPrefWidth(slotW);
            b.setPrefHeight(slotH);
            b.setStyle("-fx-padding: 0;");

            if (imgsSlot[i] != null) {
                imgsSlot[i].setFitWidth(slotW * 0.82);
                imgsSlot[i].setFitHeight(slotH * 0.85);
            }
        }

        // 6. Botões SALVAR LOOK e IR PARA DESFILE bem juntinhos dentro da caixinha rosa
        double fonteInferior = Math.max(9, w * 0.0115);
        String estiloInferior = String.format(
            "-fx-font-size: %.1fpx; -fx-padding: 0 4px 0 4px; -fx-alignment: center;",
            fonteInferior
        );

        if (btnSalvarLook != null) {
            btnSalvarLook.setLayoutX(w * 0.532);
            btnSalvarLook.setLayoutY(h * 0.844);
            btnSalvarLook.setPrefWidth(w * 0.142);
            btnSalvarLook.setPrefHeight(h * 0.068);
            btnSalvarLook.setStyle(estiloInferior);
        }

        if (btnDesfile != null) {
            btnDesfile.setLayoutX(w * 0.680);
            btnDesfile.setLayoutY(h * 0.844);
            btnDesfile.setPrefWidth(w * 0.145);
            btnDesfile.setPrefHeight(h * 0.068);
            btnDesfile.setStyle(estiloInferior);
        }
    }

    private void configurarNomesAbas() {
        if ("MARCO".equalsIgnoreCase(personagemAtual)) {
            if (btnVestidos != null) btnVestidos.setText("CONJUNTOS");
            if (btnBlusas != null) btnBlusas.setText("CAMISAS");
            if (btnCalcas != null) btnCalcas.setText("CALÇAS");
            if (btnAcessorios != null) btnAcessorios.setText("ACESSÓRIOS");
            if (btnSapatos != null) btnSapatos.setText("TÊNIS");
        } else {
            if (btnVestidos != null) btnVestidos.setText("VESTIDOS");
            if (btnBlusas != null) btnBlusas.setText("BLUSAS");
            if (btnCalcas != null) btnCalcas.setText("CALÇAS");
            if (btnAcessorios != null) btnAcessorios.setText("ACESSÓRIOS");
            if (btnSapatos != null) btnSapatos.setText("SAPATOS");
        }
    }

    private void configurarCamadas() {
        ImageView[] camadas = {
            imgPersonagem,
            imgSapatoEquipado,
            imgCalcaEquipada,
            imgRoupaEquipada,
            imgAcessorioEquipado
        };

        for (ImageView camada : camadas) {
            if (camada != null) {
                camada.setPreserveRatio(true);
                camada.toFront();
            }
        }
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

    private void carregarBoneco(String nomeArquivo) {
        if (nomeArquivo != null && !nomeArquivo.isEmpty()) {
            try {
                InputStream is = getClass().getResourceAsStream(nomeArquivo);
                if (is != null) {
                    Image boneco = new Image(is);
                    imgPersonagem.setImage(boneco);
                    imgPersonagem.setPreserveRatio(true);
                    imgPersonagem.setScaleX(1.0);
                    imgPersonagem.setScaleY(1.0);
                    imgPersonagem.setTranslateX(0.0);
                    imgPersonagem.setTranslateY(0.0);
                    reposicionarElementos();
                } else {
                    System.err.println("Aviso: Imagem do boneco não encontrada: " + nomeArquivo);
                }
            } catch (Exception e) {
                System.err.println("Erro ao carregar boneco: " + nomeArquivo);
            }
        }
    }

    private String getImagemBonecoLimpo() {
        if (imagemBonecoAtual != null && imagemBonecoAtual.endsWith(".png")) {
            return imagemBonecoAtual.replace(".png", "Limpa.png");
        }
        return imagemBonecoAtual;
    }

    private void atualizarEstadoCorpoBase() {
        boolean temAlgumaRoupa = (sapatoAtual != null) ||
                                 (calcaAtual != null) ||
                                 (roupaCimaAtual != null) ||
                                 (acessorioAtual != null);

        if (temAlgumaRoupa) {
            carregarBoneco(getImagemBonecoLimpo());
        } else {
            carregarBoneco(imagemBonecoAtual);
        }
    }

    private String resolverCaminhoVestida(Roupa roupa) {
        String caminho = roupa.getCaminhoVestida();

        if ("MARCO".equalsIgnoreCase(personagemAtual)
                && caminho.contains("/vestidas/")
                && !caminho.contains("/vestidas/marco/")) {
            return caminho.replaceFirst("/vestidas/", "/vestidas/marco/");
        }

        if ("BEATRIZ".equalsIgnoreCase(personagemAtual)
                && ("CALCA".equalsIgnoreCase(roupa.getCategoria()) || "SAPATO".equalsIgnoreCase(roupa.getCategoria()))
                && caminho.contains("/vestidas/")
                && !caminho.contains("/vestidas/beatriz/")) {
            return caminho.replaceFirst("/vestidas/", "/vestidas/beatriz/");
        }

        return caminho;
    }

    private void atualizarDadosJogador() {
        String chave = personagemAtual.toUpperCase();
        try {
            jogadorLogado = jogadorDAO.buscarPorNome(chave);
        } catch (Exception e) {
            System.err.println("Aviso ao buscar jogador: " + e.getMessage());
        }

        int saldoAtual;
        if (moedasGlobais >= 0) {
            saldoAtual = moedasGlobais;
            if (jogadorLogado != null) {
                jogadorLogado.setMoedas(saldoAtual);
            }
        } else if (jogadorLogado != null) {
            saldoAtual = (jogadorLogado.getMoedas() == 0) ? 1000 : jogadorLogado.getMoedas();
            jogadorLogado.setMoedas(saldoAtual);
        } else {
            saldoAtual = saldoEmMemoria.getOrDefault(chave, 1000);
        }

        moedasGlobais = saldoAtual;
        saldoEmMemoria.put(chave, saldoAtual);
        if (lblMoedas != null) {
            lblMoedas.setText(String.valueOf(saldoAtual));
        }
    }

    // --- FILTROS DE CATEGORIA ---

    @FXML
    private void mostrarVestidos() {
        if ("MARCO".equalsIgnoreCase(personagemAtual)) {
            carregarCategoria("CONJUNTO_M");
        } else {
            carregarCategoria("VESTIDO");
        }
    }

    @FXML
    private void mostrarBlusas() {
        if ("MARCO".equalsIgnoreCase(personagemAtual)) {
            carregarCategoria("CAMISA_M");
        } else {
            carregarCategoria("BLUSA");
        }
    }

    @FXML
    private void mostrarCalcas() {
        if ("MARCO".equalsIgnoreCase(personagemAtual)) {
            carregarCategoria("CALCA_M");
        } else {
            carregarCategoria("CALCA");
        }
    }

    @FXML
    private void mostrarAcessorios() {
        if ("MARCO".equalsIgnoreCase(personagemAtual)) {
            carregarCategoria("ACESSORIO_M");
        } else {
            carregarCategoria("ACESSORIO");
        }
    }

    @FXML
    private void mostrarSapatos() {
        if ("MARCO".equalsIgnoreCase(personagemAtual)) {
            carregarCategoria("SAPATO_M");
        } else {
            carregarCategoria("SAPATO");
        }
    }

    @FXML
    private void sairOuAbrirLoja() throws IOException {
        salvarLookEmMemoria();
        App.setRoot("loja");
    }

    private void carregarCategoria(String categoria) {
        List<Roupa> todasDaCategoria = BancoDeRoupas.getRoupasPorCategoria(categoria);

        if (categoria.equalsIgnoreCase(categoriaAtual) && todasDaCategoria.size() > 6) {
            int totalPaginas = (int) Math.ceil(todasDaCategoria.size() / 6.0);
            paginaCategoria = (paginaCategoria + 1) % totalPaginas;
        } else {
            categoriaAtual = categoria;
            paginaCategoria = 0;
        }

        int inicio = paginaCategoria * 6;
        int fim = Math.min(inicio + 6, todasDaCategoria.size());
        roupasAtuais = (inicio < todasDaCategoria.size())
                ? todasDaCategoria.subList(inicio, fim)
                : new ArrayList<>();

        limparSlots();

        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (int i = 0; i < roupasAtuais.size() && i < 6; i++) {
            carregarIconeSlot(slots[i], roupasAtuais.get(i).getCaminhoIcone());
        }
    }

    private void carregarIconeSlot(ImageView container, String caminho) {
        if (container == null || caminho == null || caminho.isEmpty()) return;

        try {
            InputStream is = getClass().getResourceAsStream(caminho);
            if (is == null) {
                System.err.println("Aviso: Imagem ainda não adicionada: " + caminho);
                return;
            }
            Image img = new Image(is);
            container.setImage(img);
            container.setViewport(calcularAreaVisivel(img));
        } catch (Exception e) {
            System.err.println("Erro ao carregar ícone: " + caminho);
        }
    }

    private Rectangle2D calcularAreaVisivel(Image img) {
        PixelReader reader = img.getPixelReader();
        int width = (int) img.getWidth();
        int height = (int) img.getHeight();
        if (reader == null || width <= 0 || height <= 0) {
            return new Rectangle2D(0, 0, Math.max(1, width), Math.max(1, height));
        }

        int minX = width;
        int minY = height;
        int maxX = 0;
        int maxY = 0;
        boolean encontrouPixel = false;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int alpha = (reader.getArgb(x, y) >>> 24) & 0xff;
                if (alpha > 15) {
                    encontrouPixel = true;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (!encontrouPixel) {
            return new Rectangle2D(0, 0, width, height);
        }

        int margem = 6;
        minX = Math.max(0, minX - margem);
        minY = Math.max(0, minY - margem);
        maxX = Math.min(width - 1, maxX + margem);
        maxY = Math.min(height - 1, maxY + margem);

        return new Rectangle2D(minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);
    }

    // --- CLIQUE NAS CAIXINHAS DO GUARDA-ROUPA ---

    @FXML private void equiparSlot1() { vestirRoupa(0); }
    @FXML private void equiparSlot2() { vestirRoupa(1); }
    @FXML private void equiparSlot3() { vestirRoupa(2); }
    @FXML private void equiparSlot4() { vestirRoupa(3); }
    @FXML private void equiparSlot5() { vestirRoupa(4); }
    @FXML private void equiparSlot6() { vestirRoupa(5); }

    private void vestirRoupa(int indice) {
        if (roupasAtuais == null || indice >= roupasAtuais.size()) return;
        vestirPecaEspecifica(roupasAtuais.get(indice));
    }

    private void vestirPecaEspecifica(Roupa selecionada) {
        if (selecionada == null) return;
        String categoria = selecionada.getCategoria().toUpperCase();

        switch (categoria) {
            case "SAPATO":
            case "SAPATO_M":
                if (sapatoAtual != null && sapatoAtual.getId().equals(selecionada.getId())) {
                    sapatoAtual = null;
                    if (imgSapatoEquipado != null) imgSapatoEquipado.setImage(null);
                } else {
                    sapatoAtual = selecionada;
                    carregarImagem(imgSapatoEquipado, resolverCaminhoVestida(selecionada));
                }
                break;

            case "CALCA":
            case "CALCA_M":
                if (calcaAtual != null && calcaAtual.getId().equals(selecionada.getId())) {
                    calcaAtual = null;
                    if (imgCalcaEquipada != null) imgCalcaEquipada.setImage(null);
                } else {
                    if (roupaCimaAtual != null &&
                            ("VESTIDO".equalsIgnoreCase(roupaCimaAtual.getCategoria()) ||
                             "CONJUNTO_M".equalsIgnoreCase(roupaCimaAtual.getCategoria()))) {
                        roupaCimaAtual = null;
                        if (imgRoupaEquipada != null) imgRoupaEquipada.setImage(null);
                    }
                    calcaAtual = selecionada;
                    carregarImagem(imgCalcaEquipada, resolverCaminhoVestida(selecionada));
                }
                break;

            case "BLUSA":
            case "CAMISA_M":
                if (roupaCimaAtual != null && roupaCimaAtual.getId().equals(selecionada.getId())) {
                    roupaCimaAtual = null;
                    if (imgRoupaEquipada != null) imgRoupaEquipada.setImage(null);
                } else {
                    roupaCimaAtual = selecionada;
                    carregarImagem(imgRoupaEquipada, resolverCaminhoVestida(selecionada));
                }
                break;

            case "VESTIDO":
            case "CONJUNTO_M":
                if (roupaCimaAtual != null && roupaCimaAtual.getId().equals(selecionada.getId())) {
                    roupaCimaAtual = null;
                    if (imgRoupaEquipada != null) imgRoupaEquipada.setImage(null);
                } else {
                    calcaAtual = null;
                    if (imgCalcaEquipada != null) imgCalcaEquipada.setImage(null);

                    roupaCimaAtual = selecionada;
                    carregarImagem(imgRoupaEquipada, resolverCaminhoVestida(selecionada));
                }
                break;

            case "ACESSORIO":
            case "ACESSORIO_M":
                if (acessorioAtual != null && acessorioAtual.getId().equals(selecionada.getId())) {
                    acessorioAtual = null;
                    if (imgAcessorioEquipado != null) imgAcessorioEquipado.setImage(null);
                } else {
                    acessorioAtual = selecionada;
                    carregarImagem(imgAcessorioEquipado, resolverCaminhoVestida(selecionada));
                }
                break;
        }

        atualizarEstadoCorpoBase();
        configurarCamadas();
        salvarLookEmMemoria();
    }

    private void limparSlots() {
        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (ImageView slot : slots) {
            if (slot != null) {
                slot.setImage(null);
                slot.setViewport(null);
            }
        }
    }

    private void carregarImagem(ImageView container, String caminho) {
        if (container == null || caminho == null || caminho.isEmpty()) return;

        try {
            InputStream is = getClass().getResourceAsStream(caminho);
            if (is == null) {
                System.err.println("Aviso: Imagem ainda não adicionada: " + caminho);
            } else {
                container.setImage(new Image(is));
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagem: " + caminho);
        }
    }

    @FXML
    private void voltarParaSelecao() throws IOException {
        FinalController.modoBossAtivo = false;
        salvarLookEmMemoria();
        App.setRoot("secondary");
    }

    private void prepararDadosDesfile() {
        boolean temAlgumaRoupa = (sapatoAtual != null) ||
                                 (calcaAtual != null) ||
                                 (roupaCimaAtual != null) ||
                                 (acessorioAtual != null);

        String[] temas = {"GALA", "PRAIA", "URBANO", "FESTA"};
        int idx = Math.max(0, Math.min(rodadaAtual - 1, 3));

        DesfileController.bonecoJogador = temAlgumaRoupa ? getImagemBonecoLimpo() : imagemBonecoAtual;
        DesfileController.roupaJogador = roupaCimaAtual;
        DesfileController.calcaJogador = calcaAtual;
        DesfileController.sapatoJogador = sapatoAtual;
        DesfileController.acessorioJogador = acessorioAtual;
        DesfileController.temaRodada = temas[idx];
    }

    @FXML
    private void salvarLook() {
        salvarLookEmMemoria();
        String chave = personagemAtual.toUpperCase();

        int pontosLook = 0;
        int pecasVestidas = 0;
        Roupa[] pecas = {sapatoAtual, calcaAtual, roupaCimaAtual, acessorioAtual};
        for (Roupa r : pecas) {
            if (r != null) {
                pontosLook += r.getPontosEstilo();
                pecasVestidas++;
            }
        }

        int moedasGanhas = (pecasVestidas > 0) ? Math.max(50, pontosLook / 2) : 0;

        if (moedasGanhas > 0) {
            int saldoAnterior = (moedasGlobais >= 0)
                    ? moedasGlobais
                    : ((jogadorLogado != null) ? jogadorLogado.getMoedas() : saldoEmMemoria.getOrDefault(chave, 1000));

            int novoSaldo = saldoAnterior + moedasGanhas;
            moedasGlobais = novoSaldo;
            saldoEmMemoria.put(chave, novoSaldo);
            if (lblMoedas != null) {
                lblMoedas.setText(String.valueOf(novoSaldo));
            }

            if (jogadorLogado != null) {
                int novosPontos = jogadorLogado.getPontosEstilo() + pontosLook;
                jogadorLogado.setMoedas(novoSaldo);
                jogadorLogado.setPontosEstilo(novosPontos);

                try {
                    jogadorDAO.atualizarRecompensaDesfile(
                        jogadorLogado.getId(),
                        jogadorLogado.getNome(),
                        novoSaldo,
                        novosPontos,
                        pontosLook,
                        moedasGanhas
                    );
                } catch (Exception e) {
                    System.err.println("Aviso ao salvar moedas do look no banco: " + e.getMessage());
                }
            }
        }

        if (btnSalvarLook != null) {
            String textoOriginal = btnSalvarLook.getText();
            btnSalvarLook.setText(moedasGanhas > 0 ? "+" + moedasGanhas + " MOEDAS! ✔" : "LOOK SALVO! ✔");
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(e -> btnSalvarLook.setText(textoOriginal));
            pause.play();
        }
    }

    @FXML
    private void irParaDesfile() throws IOException {
        salvarLookEmMemoria();
        if (FinalController.modoBossAtivo) {
            FinalController.modoBossAtivo = false;
            App.setRoot("final");
        } else {
            App.setRoot("desfile");
        }
    }
}