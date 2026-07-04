package kiwistudio.audio;

import kiwistudio.model.Nota;

import javax.sound.midi.Instrument;
import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Synthesizer;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SynthEngine {

    private Synthesizer synthesizer;
    private MidiChannel[] channels;
    private ScheduledExecutorService scheduler;

    public SynthEngine() {
        this.scheduler = Executors.newScheduledThreadPool(4);
        inicializar();
    }

    public void tocarNotaAgendada(Nota nota, double volumeTrack, String instrumento, double delaySegundos) {
        if (nota == null) {
            return;
        }

        long delayMs = Math.max(0L, (long) (delaySegundos * 1000.0));
        long duracaoMs = Math.max(60L, (long) (nota.getDuracao() * 1000.0));

        scheduler.schedule(() -> tocarNota(nota, volumeTrack, instrumento, duracaoMs), delayMs, TimeUnit.MILLISECONDS);

        System.out.println(
                "MIDI agendado" +
                " | Nota: " + nota.getMidiNote() +
                " | Delay: " + delaySegundos +
                "s | Duracao: " + nota.getDuracao() + "s" +
                " | Instrumento: " + instrumento
        );
    }

    public void pararTudo() {
        try {
            scheduler.shutdownNow();
            scheduler = Executors.newScheduledThreadPool(4);
        } catch (Exception e) {
            System.out.println("Erro ao reiniciar scheduler MIDI: " + e.getMessage());
        }

        if (channels != null) {
            for (MidiChannel channel : channels) {
                if (channel != null) {
                    channel.allNotesOff();
                    channel.allSoundOff();
                }
            }
        }

        System.out.println("MIDI parado");
    }

    private void tocarNota(Nota nota, double volumeTrack, String instrumento, long duracaoMs) {
        if (!inicializar()) {
            return;
        }

        int channelIndex = canalParaInstrumento(instrumento);
        MidiChannel channel = getCanal(channelIndex);

        if (channel == null) {
            System.out.println("Canal MIDI indisponivel.");
            return;
        }

        int midiNote = limitar(nota.getMidiNote(), 0, 127);
        int velocity = calcularVelocity(volumeTrack, nota.getVolume());

        if (velocity <= 0) {
            return;
        }

        configurarInstrumento(channel, instrumento);
        channel.noteOn(midiNote, velocity);

        try {
            scheduler.schedule(() -> {
                MidiChannel offChannel = getCanal(channelIndex);

                if (offChannel != null) {
                    offChannel.noteOff(midiNote);
                }
            }, duracaoMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            channel.noteOff(midiNote);
        }

        System.out.println(
                "MIDI tocando" +
                " | Nota: " + midiNote +
                " | Velocity: " + velocity +
                " | Instrumento: " + instrumento
        );
    }

    private boolean inicializar() {
        try {
            if (synthesizer != null && synthesizer.isOpen() && channels != null) {
                return true;
            }

            synthesizer = MidiSystem.getSynthesizer();
            synthesizer.open();

            Instrument[] instrumentos = synthesizer.getDefaultSoundbank() != null
                    ? synthesizer.getDefaultSoundbank().getInstruments()
                    : new Instrument[0];

            if (instrumentos.length > 0) {
                synthesizer.loadInstrument(instrumentos[0]);
            }

            channels = synthesizer.getChannels();

            System.out.println("SynthEngine inicializado.");
            return true;
        } catch (Exception e) {
            System.out.println("Erro ao inicializar SynthEngine: " + e.getMessage());
            return false;
        }
    }

    private void configurarInstrumento(MidiChannel channel, String instrumento) {
        if (channel == null) {
            return;
        }

        channel.programChange(programaParaInstrumento(instrumento));
    }

    private MidiChannel getCanal(int channelIndex) {
        if (channels == null || channelIndex < 0 || channelIndex >= channels.length) {
            return null;
        }

        return channels[channelIndex];
    }

    private int canalParaInstrumento(String instrumento) {
        if (instrumento != null
                && (instrumento.equalsIgnoreCase("Bateria") || instrumento.equalsIgnoreCase("Drums"))) {
            return 9;
        }

        if (instrumento != null && instrumento.equalsIgnoreCase("Synth")) {
            return 1;
        }

        return 0;
    }

    private int programaParaInstrumento(String instrumento) {
        if (instrumento == null) {
            return 0;
        }

        if (instrumento.equalsIgnoreCase("Guitarra") || instrumento.equalsIgnoreCase("Guitar")) {
            return 24;
        }

        if (instrumento.equalsIgnoreCase("Synth")) {
            return 80;
        }

        if (instrumento.equalsIgnoreCase("Bateria") || instrumento.equalsIgnoreCase("Drums")) {
            return 0;
        }

        return 0;
    }

    private int calcularVelocity(double volumeTrack, double volumeNota) {
        double volume = limitar(volumeTrack, 0.0, 1.0) * limitar(volumeNota, 0.0, 1.0);
        return limitar((int) Math.round(volume * 127.0), 0, 127);
    }

    private int limitar(int valor, int minimo, int maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }

    private double limitar(double valor, double minimo, double maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }
}
