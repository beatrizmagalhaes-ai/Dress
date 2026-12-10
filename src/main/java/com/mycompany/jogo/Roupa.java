package com.mycompany.jogo;

public class Roupa {
    private String id;
    private String nome;
    private String categoria;
    private String caminhoIcone;
    private String caminhoVestida;
    private int pontos;
    private String tema;

    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontos) {
        this(id, nome, categoria, caminhoIcone, caminhoVestida, pontos, "GERAL");
    }

    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontos, String tema) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.caminhoIcone = caminhoIcone;
        this.caminhoVestida = caminhoVestida;
        this.pontos = pontos;
        this.tema = tema;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public String getCaminhoIcone() { return caminhoIcone; }
    public String getCaminhoVestida() { return caminhoVestida; }
    public int getPontos() { return pontos; }
    public int getPontosEstilo() { return pontos; }
    public String getTema() { return tema; }
}