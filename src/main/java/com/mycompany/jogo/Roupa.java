package com.mycompany.jogo;

public class Roupa {
    private String id;
    private String nome;
    private String categoria;
    private String caminhoIcone;
    private String caminhoVestida;
    private int pontos;
    private String tema;
    private int preco;       // 0 = grátis (já vem no guarda-roupa) | > 0 = item da loja
    private boolean comprada;

    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontos) {
        this(id, nome, categoria, caminhoIcone, caminhoVestida, pontos, "GERAL", 0, true);
    }

    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontos, String tema) {
        this(id, nome, categoria, caminhoIcone, caminhoVestida, pontos, tema, 0, true);
    }

    // Construtor para itens da LOJA
    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontos, int preco) {
        this(id, nome, categoria, caminhoIcone, caminhoVestida, pontos, "GERAL", preco, preco == 0);
    }

    public Roupa(String id, String nome, String categoria, String caminhoIcone, String caminhoVestida, int pontos, String tema, int preco, boolean comprada) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.caminhoIcone = caminhoIcone;
        this.caminhoVestida = caminhoVestida;
        this.pontos = pontos;
        this.tema = tema;
        this.preco = preco;
        this.comprada = comprada;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public String getCaminhoIcone() { return caminhoIcone; }
    public String getCaminhoVestida() { return caminhoVestida; }
    public int getPontos() { return pontos; }
    public int getPontosEstilo() { return pontos; }
    public String getTema() { return tema; }
    public int getPreco() { return preco; }
    public boolean isComprada() { return comprada; }
    public void setComprada(boolean comprada) { this.comprada = comprada; }
}