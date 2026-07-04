package kiwistudio.controller;

import kiwistudio.audio.SynthEngine;
import kiwistudio.model.Som;
import kiwistudio.model.Timeline;
import kiwistudio.model.Track;
import kiwistudio.model.MidiClip;
import kiwistudio.model.Nota;

public class MainController {

    private Timeline timeline;
    private TrackController trackController;
    private AudioController audioController;
    private SynthEngine synthEngine;

    public MainController() {
        this.timeline = new Timeline();
        this.trackController = new TrackController(timeline);
        this.audioController = new AudioController();
        this.synthEngine = new SynthEngine();
    }

    public Track criarTrack() {
        Track novaTrack = trackController.criarNovaTrack();

        System.out.println("✅ Track criada: " + novaTrack.getNome());
        return novaTrack;
    }

    public Track adicionarNovaTrack() {
        return criarTrack();
    }

    public boolean carregarAudio(String caminho, String nome) {
        return carregarAudioNaTrack(0, caminho, nome);
    }

    public boolean carregarAudioNaTrack(int trackIndex, String caminho, String nome) {
        if (timeline.getTracks().isEmpty()) {
            criarTrack();
        }

        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida: " + trackIndex);
            return false;
        }

        Track track = timeline.getTracks().get(trackIndex);
        trackController.adicionarSomNaTrack(track, nome, caminho);

