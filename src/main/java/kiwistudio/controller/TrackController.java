package kiwistudio.controller;

import kiwistudio.model.Track;
import kiwistudio.model.Som;
import kiwistudio.model.Timeline;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;

public class TrackController {

	private Timeline timeline;
	
	public TrackController(Timeline timeline) {
		 this.timeline = timeline;
	}
	
	public Track criarNovaTrack() {
		String nome = "Track " + (timeline.getTracks().size() + 1);
		Track novaTrack = new Track(nome);
		timeline.adicionarTrack(novaTrack);
		return novaTrack;
	}
	
	public Som adicionarSomNaTrack(Track track, String nomeSom, String caminho) {
	    if (track != null) {
	        Som som = new Som(nomeSom, caminho);
	        som.setDuracao(calcularDuracaoAudio(caminho));
	        track.adicionarSom(som);
	        return som;
	    }

	    return null;
	}

    private double calcularDuracaoAudio(String caminho) {
        try {
            File arquivo = new File(caminho);
            AudioInputStream stream = AudioSystem.getAudioInputStream(arquivo);
            double frames = stream.getFrameLength();
            double frameRate = stream.getFormat().getFrameRate();
            stream.close();

            if (frames > 0 && frameRate > 0) {
                return frames / frameRate;
            }
        } catch (Exception e) {
            System.out.println("Nao foi possivel calcular duracao do audio: " + e.getMessage());
        }

        return 2.0;
    }
	
}
