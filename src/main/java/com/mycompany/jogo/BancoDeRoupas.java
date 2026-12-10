package com.mycompany.jogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class BancoDeRoupas {
    private static List<Roupa> todasAsRoupas = new ArrayList<>();

    static {
        // ================= VESTIDOS (MENINAS - INICIAIS) =================
        todasAsRoupas.add(new Roupa("v1", "Vestido 1", "VESTIDO", "/com/mycompany/jogo/icones/vestido1.png", "/com/mycompany/jogo/vestidas/vestido1.png", 40));
        todasAsRoupas.add(new Roupa("v2", "Vestido 2", "VESTIDO", "/com/mycompany/jogo/icones/vestido2.png", "/com/mycompany/jogo/vestidas/vestido2.png", 50));
        todasAsRoupas.add(new Roupa("v3", "Vestido 3", "VESTIDO", "/com/mycompany/jogo/icones/vestido3.png", "/com/mycompany/jogo/vestidas/vestido3.png", 60));
        todasAsRoupas.add(new Roupa("v4", "Vestido 4", "VESTIDO", "/com/mycompany/jogo/icones/vestido4.png", "/com/mycompany/jogo/vestidas/vestido4.png", 70));
        todasAsRoupas.add(new Roupa("v5", "Vestido 5", "VESTIDO", "/com/mycompany/jogo/icones/vestido5.png", "/com/mycompany/jogo/vestidas/vestido5.png", 80));
        todasAsRoupas.add(new Roupa("v6", "Vestido 6", "VESTIDO", "/com/mycompany/jogo/icones/vestido6.png", "/com/mycompany/jogo/vestidas/vestido6.png", 95));

        // ================= VESTIDOS (LOJA EXCLUSIVA) =================
        todasAsRoupas.add(new Roupa("v7", "Vestido Gala Luxo", "VESTIDO", "/com/mycompany/jogo/icones/vestido7.png", "/com/mycompany/jogo/vestidas/vestido7.png", 120, 80));
        todasAsRoupas.add(new Roupa("v8", "Vestido Estrela", "VESTIDO", "/com/mycompany/jogo/icones/vestido8.png", "/com/mycompany/jogo/vestidas/vestido8.png", 140, 120));
        todasAsRoupas.add(new Roupa("v9", "Vestido Real", "VESTIDO", "/com/mycompany/jogo/icones/vestido9.png", "/com/mycompany/jogo/vestidas/vestido9.png", 160, 150));

        // ================= BLUSAS (MENINAS - INICIAIS) =================
        todasAsRoupas.add(new Roupa("b1", "Blusa 1", "BLUSA", "/com/mycompany/jogo/icones/blusa1.png", "/com/mycompany/jogo/vestidas/blusa1.png", 30));
        todasAsRoupas.add(new Roupa("b2", "Blusa 2", "BLUSA", "/com/mycompany/jogo/icones/blusa2.png", "/com/mycompany/jogo/vestidas/blusa2.png", 40));
        todasAsRoupas.add(new Roupa("b3", "Blusa 3", "BLUSA", "/com/mycompany/jogo/icones/blusa3.png", "/com/mycompany/jogo/vestidas/blusa3.png", 50));
        todasAsRoupas.add(new Roupa("b4", "Blusa 4", "BLUSA", "/com/mycompany/jogo/icones/blusa4.png", "/com/mycompany/jogo/vestidas/blusa4.png", 60));
        todasAsRoupas.add(new Roupa("b5", "Blusa 5", "BLUSA", "/com/mycompany/jogo/icones/blusa5.png", "/com/mycompany/jogo/vestidas/blusa5.png", 70));
        todasAsRoupas.add(new Roupa("b6", "Blusa 6", "BLUSA", "/com/mycompany/jogo/icones/blusa6.png", "/com/mycompany/jogo/vestidas/blusa6.png", 85));

        // ================= BLUSAS (LOJA EXCLUSIVA) =================
        todasAsRoupas.add(new Roupa("b7", "Top Brilho", "BLUSA", "/com/mycompany/jogo/icones/blusa7.png", "/com/mycompany/jogo/vestidas/blusa7.png", 100, 60));
        todasAsRoupas.add(new Roupa("b8", "Blusa Glamour", "BLUSA", "/com/mycompany/jogo/icones/blusa8.png", "/com/mycompany/jogo/vestidas/blusa8.png", 115, 90));
        todasAsRoupas.add(new Roupa("b9", "Cropped VIP", "BLUSA", "/com/mycompany/jogo/icones/blusa9.png", "/com/mycompany/jogo/vestidas/blusa9.png", 130, 110));

        // ================= CALÇAS (MENINAS - INICIAIS) =================
        todasAsRoupas.add(new Roupa("c1", "Calça 1", "CALCA", "/com/mycompany/jogo/icones/calca1.png", "/com/mycompany/jogo/vestidas/calca1.png", 35));
        todasAsRoupas.add(new Roupa("c2", "Calça 2", "CALCA", "/com/mycompany/jogo/icones/calca2.png", "/com/mycompany/jogo/vestidas/calca2.png", 45));
        todasAsRoupas.add(new Roupa("c3", "Calça 3", "CALCA", "/com/mycompany/jogo/icones/calca3.png", "/com/mycompany/jogo/vestidas/calca3.png", 55));
        todasAsRoupas.add(new Roupa("c4", "Calça 4", "CALCA", "/com/mycompany/jogo/icones/calca4.png", "/com/mycompany/jogo/vestidas/calca4.png", 65));
        todasAsRoupas.add(new Roupa("c5", "Calça 5", "CALCA", "/com/mycompany/jogo/icones/calca5.png", "/com/mycompany/jogo/vestidas/calca5.png", 75));
        todasAsRoupas.add(new Roupa("c6", "Calça 6", "CALCA", "/com/mycompany/jogo/icones/calca6.png", "/com/mycompany/jogo/vestidas/calca6.png", 90));

        // ================= CALÇAS (LOJA EXCLUSIVA) =================
        todasAsRoupas.add(new Roupa("c7", "Calça Designer", "CALCA", "/com/mycompany/jogo/icones/calca7.png", "/com/mycompany/jogo/vestidas/calca7.png", 110, 70));
        todasAsRoupas.add(new Roupa("c8", "Saia Passarela", "CALCA", "/com/mycompany/jogo/icones/calca8.png", "/com/mycompany/jogo/vestidas/calca8.png", 125, 95));
        todasAsRoupas.add(new Roupa("c9", "Calça Estilista", "CALCA", "/com/mycompany/jogo/icones/calca9.png", "/com/mycompany/jogo/vestidas/calca9.png", 140, 120));

        // ================= ACESSÓRIOS (MENINAS - INICIAIS) =================
        todasAsRoupas.add(new Roupa("a1", "Acessório 1", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio1.png", "/com/mycompany/jogo/vestidas/acessorio1.png", 25));
        todasAsRoupas.add(new Roupa("a2", "Acessório 2", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio2.png", "/com/mycompany/jogo/vestidas/acessorio2.png", 35));
        todasAsRoupas.add(new Roupa("a3", "Acessório 3", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio3.png", "/com/mycompany/jogo/vestidas/acessorio3.png", 45));
        todasAsRoupas.add(new Roupa("a4", "Acessório 4", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio4.png", "/com/mycompany/jogo/vestidas/acessorio4.png", 55));
        todasAsRoupas.add(new Roupa("a5", "Acessório 5", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio5.png", "/com/mycompany/jogo/vestidas/acessorio5.png", 65));
        todasAsRoupas.add(new Roupa("a6", "Acessório 6", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio6.png", "/com/mycompany/jogo/vestidas/acessorio6.png", 75));

        // ================= ACESSÓRIOS (LOJA EXCLUSIVA) =================
        todasAsRoupas.add(new Roupa("a7", "Bolsa Grife", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio7.png", "/com/mycompany/jogo/vestidas/acessorio7.png", 95, 50));
        todasAsRoupas.add(new Roupa("a8", "Tiara Diamante", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio8.png", "/com/mycompany/jogo/vestidas/acessorio8.png", 110, 80));
        todasAsRoupas.add(new Roupa("a9", "Colar Estrela", "ACESSORIO", "/com/mycompany/jogo/icones/acessorio9.png", "/com/mycompany/jogo/vestidas/acessorio9.png", 125, 100));

        // ================= SAPATOS (MENINAS - INICIAIS) =================
        todasAsRoupas.add(new Roupa("s1", "Sapato 1", "SAPATO", "/com/mycompany/jogo/icones/sapato1.png", "/com/mycompany/jogo/vestidas/sapato1.png", 30));
        todasAsRoupas.add(new Roupa("s2", "Sapato 2", "SAPATO", "/com/mycompany/jogo/icones/sapato2.png", "/com/mycompany/jogo/vestidas/sapato2.png", 40));
        todasAsRoupas.add(new Roupa("s3", "Sapato 3", "SAPATO", "/com/mycompany/jogo/icones/sapato3.png", "/com/mycompany/jogo/vestidas/sapato3.png", 50));
        todasAsRoupas.add(new Roupa("s4", "Sapato 4", "SAPATO", "/com/mycompany/jogo/icones/sapato4.png", "/com/mycompany/jogo/vestidas/sapato4.png", 60));
        todasAsRoupas.add(new Roupa("s5", "Sapato 5", "SAPATO", "/com/mycompany/jogo/icones/sapato5.png", "/com/mycompany/jogo/vestidas/sapato5.png", 70));
        todasAsRoupas.add(new Roupa("s6", "Sapato 6", "SAPATO", "/com/mycompany/jogo/icones/sapato6.png", "/com/mycompany/jogo/vestidas/sapato6.png", 80));

        // ================= SAPATOS (LOJA EXCLUSIVA) =================
        todasAsRoupas.add(new Roupa("s7", "Salto Cristal", "SAPATO", "/com/mycompany/jogo/icones/sapato7.png", "/com/mycompany/jogo/vestidas/sapato7.png", 100, 65));
        todasAsRoupas.add(new Roupa("s8", "Bota Fashion", "SAPATO", "/com/mycompany/jogo/icones/sapato8.png", "/com/mycompany/jogo/vestidas/sapato8.png", 115, 85));
        todasAsRoupas.add(new Roupa("s9", "Sandália Ouro", "SAPATO", "/com/mycompany/jogo/icones/sapato9.png", "/com/mycompany/jogo/vestidas/sapato9.png", 130, 110));

        // ================= MARCO: CONJUNTOS (INICIAIS + LOJA) =================
        todasAsRoupas.add(new Roupa("cm1", "Conjunto Marco 1", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto1.png", "/com/mycompany/jogo/vestidas/marco/conjunto1.png", 50));
        todasAsRoupas.add(new Roupa("cm2", "Conjunto Marco 2", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto2.png", "/com/mycompany/jogo/vestidas/marco/conjunto2.png", 60));
        todasAsRoupas.add(new Roupa("cm3", "Conjunto Marco 3", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto3.png", "/com/mycompany/jogo/vestidas/marco/conjunto3.png", 70));
        todasAsRoupas.add(new Roupa("cm4", "Conjunto Marco 4", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto4.png", "/com/mycompany/jogo/vestidas/marco/conjunto4.png", 80));
        todasAsRoupas.add(new Roupa("cm5", "Conjunto Marco 5", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto5.png", "/com/mycompany/jogo/vestidas/marco/conjunto5.png", 90));
        todasAsRoupas.add(new Roupa("cm6", "Conjunto Marco 6", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto6.png", "/com/mycompany/jogo/vestidas/marco/conjunto6.png", 100));
        todasAsRoupas.add(new Roupa("cm7", "Smoking Gala", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto7.png", "/com/mycompany/jogo/vestidas/marco/conjunto7.png", 130, 90));
        todasAsRoupas.add(new Roupa("cm8", "Terno VIP", "CONJUNTO_M", "/com/mycompany/jogo/icones/marco/conjunto8.png", "/com/mycompany/jogo/vestidas/marco/conjunto8.png", 150, 130));

        // ================= MARCO: CAMISAS (INICIAIS + LOJA) =================
        todasAsRoupas.add(new Roupa("bm1", "Camisa Marco 1", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa1.png", "/com/mycompany/jogo/vestidas/marco/camisa1.png", 35));
        todasAsRoupas.add(new Roupa("bm2", "Camisa Marco 2", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa2.png", "/com/mycompany/jogo/vestidas/marco/camisa2.png", 45));
        todasAsRoupas.add(new Roupa("bm3", "Camisa Marco 3", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa3.png", "/com/mycompany/jogo/vestidas/marco/camisa3.png", 55));
        todasAsRoupas.add(new Roupa("bm4", "Camisa Marco 4", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa4.png", "/com/mycompany/jogo/vestidas/marco/camisa4.png", 65));
        todasAsRoupas.add(new Roupa("bm5", "Camisa Marco 5", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa5.png", "/com/mycompany/jogo/vestidas/marco/camisa5.png", 75));
        todasAsRoupas.add(new Roupa("bm6", "Camisa Marco 6", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa6.png", "/com/mycompany/jogo/vestidas/marco/camisa6.png", 85));
        todasAsRoupas.add(new Roupa("bm7", "Jaqueta Couro", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa7.png", "/com/mycompany/jogo/vestidas/marco/camisa7.png", 110, 70));
        todasAsRoupas.add(new Roupa("bm8", "Camisa Social Luxo", "CAMISA_M", "/com/mycompany/jogo/icones/marco/camisa8.png", "/com/mycompany/jogo/vestidas/marco/camisa8.png", 125, 95));

        // ================= MARCO: CALÇAS (INICIAIS + LOJA) =================
        todasAsRoupas.add(new Roupa("cam1", "Calça Marco 1", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca1.png", "/com/mycompany/jogo/vestidas/marco/calca1.png", 40));
        todasAsRoupas.add(new Roupa("cam2", "Calça Marco 2", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca2.png", "/com/mycompany/jogo/vestidas/marco/calca2.png", 50));
        todasAsRoupas.add(new Roupa("cam3", "Calça Marco 3", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca3.png", "/com/mycompany/jogo/vestidas/marco/calca3.png", 60));
        todasAsRoupas.add(new Roupa("cam4", "Calça Marco 4", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca4.png", "/com/mycompany/jogo/vestidas/marco/calca4.png", 70));
        todasAsRoupas.add(new Roupa("cam5", "Calça Marco 5", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca5.png", "/com/mycompany/jogo/vestidas/marco/calca5.png", 80));
        todasAsRoupas.add(new Roupa("cam6", "Calça Marco 6", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca6.png", "/com/mycompany/jogo/vestidas/marco/calca6.png", 90));
        todasAsRoupas.add(new Roupa("cam7", "Calça Alfaiataria", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca7.png", "/com/mycompany/jogo/vestidas/marco/calca7.png", 115, 75));
        todasAsRoupas.add(new Roupa("cam8", "Calça Street VIP", "CALCA_M", "/com/mycompany/jogo/icones/marco/calca8.png", "/com/mycompany/jogo/vestidas/marco/calca8.png", 130, 100));

        // ================= MARCO: ACESSÓRIOS (INICIAIS + LOJA) =================
        todasAsRoupas.add(new Roupa("am1", "Acessório Marco 1", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio1.png", "/com/mycompany/jogo/vestidas/marco/acessorio1.png", 30));
        todasAsRoupas.add(new Roupa("am2", "Acessório Marco 2", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio2.png", "/com/mycompany/jogo/vestidas/marco/acessorio2.png", 40));
        todasAsRoupas.add(new Roupa("am3", "Acessório Marco 3", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio3.png", "/com/mycompany/jogo/vestidas/marco/acessorio3.png", 50));
        todasAsRoupas.add(new Roupa("am4", "Acessório Marco 4", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio4.png", "/com/mycompany/jogo/vestidas/marco/acessorio4.png", 60));
        todasAsRoupas.add(new Roupa("am5", "Acessório Marco 5", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio5.png", "/com/mycompany/jogo/vestidas/marco/acessorio5.png", 70));
        todasAsRoupas.add(new Roupa("am6", "Acessório Marco 6", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio6.png", "/com/mycompany/jogo/vestidas/marco/acessorio6.png", 80));
        todasAsRoupas.add(new Roupa("am7", "Relógio Ouro", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio7.png", "/com/mycompany/jogo/vestidas/marco/acessorio7.png", 105, 60));
        todasAsRoupas.add(new Roupa("am8", "Óculos Grife", "ACESSORIO_M", "/com/mycompany/jogo/icones/marco/acessorio8.png", "/com/mycompany/jogo/vestidas/marco/acessorio8.png", 120, 85));

        // ================= MARCO: SAPATOS / TÊNIS (INICIAIS + LOJA) =================
        todasAsRoupas.add(new Roupa("sm1", "Sapato Marco 1", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato1.png", "/com/mycompany/jogo/vestidas/marco/sapato1.png", 35));
        todasAsRoupas.add(new Roupa("sm2", "Sapato Marco 2", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato2.png", "/com/mycompany/jogo/vestidas/marco/sapato2.png", 45));
        todasAsRoupas.add(new Roupa("sm3", "Sapato Marco 3", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato3.png", "/com/mycompany/jogo/vestidas/marco/sapato3.png", 55));
        todasAsRoupas.add(new Roupa("sm4", "Sapato Marco 4", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato4.png", "/com/mycompany/jogo/vestidas/marco/sapato4.png", 65));
        todasAsRoupas.add(new Roupa("sm5", "Sapato Marco 5", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato5.png", "/com/mycompany/jogo/vestidas/marco/sapato5.png", 75));
        todasAsRoupas.add(new Roupa("sm6", "Sapato Marco 6", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato6.png", "/com/mycompany/jogo/vestidas/marco/sapato6.png", 85));
        todasAsRoupas.add(new Roupa("sm7", "Tênis Edição Limitada", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato7.png", "/com/mycompany/jogo/vestidas/marco/sapato7.png", 110, 70));
        todasAsRoupas.add(new Roupa("sm8", "Sapato Social VIP", "SAPATO_M", "/com/mycompany/jogo/icones/marco/sapato8.png", "/com/mycompany/jogo/vestidas/marco/sapato8.png", 125, 95));
    }

    // Retorna apenas as roupas que o jogador JÁ POSSUI (grátis ou compradas na loja)
    public static List<Roupa> getRoupasPorCategoria(String categoria) {
        return todasAsRoupas.stream()
                .filter(r -> r.getCategoria().equalsIgnoreCase(categoria) && r.isComprada())
                .collect(Collectors.toList());
    }

    // Retorna os itens exclusivos da LOJA para aquela categoria
    public static List<Roupa> getRoupasLojaPorCategoria(String categoria) {
        return todasAsRoupas.stream()
                .filter(r -> r.getCategoria().equalsIgnoreCase(categoria) && r.getPreco() > 0)
                .collect(Collectors.toList());
    }

    public static Roupa getRoupaAleatoria() {
        if (todasAsRoupas.isEmpty()) return null;
        return todasAsRoupas.get(new Random().nextInt(todasAsRoupas.size()));
    }
}