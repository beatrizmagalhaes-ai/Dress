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
import javafx.scene.control.Button;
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
    @FXML private ImageView imgSapatoEquipado;
    @FXML private ImageView imgCalcaEquipada;
    @FXML private ImageView imgRoupaEquipada;
    @FXML private ImageView imgAcessorioEquipado;

    @FXML private GridPane gridItens;
    @FXML private Button btnIrParaDesfile;
    @FXML private Button btnVestidos;
    @FXML private Button btnBlusas;

    @FXML private ImageView imgSlot1;
    @FXML private ImageView imgSlot2;
    @FXML private ImageView imgSlot3;
    @FXML private ImageView imgSlot4;
    @FXML private ImageView imgSlot5;
    @FXML private ImageView imgSlot6;

    private JogadorDAO jogadorDAO = new JogadorDAO();
    private Jogador jogadorLogado;
    private List<Roupa> roupasAtuais;

    public static int rodadaAtual = 1;
    public static String temaAtual = "GALA";

    private Roupa sapatoAtual = null;
    private Roupa calcaAtual = null;
    private Roupa roupaCimaAtual = null;
    private Roupa acessorioAtual = null;

    private boolean lookSalvo = false;

    @FXML
    public void initialize() {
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

        carregarBoneco(imagemBonecoAtual);
        configurarCamadas();
        configurarSlots();
        atualizarDadosJogador();

        if ("MARCO".equalsIgnoreCase(personagemAtual)) {
            if (btnVestidos != null) btnVestidos.setText("CONJUNTOS");
            if (btnBlusas != null) btnBlusas.setText("CAMISAS");
            mostrarVestidos();
        } else {
            if (btnVestidos != null) btnVestidos.setText("VESTIDOS");
            if (btnBlusas != null) btnBlusas.setText("BLUSAS");
            mostrarVestidos();
        }
        atualizarBannerDesafio();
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

        if ("BEATRIZ".equalsIgnoreCase(personagemAtual)
                && "CALCA".equalsIgnoreCase(roupa.getCategoria())
                && caminho.contains("/vestidas/")) {
            return caminho.replaceFirst("/vestidas/", "/vestidas/beatriz/");
        }

        return caminho;
    }

    private void atualizarDadosJogador() {
        jogadorLogado = jogadorDAO.buscarPorNome(personagemAtual);
        if (jogadorLogado != null) {
            lblMoedas.setText(String.valueOf(jogadorLogado.getMoedas()));
        } else {
            lblMoedas.setText("0");
        }
    }

    private void atualizarBannerDesafio() {
        if (lblDesafioAtual == null) return;
        String rival = getNomeRival();
        lblDesafioAtual.setText("RODADA " + rodadaAtual + "/4 • TEMA: " + temaAtual + "\nRIVAL: " + rival);
        lblDesafioAtual.toFront();
    }

    private String getNomeRival() {
        switch (rodadaAtual) {
            case 1: return "Estagiária da Moda";
            case 2: return "Influencer Local";
            case 3: return "Top Model Internacional";
            default: return "BOSS FINAL: Rainha da Passarela";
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

    private void carregarCategoria(String categoria) {
        roupasAtuais = BancoDeRoupas.getRoupasPorCategoria(categoria);
        limparSlots();

        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (int i = 0; i < roupasAtuais.size() && i < 6; i++) {
            carregarImagem(slots[i], roupasAtuais.get(i).getCaminhoIcone());
        }
    }

    // --- TELAS DO BLOCO 2 ---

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
        if (roupasAtuais == null || indice >= roupasAtuais.size()) return;

        Roupa selecionada = roupasAtuais.get(indice);
        String categoria = selecionada.getCategoria().toUpperCase();

        lookSalvo = false;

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
    }

    private void limparSlots() {
        ImageView[] slots = {imgSlot1, imgSlot2, imgSlot3, imgSlot4, imgSlot5, imgSlot6};
        for (ImageView slot : slots) {
            if (slot != null) slot.setImage(null);
        }
    }

    private void carregarImagem(ImageView container, String caminho) {
        if (container == null || caminho == null || caminho.isEmpty()) return;
        try {
            InputStream is = getClass().getResourceAsStream(caminho);
            if (is != null) {
                container.setImage(new Image(is));
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagem: " + caminho);
        }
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
            System.err.println("Erro ao buscar upgrade: " + e.getMessage());
        }
        return 1;
    }

    @FXML
    private void voltarParaSelecao() throws IOException {
        App.setRoot("secondary");
    }

    @FXML
    private void salvarLook() {
        boolean temAlgumaRoupa = (sapatoAtual != null) ||
                                 (calcaAtual != null) ||
                                 (roupaCimaAtual != null) ||
                                 (acessorioAtual != null);

        if (!temAlgumaRoupa) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Look Incompleto");
            aviso.setHeaderText("Escolha pelo menos uma peça de roupa!");
            aviso.setContentText("Vista uma peça antes de salvar o look.");
            aviso.showAndWait();
            return;
        }

        int pontosPecas = 0;
        boolean acertouTema = false;
        Roupa[] pecas = {roupaCimaAtual, calcaAtual, sapatoAtual, acessorioAtual};
        for (Roupa r : pecas) {
            if (r != null) {
                pontosPecas += r.getPontosEstilo();
                if (temaAtual != null && temaAtual.equalsIgnoreCase(r.getTema())) {
                    acertouTema = true;
                }
            }
        }

        int nivelCarisma = buscarNivelUpgrade("CARISMA");
        int bonusTema = acertouTema ? 25 : 0;
        int bonusCarisma = (nivelCarisma - 1) * 15;
        int pontuacaoLook = pontosPecas + bonusTema + bonusCarisma;

        DesfileController.bonecoJogador = getImagemBonecoLimpo();
        DesfileController.roupaJogador = roupaCimaAtual;
        DesfileController.calcaJogador = calcaAtual;
        DesfileController.sapatoJogador = sapatoAtual;
        DesfileController.acessorioJogador = acessorioAtual;
        DesfileController.temaRodada = temaAtual;

        lookSalvo = true;

        Alert confirmado = new Alert(Alert.AlertType.INFORMATION);
        confirmado.setTitle("Look Salvo com Sucesso!");
        confirmado.setHeaderText("O look de " + personagemAtual + " está pronto para a passarela!");
        confirmado.setContentText(
            "Pontuação Base do Look: " + pontuacaoLook + " pts\n" +
            (acertouTema ? "• Bônus de Tema (" + temaAtual + "): +25 pts incluído!\n" : "") +
            "\nAgora clique em 'IR PARA O DESFILE' quando quiser competir!"
        );
        confirmado.showAndWait();
    }

    @FXML
    private void irParaDesfile() throws IOException {
        if (!lookSalvo) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Salve o Look Primeiro");
            aviso.setHeaderText("Você ainda não salvou seu look!");
            aviso.setContentText("Vista seu personagem e clique em 'SALVAR LOOK' antes de ir para o desfile.");
            aviso.showAndWait();
            return;
        }

        String[] temas = {"GALA", "CASUAL", "FESTA", "URBANO"};
        temaAtual = temas[new Random().nextInt(temas.length)];
        lookSalvo = false;

        App.setRoot("desfile");
    }
}