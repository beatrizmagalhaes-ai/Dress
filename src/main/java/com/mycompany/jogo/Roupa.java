package com.mycompany.jogo;

public class Roupa {
    private String id;
    private String nome;
    private String categoria;
    private String caminhoIcone;
    private String caminhoVestida;
    private int pontosEstilo;
    private String tema;

    // Construtor de 6 parâmetros (usado pelas colegas no Desfile / Calças / Acessórios)
    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontosEstilo) {
        this(id, nome, categoria, caminhoIcone, caminhoVestida, pontosEstilo, "CASUAL");
    }

    // Construtor de 7 parâmetros (usado na batalha com tema)
    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontosEstilo, String tema) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.caminhoIcone = caminhoIcone;
        this.caminhoVestida = caminhoVestida;
        this.pontosEstilo = pontosEstilo;
        this.tema = tema;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public String getCaminhoIcone() { return caminhoIcone; }
    public String getCaminhoVestida() { return caminhoVestida; }
    public int getPontosEstilo() { return pontosEstilo; }
    public String getTema() { return tema; }
}