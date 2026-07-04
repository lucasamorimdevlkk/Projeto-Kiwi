package kiwistudio.controller;

import kiwistudio.model.Som;
import kiwistudio.audio.AudioEngine;

public class AudioController {

    private AudioEngine audioEngine;

    public AudioController() {
        this.audioEngine = new AudioEngine();
    }

    public void tocarSom(Som som, double volume) {
        audioEngine.tocarSom(som, volume);
    }

    public void tocarSomAgendado(Som som, double volume, double delaySegundos) {
        audioEngine.tocarSomAgendado(som, volume, delaySegundos);
    }

    public void parar() {
        audioEngine.pararTudo();
    }
}