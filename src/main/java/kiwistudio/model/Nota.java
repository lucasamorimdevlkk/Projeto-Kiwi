package kiwistudio.model;

public class Nota {

    private int midiNote;
    private double inicio;
    private double duracao;
    private double volume;

    public Nota(int midiNote, double inicio, double duracao) {
        this.midiNote = midiNote;
        this.inicio = inicio;
        this.duracao = duracao;
        this.volume = 1.0;
    }

    public int getMidiNote() {
        return midiNote;
    }

    public double getInicio() {
        return inicio;
    }

    public double getDuracao() {
        return duracao;
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }
}