        System.out.println("✅ Áudio carregado na " + track.getNome() + ": " + nome);
        return true;
    }

    public Som carregarAudioNaTrackERetornarSom(int trackIndex, String caminho, String nome) {
        if (timeline.getTracks().isEmpty()) {
            criarTrack();
        }

        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida: " + trackIndex);
            return null;
        }

        Track track = timeline.getTracks().get(trackIndex);
        Som som = trackController.adicionarSomNaTrack(track, nome, caminho);

        System.out.println("✅ Áudio carregado na " + track.getNome() + ": " + nome);
        return som;
    }

    public void moverSomNaTimeline(int trackIndex, int somIndex, double novoInicio) {
        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida: " + trackIndex);
            return;
        }

        Track track = timeline.getTracks().get(trackIndex);

        if (somIndex < 0 || somIndex >= track.getSons().size()) {
            System.out.println("❌ Som inválido: " + somIndex);
            return;
        }

        Som som = track.getSons().get(somIndex);
        som.setInicio(novoInicio);

        System.out.println(
                "⏱ Som movido: " + som.getNome() +
                " | Track: " + trackIndex +
                " | Início: " + novoInicio + "s"
        );
    }

    public MidiClip criarMidiClipNaTrack(int trackIndex, String nome) {
        if (timeline.getTracks().isEmpty()) {
            criarTrack();
        }

        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida para criar MIDI Clip: " + trackIndex);
            return null;
        }

        Track track = timeline.getTracks().get(trackIndex);

        MidiClip clip = new MidiClip(nome);
        track.adicionarMidiClip(clip);

        System.out.println(
                "🎹 MIDI Clip criado na " + track.getNome() +
                " | Nome: " + nome
        );

        return clip;
    }

    public void moverMidiClipNaTimeline(int trackIndex, int clipIndex, double novoInicio) {
        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida para mover MIDI Clip: " + trackIndex);
            return;
        }

        Track track = timeline.getTracks().get(trackIndex);

        if (clipIndex < 0 || clipIndex >= track.getMidiClips().size()) {
            System.out.println("❌ MIDI Clip inválido: " + clipIndex);
            return;
        }

        MidiClip clip = track.getMidiClips().get(clipIndex);
        clip.setInicio(novoInicio);

        System.out.println(
                "⏱ MIDI Clip movido" +
                " | Track: " + trackIndex +
                " | Clip: " + clipIndex +
                " | Início: " + novoInicio + "s"
        );
    }

    public MidiClip getMidiClip(int trackIndex, int clipIndex) {
        if (!trackExiste(trackIndex)) {
            return null;
        }

        Track track = timeline.getTracks().get(trackIndex);

        if (clipIndex < 0 || clipIndex >= track.getMidiClips().size()) {
            return null;
        }

        return track.getMidiClips().get(clipIndex);
    }

    public boolean adicionarNotaMidiClip(int trackIndex, int clipIndex, Nota nota) {
        MidiClip clip = getMidiClip(trackIndex, clipIndex);

        if (clip == null || nota == null) {
            System.out.println("Nota MIDI nao adicionada: clip invalido.");
            return false;
        }

        clip.adicionarNota(nota);

        System.out.println(
                "Nota MIDI adicionada" +
                " | Track: " + trackIndex +
                " | Clip: " + clipIndex +
                " | Nota: " + nota.getMidiNote() +
                " | Inicio: " + nota.getInicio() +
                "s | Duracao: " + nota.getDuracao() + "s"
        );

        return true;
    }

    public boolean removerNotaMidiClip(int trackIndex, int clipIndex, Nota nota) {
        MidiClip clip = getMidiClip(trackIndex, clipIndex);

        if (clip == null || nota == null) {
            System.out.println("Nota MIDI nao removida: clip invalido.");
            return false;
        }

        clip.removerNota(nota);

        System.out.println(
                "Nota MIDI removida" +
                " | Track: " + trackIndex +
                " | Clip: " + clipIndex +
                " | Nota: " + nota.getMidiNote()
        );

        return true;
    }

    public boolean limparNotasMidiClip(int trackIndex, int clipIndex) {
        MidiClip clip = getMidiClip(trackIndex, clipIndex);

        if (clip == null) {
            System.out.println("Notas MIDI nao limpas: clip invalido.");
            return false;
        }

        clip.limparNotas();

        System.out.println(
                "Notas MIDI limpas" +
                " | Track: " + trackIndex +
                " | Clip: " + clipIndex
        );

        return true;
    }

    public boolean tocarMidiClipAgora(int trackIndex, int clipIndex) {
        MidiClip clip = getMidiClip(trackIndex, clipIndex);

        if (clip == null || !trackExiste(trackIndex)) {
            System.out.println("MIDI Clip nao tocado: clip invalido.");
            return false;
        }

        Track track = timeline.getTracks().get(trackIndex);

        if (track.isMute()) {
            System.out.println("MIDI Clip nao tocado: track mutada.");
            return false;
        }

        synthEngine.pararTudo();

        for (Nota nota : clip.getNotas()) {
            synthEngine.tocarNotaAgendada(
                    nota,
                    track.getVolumeTrack(),
                    track.getInstrumento(),
                    nota.getInicio()
            );
        }

        System.out.println(
                "MIDI Clip tocando agora" +
                " | Track: " + trackIndex +
                " | Clip: " + clipIndex +
                " | Notas: " + clip.getQuantidadeNotas()
        );

        return true;
    }

    public PianoRollController criarPianoRollController(int trackIndex, int clipIndex) {
        return new PianoRollController(timeline, synthEngine, trackIndex, clipIndex);
    }

    public void selecionarInstrumento(int trackIndex, String instrumento) {
        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida para instrumento: " + trackIndex);
            return;
        }

        Track track = timeline.getTracks().get(trackIndex);
        track.setInstrumento(instrumento);

        System.out.println(
                "🎛 Instrumento da " + track.getNome() +
                " definido como: " + instrumento
        );
    }

    public void play() {
        audioController.parar();
        synthEngine.pararTudo();

        timeline.play();
        System.out.println("▶️ Tocando timeline com agendamento...");

        for (int i = 0; i < timeline.getTracks().size(); i++) {
            Track track = timeline.getTracks().get(i);

            if (track.isMute()) {
                System.out.println("🔇 Track mutada ignorada: " + track.getNome());
                continue;
            }

            for (Som som : track.getSons()) {
                audioController.tocarSomAgendado(
                        som,
                        track.getVolumeTrack(),
                        som.getInicio()
                );
            }

            for (MidiClip midiClip : track.getMidiClips()) {
                System.out.println(
                        "🎹 MIDI Clip na timeline: " + midiClip.getNome() +
                        " | Início: " + midiClip.getInicio() +
                        "s | Duração: " + midiClip.getDuracao() +
                        "s | Instrumento: " + track.getInstrumento()
                );

                for (Nota nota : midiClip.getNotas()) {
                    double inicioNota = midiClip.getInicio() + nota.getInicio();

                    synthEngine.tocarNotaAgendada(
                            nota,
                            track.getVolumeTrack(),
                            track.getInstrumento(),
                            inicioNota
                    );
                }
            }
        }
    }

    public void pause() {
        timeline.pause();
        audioController.parar();
        synthEngine.pararTudo();

        System.out.println("⏸️ Pause acionado");
    }

    public void parar() {
        timeline.stop();
        audioController.parar();
        synthEngine.pararTudo();

        System.out.println("⏹️ Stop acionado");
    }

    public void setVolumeTrack(int trackIndex, double volume) {
        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida: " + trackIndex);
            return;
        }

        Track track = timeline.getTracks().get(trackIndex);
        track.setVolumeTrack(volume);

        System.out.println("🔊 Volume da " + track.getNome() + " = " + track.getVolumeTrack());
    }

    public void setMuteTrack(int trackIndex, boolean mute) {
        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida: " + trackIndex);
            return;
        }

        Track track = timeline.getTracks().get(trackIndex);
        track.setMute(mute);

        System.out.println("🔇 Mute da " + track.getNome() + " = " + track.isMute());
    }

    public void toggleMuteTrack(int trackIndex) {
        if (!trackExiste(trackIndex)) {
            System.out.println("❌ Track inválida: " + trackIndex);
            return;
        }

        Track track = timeline.getTracks().get(trackIndex);
        setMuteTrack(trackIndex, !track.isMute());
    }

    public boolean exportarAudio(String caminhoSaida) {
        System.out.println("📦 Exportação solicitada para: " + caminhoSaida);

        System.out.println("Resumo do projeto:");
        System.out.println("Tracks: " + timeline.getTracks().size());

        for (int i = 0; i < timeline.getTracks().size(); i++) {
            Track track = timeline.getTracks().get(i);

            System.out.println(
                    "Track " + i +
                    " | nome=" + track.getNome() +
                    " | sons WAV=" + track.getSons().size() +
                    " | midiClips=" + track.getMidiClips().size() +
                    " | instrumento=" + track.getInstrumento() +
                    " | volume=" + track.getVolumeTrack() +
                    " | mute=" + track.isMute()
            );
        }

        /*
         * Stub por enquanto.
         * Depois isso vai chamar ExportController ou AudioExporter.
         */
        return true;
    }

    public Timeline getTimeline() {
        return timeline;
    }

    private boolean trackExiste(int trackIndex) {
        return trackIndex >= 0 && trackIndex < timeline.getTracks().size();
    }
}
