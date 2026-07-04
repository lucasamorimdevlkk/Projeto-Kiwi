package kiwistudio.model;

import java.util.ArrayList;
import java.util.List;

public class Timeline {
    private List<Track> tracks;
    private double bpm;
    private boolean isPlaying;

    public Timeline() {
        this.tracks = new ArrayList<>();
        this.bpm = 120.0;
        this.isPlaying = false;
    }

    public void adicionarTrack(Track track) {
        this.tracks.add(track);
    }

    public void play() {
        this.isPlaying = true;
        System.out.println("▶️ Reproduzindo...");
    }

    public void pause() {
        this.isPlaying = false;
        System.out.println("⏸️ Pausado");
    }

    public void stop() {
        this.isPlaying = false;
        System.out.println("⏹️ Parado");
    }

    public List<Track> getTracks() { return tracks; }
    public double getBpm() { return bpm; }
}