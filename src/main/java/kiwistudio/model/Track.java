package kiwistudio.model;

import java.util.ArrayList;
import java.util.List;

public class Track {

    private String nome;
    private List<Som> sons;
    private List<MidiClip> midiClips;
    private double volumeTrack;
    private boolean mute;
    private String instrumento;

    public Track(String nome) {
        this.nome = nome;
        this.sons = new ArrayList<>();
        this.midiClips = new ArrayList<>();
        this.volumeTrack = 1.0;
        this.mute = false;
        this.instrumento = "Piano";
    }

    public String getNome() {
        return nome;
    }

    public List<Som> getSons() {
        return sons;
    }

    public void adicionarSom(Som som) {
        if (som != null) {
            this.sons.add(som);
        }
    }

    public List<MidiClip> getMidiClips() {
        return midiClips;
    }

    public void adicionarMidiClip(MidiClip midiClip) {
        if (midiClip != null) {
            this.midiClips.add(midiClip);
        }
    }

    public double getVolumeTrack() {
        return volumeTrack;
    }

    public void setVolumeTrack(double volume) {
        this.volumeTrack = Math.max(0.0, Math.min(1.0, volume));
    }

    public boolean isMute() {
        return mute;
    }

    public void setMute(boolean mute) {
        this.mute = mute;
    }

    public String getInstrumento() {
        return instrumento;
    }

    public void setInstrumento(String instrumento) {
        if (instrumento == null || instrumento.isBlank()) {
            this.instrumento = "Piano";
        } else {
            this.instrumento = instrumento;
        }
    }
}