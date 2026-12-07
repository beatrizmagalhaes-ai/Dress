package com.mycompany.jogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class BancoDeRoupas {
    private static List<Roupa> todasAsRoupas = new ArrayList<>();

    static {
        // ================= VESTIDOS =================
        todasAsRoupas.add(new Roupa("v1", "Vestido 1", "VESTIDO", "/com/mycompany/jogo/icones/vestido1.png", "/com/mycompany/jogo/vestidas/vestido1.png", 45, "GALA"));
        todasAsRoupas.add(new Roupa("v2", "Vestido 2", "VESTIDO", "/com/mycompany/jogo/icones/vestido2.png", "/com/mycompany/jogo/vestidas/vestido2.png", 50, "FESTA"));
        todasAsRoupas.add(new Roupa("v3", "Vestido 3", "VESTIDO", "/com/mycompany/jogo/icones/vestido3.png", "/com/mycompany/jogo/vestidas/vestido3.png", 55, "GALA"));
        todasAsRoupas.add(new Roupa("v4", "Vestido 4", "VESTIDO", "/com/mycompany/jogo/icones/vestido4.png", "/com/mycompany/jogo/vestidas/vestido4.png", 60, "FESTA"));
        todasAsRoupas.add(new Roupa("v5", "Vestido 5", "VESTIDO", "/com/mycompany/jogo/icones/vestido5.png", "/com/mycompany/jogo/vestidas/vestido5.png", 70, "GALA"));
        todasAsRoupas.add(new Roupa("v6", "Vestido 6", "VESTIDO", "/com/mycompany/jogo/icones/vestido6.png", "/com/mycompany/jogo/vestidas/vestido6.png", 80, "FESTA"));

        // ================= BLUSAS =================
        todasAsRoupas.add(new Roupa("b1", "Blusa 1", "BLUSA", "/com/mycompany/jogo/icones/blusa1.png", "/com/mycompany/jogo/vestidas/blusa1.png", 40, "CASUAL"));
        todasAsRoupas.add(new Roupa("b2", "Blusa 2", "BLUSA", "/com/mycompany/jogo/icones/blusa2.png", "/com/mycompany/jogo/vestidas/blusa2.png", 45, "URBANO"));
        todasAsRoupas.add(new Roupa("b3", "Blusa 3", "BLUSA", "/com/mycompany/jogo/icones/blusa3.png", "/com/mycompany/jogo/vestidas/blusa3.png", 50, "CASUAL"));
        todasAsRoupas.add(new Roupa("b4", "Blusa 4", "BLUSA", "/com/mycompany/jogo/icones/blusa4.png", "/com/mycompany/jogo/vestidas/blusa4.png", 55, "URBANO"));
        todasAsRoupas.add(new Roupa("b5", "Blusa 5", "BLUSA", "/com/mycompany/jogo/icones/blusa5.png", "/com/mycompany/jogo/vestidas/blusa5.png", 65, "CASUAL"));
        todasAsRoupas.add(new Roupa("b6", "Blusa 6", "BLUSA", "/com/mycompany/jogo/icones/blusa6.png", "/com/mycompany/jogo/vestidas/blusa6.png", 75, "URBANO"));

        // ================= CALÇAS =================
        todasAsRoupas.add(new Roupa("c1", "Calça 1", "CALCA", "/com/mycompany/jogo/icones/calca1.png", "/com/mycompany/jogo/vestidas/calca1.png", 35, "CASUAL"));
        todasAsRoupas.add(new Roupa("c2", "Calça 2", "CALCA", "/com/mycompany/jogo/icones/calca2.png", "/com/mycompany/jogo/vestidas/calca2.png", 45, "URBANO"));
        todasAsRoupas.add(new Roupa("c3", "Calça 3", "CALCA", "/com/mycompany/jogo/icones/calca3.png", "/com/mycompany/jogo/vestidas/calca3.png", 55, "CASUAL"));
        todasAsRoupas.add(new Roupa("c4", "Calça 4", "CALCA", "/com/mycompany/jogo/icones/calca4.png", "/com/mycompany/jogo/vestidas/calca4.png", 65, "URBANO"));
        todasAsRoupas.add(new Roupa("c5", "Calça 5", "CALCA", "/com/mycompany/jogo/icones/calca5.png", "/com/mycompany/jogo/vestidas/calca5.png", 75, "FESTA"));
        todasAsRoupas.add(new Roupa("c6", "Calça 6", "CALCA", "/com/mycompany/jogo/icones/calca6.png", "/com/mycompany/jogo/vestidas/calca6.png", 90, "GALA"));
    }

    public static List<Roupa> getRoupasPorCategoria(String categoria) {
        return todasAsRoupas.stream()
                .filter(r -> r.getCategoria().equalsIgnoreCase(categoria))
                .collect(Collectors.toList());
    }

    public static Roupa getRoupaAleatoria() {
        if (todasAsRoupas.isEmpty()) return null;
        return todasAsRoupas.get(new Random().nextInt(todasAsRoupas.size()));
    }
}