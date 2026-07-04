package kiwistudio.audio;

import kiwistudio.model.Som;
import javax.sound.sampled.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import java.util.concurrent.*;

public class AudioEngine {

    private List<Clip> clipsTocando = new ArrayList<>();
    private ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(8);

    public void tocarSom(Som som, double volume) {
        try {
            File arquivo = new File(som.getCaminhoArquivo());
            if (!arquivo.exists()) {
                System.out.println("❌ Arquivo não encontrado: " + som.getCaminhoArquivo());
                return;
            }

            AudioInputStream stream = AudioSystem.getAudioInputStream(arquivo);
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            
            aplicarVolume(clip, volume);
            
            clip.addLineListener(event -> {
            	if (event.getType() == LineEvent.Type.STOP) {
            		clip.close();
            		clipsTocando.remove(clip);
            	}
            });
            
            clip.start();
            clipsTocando.add(clip);

            System.out.println("▶️ TOCANDO: " + som.getNome() + " | volume: " + volume);
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao tocar: " + e.getMessage());
        }
    }
    
    private void aplicarVolume(Clip clip, double volume) {
    	try {
    		volume = Math.max(0.0, Math.min(1.0, volume));

            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);

            float min = gainControl.getMinimum();
            float max = gainControl.getMaximum();

            if (volume == 0.0) {
                gainControl.setValue(min);
            } else {
                float gain = (float) (20.0 * Math.log10(volume));
                gain = Math.max(min, Math.min(max, gain));
                gainControl.setValue(gain);
            }

        } catch (Exception e) {
            System.out.println("⚠️ Controle de volume não suportado nesse áudio/sistema.");
        }
    }
    	
    

    public void pararTudo() {
        List<Clip> copiaClips = new ArrayList<>(clipsTocando);

        for (Clip clip : copiaClips) {
            try {
                if (clip != null) {
                    if (clip.isRunning()) {
                        clip.stop();
                    }

                    clip.close();
                }
            } catch (Exception e) {
                System.out.println("⚠️ Erro ao parar clip: " + e.getMessage());
            }
        }

        clipsTocando.clear();

        try {
            scheduler.shutdownNow();
            scheduler = Executors.newScheduledThreadPool(8);
        } catch (Exception e) {
            System.out.println("⚠️ Erro ao reiniciar scheduler: " + e.getMessage());
        }

        System.out.println("⏹️ Todos os áudios parados");
    }
    
    
    public void tocarSomAgendado(Som som, double volume, double delaySegundos) {
        long delayMs = (long) (delaySegundos * 1000);

        scheduler.schedule(() -> {
            tocarSom(som, volume);
        }, delayMs, TimeUnit.MILLISECONDS);

        System.out.println(
                "⏱ Agendado: " + som.getNome() +
                " para " + delaySegundos + "s"
        );
    }
}