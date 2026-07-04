package kiwistudio.model;

import java.util.ArrayList;
import java.util.List;

public class MidiClip {

    private String nome;
    private double inicio;
    private double duracao;
    private List<Nota> notas;

    public MidiClip(String nome) {
        this.nome = nome;
        this.inicio = 0.0;
        this.duracao = 4.0;
        this.notas = new ArrayList<>();
    }

    public String getNome() {
        return nome;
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
        this.duracao = Math.max(0.25, duracao);
    }

    public List<Nota> getNotas() {
        return notas;
    }

    public void adicionarNota(Nota nota) {
        if (nota != null) {
            notas.add(nota);
        }
    }

    public void removerNota(Nota nota) {
        notas.remove(nota);
    }

    public void limparNotas() {
        notas.clear();
    }

    public int getQuantidadeNotas() {
        return notas.size();
    }
}