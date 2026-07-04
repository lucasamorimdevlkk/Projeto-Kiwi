package kiwistudio.model;

public class Som {

    private String nome;
    private String caminhoArquivo;
    private double volume;
    private double inicio;
    private double duracao;

    public Som(String nome, String caminhoArquivo) {
        this.nome = nome;
        this.caminhoArquivo = caminhoArquivo;
        this.volume = 1.0;
        this.inicio = 0.0;
        this.duracao = 2.0;
    }

    public String getNome() {
        return nome;
    }

    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }

    public double getInicio() {
        return inicio;
    }

    public void setInicio(double inicio) {
        this.inicio = Math.max(0.0, inicio);
    }

    public double getDuracao() {
        return duracao;
    }

    public void setDuracao(double duracao) {
        this.duracao = Math.max(0.1, duracao);
    }
}
