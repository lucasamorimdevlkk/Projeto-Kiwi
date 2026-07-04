package kiwistudio.controller;

import kiwistudio.audio.SynthEngine;
import kiwistudio.model.MidiClip;
import kiwistudio.model.Nota;
import kiwistudio.model.PianoRoll;
import kiwistudio.model.Timeline;
import kiwistudio.model.Track;

public class PianoRollController {

    private final Timeline timeline;
    private final SynthEngine synthEngine;
    private final PianoRoll pianoRoll;
    private final Track track;

    public PianoRollController(Timeline timeline, SynthEngine synthEngine, int trackIndex, int clipIndex) {
        this.timeline = timeline;
        this.synthEngine = synthEngine;
        this.track = buscarTrack(trackIndex);

        MidiClip clip = null;
        if (track != null && clipIndex >= 0 && clipIndex < track.getMidiClips().size()) {
            clip = track.getMidiClips().get(clipIndex);
        }

        if (clip == null) {
            throw new IllegalArgumentException("MIDI Clip invalido para PianoRoll.");
        }

        this.pianoRoll = new PianoRoll(trackIndex, clipIndex, clip, track.getInstrumento());
    }

    public PianoRoll getPianoRoll() {
        return pianoRoll;
    }

    public MidiClip getClip() {
        return pianoRoll.getMidiClip();
    }

    public int getNotaMinima() {
        return PianoRoll.NOTA_MINIMA;
    }

    public int getNotaMaxima() {
        return PianoRoll.NOTA_MAXIMA;
    }

    public int getQuantidadePassos() {
        return pianoRoll.getQuantidadePassos();
    }

    public double getDuracaoPasso() {
        return pianoRoll.getDuracaoPasso();
    }

    public String getInstrumento() {
        return pianoRoll.getInstrumento();
    }

    public void selecionarInstrumento(String instrumento) {
        pianoRoll.setInstrumento(instrumento);

        if (track != null) {
            track.setInstrumento(pianoRoll.getInstrumento());
        }

        System.out.println("PianoRoll instrumento: " + pianoRoll.getInstrumento());
    }

    public int getOitavaBase() {
        return pianoRoll.getOitavaBase();
    }

    public void setOitavaBase(int oitavaBase) {
        pianoRoll.setOitavaBase(oitavaBase);
        System.out.println("PianoRoll oitava base: " + pianoRoll.getOitavaBase());
    }

    public Nota alternarNota(int midiNote, int passo) {
        Nota existente = encontrarNota(midiNote, passo);

        if (existente != null) {
            removerNota(existente);
            return null;
        }

        return adicionarNota(midiNote, passo, 1);
    }

    public Nota adicionarNota(int midiNote, int passo, int duracaoPassos) {
        int nota = limitar(midiNote, getNotaMinima(), getNotaMaxima());
        int passoInicio = limitar(passo, 0, getQuantidadePassos() - 1);
        int passos = Math.max(1, duracaoPassos);

        double inicio = pianoRoll.getInicioDoPasso(passoInicio);
        double duracao = pianoRoll.getDuracaoPasso() * passos;

        Nota notaMidi = new Nota(nota, inicio, duracao);
        getClip().adicionarNota(notaMidi);

        System.out.println(
                "PianoRoll nota adicionada" +
                " | Nota: " + nota +
                " | Passo: " + passoInicio +
                " | Inicio: " + inicio +
                " | Duracao: " + duracao
        );

        return notaMidi;
    }

    public void removerNota(Nota nota) {
        if (nota != null) {
            getClip().removerNota(nota);
            System.out.println("PianoRoll nota removida: " + nota.getMidiNote());
        }
    }

    public void limparNotas() {
        getClip().limparNotas();
        System.out.println("PianoRoll notas limpas.");
    }

    public Nota encontrarNota(int midiNote, int passo) {
        double inicioPasso = pianoRoll.getInicioDoPasso(passo);
        double tolerancia = Math.max(0.0001, pianoRoll.getDuracaoPasso() / 4.0);

        for (Nota nota : getClip().getNotas()) {
            if (nota.getMidiNote() == midiNote
                    && Math.abs(nota.getInicio() - inicioPasso) <= tolerancia) {
                return nota;
            }
        }

        return null;
    }

    public void tocarNota(int midiNote) {
        Nota nota = new Nota(midiNote, 0.0, pianoRoll.getDuracaoPasso());
        synthEngine.tocarNotaAgendada(nota, getVolumeTrack(), pianoRoll.getInstrumento(), 0.0);
    }

    public void tocarClip() {
        synthEngine.pararTudo();

        for (Nota nota : getClip().getNotas()) {
            synthEngine.tocarNotaAgendada(
                    nota,
                    getVolumeTrack(),
                    pianoRoll.getInstrumento(),
                    nota.getInicio()
            );
        }

        System.out.println("PianoRoll tocando clip: " + getClip().getNome());
    }

    public String nomeDaNota(int midiNote) {
        return pianoRoll.nomeDaNota(midiNote);
    }

    public boolean notaPreta(int midiNote) {
        return pianoRoll.notaPreta(midiNote);
    }

    private Track buscarTrack(int trackIndex) {
        if (timeline == null || trackIndex < 0 || trackIndex >= timeline.getTracks().size()) {
            return null;
        }

        return timeline.getTracks().get(trackIndex);
    }

    private double getVolumeTrack() {
        return track != null ? track.getVolumeTrack() : 1.0;
    }

    private int limitar(int valor, int minimo, int maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }
}
