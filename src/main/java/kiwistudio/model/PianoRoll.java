package kiwistudio.model;

import java.util.List;

public class PianoRoll {

    public static final int NOTA_MINIMA = 21;
    public static final int NOTA_MAXIMA = 108;
    public static final int PASSOS_PADRAO = 32;

    private final int trackIndex;
    private final int clipIndex;
    private final MidiClip midiClip;
    private String instrumento;
    private int oitavaBase;
    private int quantidadePassos;

    public PianoRoll(int trackIndex, int clipIndex, MidiClip midiClip, String instrumento) {
        this.trackIndex = trackIndex;
        this.clipIndex = clipIndex;
        this.midiClip = midiClip;
        this.instrumento = normalizarInstrumento(instrumento);
        this.oitavaBase = 4;
        this.quantidadePassos = PASSOS_PADRAO;
    }

    public int getTrackIndex() {
        return trackIndex;
    }

    public int getClipIndex() {
        return clipIndex;
    }

    public MidiClip getMidiClip() {
        return midiClip;
    }

    public String getInstrumento() {
        return instrumento;
    }

    public void setInstrumento(String instrumento) {
        this.instrumento = normalizarInstrumento(instrumento);
    }

    public int getOitavaBase() {
        return oitavaBase;
    }

    public void setOitavaBase(int oitavaBase) {
        this.oitavaBase = Math.max(0, Math.min(8, oitavaBase));
    }

    public int getQuantidadePassos() {
        return quantidadePassos;
    }

    public void setQuantidadePassos(int quantidadePassos) {
        this.quantidadePassos = Math.max(8, Math.min(128, quantidadePassos));
    }

    public double getDuracaoPasso() {
        if (midiClip == null) {
            return 0.25;
        }

        return midiClip.getDuracao() / quantidadePassos;
    }

    public double getInicioDoPasso(int passo) {
        return Math.max(0, passo) * getDuracaoPasso();
    }

    public List<Nota> getNotas() {
        return midiClip.getNotas();
    }

    public String getNomeClip() {
        return midiClip != null ? midiClip.getNome() : "MIDI Clip";
    }

    public String nomeDaNota(int midiNote) {
        String[] nomes = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};
        int nota = Math.max(0, Math.min(127, midiNote));
        int oitava = (nota / 12) - 1;
        return nomes[nota % 12] + oitava;
    }

    public boolean notaPreta(int midiNote) {
        int nota = Math.floorMod(midiNote, 12);
        return nota == 1 || nota == 3 || nota == 6 || nota == 8 || nota == 10;
    }

    private String normalizarInstrumento(String instrumento) {
        if (instrumento == null || instrumento.isBlank()) {
            return "Piano";
        }

        if (instrumento.equalsIgnoreCase("Bateria") || instrumento.equalsIgnoreCase("Drums")) {
            return "Bateria";
        }

        if (instrumento.equalsIgnoreCase("Guitarra") || instrumento.equalsIgnoreCase("Guitar")) {
            return "Guitarra";
        }

        return "Piano";
    }
}
