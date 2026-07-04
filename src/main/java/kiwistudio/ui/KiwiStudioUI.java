package kiwistudio.ui;

import kiwistudio.controller.MainController;
import kiwistudio.model.Som;
import kiwistudio.model.Track;
import kiwistudio.model.MidiClip;

import javafx.animation.AnimationTimer;
import javafx.scene.shape.Line;
import javafx.scene.paint.Color;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class KiwiStudioUI extends Application {

    private MainController controller;

    private VBox pluginsBox;
    private VBox tracksListBox;
    private VBox timelineTracksBox;
    private HBox mixerBox;
    private TextArea logArea;
    private Label selectedTrackLabel;
    private Line playhead;
    private AnimationTimer playheadTimer;
    private long playStartNano;
    private StackPane timelineContent;
    private HBox reguaTimeline;

    private static final double PIXELS_POR_SEGUNDO = 80.0;
    private static final double DURACAO_TIMELINE_SEGUNDOS = 64.0;
    private static final double TRACK_HEADER_WIDTH = 112.0;
    private static final double ALTURA_LINHA_TIMELINE = 55.0;

    private double larguraTimeline = PIXELS_POR_SEGUNDO * DURACAO_TIMELINE_SEGUNDOS;

    private int trackSelecionada = -1;
    private Map<Integer, HBox> trackRows = new HashMap<>();
    private Map<Integer, Pane> timelineRows = new HashMap<>();

    @Override
    public void start(Stage primaryStage) {
        controller = new MainController();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setStyle("-fx-background-color: #202020;");

        root.setTop(criarTopo());
        root.setLeft(criarMenuPlugins());
        root.setCenter(criarTimeline());
        root.setBottom(criarMixer());

        Scene scene = new Scene(root, 1200, 760);

        primaryStage.setTitle("KiwiStudio - Layout DAW");
        primaryStage.setScene(scene);
        primaryStage.show();

        adicionarTrack();
    }

    private Node criarTopo() {
        VBox topo = new VBox(4);
        topo.setPadding(new Insets(5));
        topo.setStyle("-fx-background-color: #2b2b2b;");

        Label titulo = new Label("KiwiStudio");
        titulo.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        selectedTrackLabel = new Label("Track selecionada: nenhuma");
        selectedTrackLabel.setStyle("-fx-text-fill: #bbbbbb; -fx-font-size: 12px;");

        topo.getChildren().addAll(titulo, selectedTrackLabel);

        return topo;
    }

    private Node criarMenuPlugins() {
        VBox wrapper = new VBox(10);
        wrapper.setPadding(new Insets(10));
        wrapper.setPrefWidth(190);
        wrapper.setStyle("-fx-background-color: #2a2a2a;");

        Label title = new Label("Plugins / Instruments");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        Button btnCriarMidi = new Button("🎹 Criar MIDI Clip");
        Button btnPiano = new Button("Instrumento: Piano");
        Button btnSynth = new Button("Instrumento: Guitarra");
        Button btnDrums = new Button("Instrumento: Bateria");

        btnCriarMidi.setMaxWidth(Double.MAX_VALUE);
        btnPiano.setMaxWidth(Double.MAX_VALUE);
        btnSynth.setMaxWidth(Double.MAX_VALUE);
        btnDrums.setMaxWidth(Double.MAX_VALUE);

        btnCriarMidi.setOnAction(e -> criarMidiClipNaTrackSelecionada());
        btnPiano.setOnAction(e -> selecionarInstrumento("Piano"));
        btnSynth.setOnAction(e -> selecionarInstrumento("Guitarra"));
        btnDrums.setOnAction(e -> selecionarInstrumento("Bateria"));

        pluginsBox = new VBox(8, btnCriarMidi, btnPiano, btnSynth, btnDrums);

        wrapper.getChildren().addAll(title, pluginsBox);

        return wrapper;
    }

    private Node criarTimeline() {
        BorderPane wrapper = new BorderPane();
        wrapper.setPadding(new Insets(8));
        wrapper.setStyle("-fx-background-color: #151515;");

        reguaTimeline = criarReguaTimeline();

        timelineTracksBox = new VBox(6);
        timelineTracksBox.setPadding(new Insets(8));
        timelineTracksBox.setStyle("-fx-background-color: #181818;");
        timelineTracksBox.setMinWidth(getLarguraConteudoTimeline());
        timelineTracksBox.setPrefWidth(getLarguraConteudoTimeline());

        VBox timelineBody = new VBox(reguaTimeline, timelineTracksBox);
        timelineBody.setMinWidth(getLarguraConteudoTimeline());
        timelineBody.setPrefWidth(getLarguraConteudoTimeline());

        playhead = new Line(0, 0, 0, 0);
        playhead.setStroke(Color.RED);
        playhead.setStrokeWidth(2);
        playhead.setMouseTransparent(true);
        playhead.setTranslateX(TRACK_HEADER_WIDTH);

        timelineContent = new StackPane();
        timelineContent.setMinWidth(getLarguraConteudoTimeline());
        timelineContent.setPrefWidth(getLarguraConteudoTimeline());
        timelineContent.getChildren().addAll(timelineBody, playhead);
        StackPane.setAlignment(playhead, Pos.TOP_LEFT);

        playhead.endYProperty().bind(timelineBody.heightProperty());

        ScrollPane scroll = new ScrollPane(timelineContent);
        scroll.setFitToWidth(false);
        scroll.setFitToHeight(true);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background: #181818; -fx-background-color: #181818;");

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(120);
        logArea.setStyle("-fx-control-inner-background: #101010; -fx-text-fill: #00ff99;");

        wrapper.setCenter(scroll);
        wrapper.setBottom(logArea);

        return wrapper;
    }

    private HBox criarReguaTimeline() {
        HBox regua = new HBox();
        regua.setMinHeight(35);
        regua.setPrefWidth(getLarguraConteudoTimeline());
        regua.setStyle("-fx-background-color: #111111;");

        Label header = new Label("");
        header.setPrefWidth(TRACK_HEADER_WIDTH);
        header.setMinWidth(TRACK_HEADER_WIDTH);
        header.setStyle("-fx-background-color: #111111; -fx-border-color: #333333; -fx-border-width: 0 1 0 0;");
        regua.getChildren().add(header);

        int segundos = (int) Math.ceil(larguraTimeline / PIXELS_POR_SEGUNDO);
        for (int i = 0; i < segundos; i++) {
            Label beat = new Label(String.valueOf(i + 1));
            beat.setTextFill(Color.GRAY);
            beat.setPrefWidth(PIXELS_POR_SEGUNDO);
            beat.setMinWidth(PIXELS_POR_SEGUNDO);
            beat.setStyle("-fx-border-color: #333333; -fx-border-width: 0 1 0 0;");
            regua.getChildren().add(beat);
        }

        return regua;
    }

    private double getLarguraConteudoTimeline() {
        return TRACK_HEADER_WIDTH + larguraTimeline;
    }

    private void garantirLarguraTimeline(double larguraNecessaria) {
        if (larguraNecessaria <= larguraTimeline) {
            return;
        }

        larguraTimeline = larguraNecessaria;
        double larguraConteudo = getLarguraConteudoTimeline();

        if (timelineContent != null) {
            timelineContent.setMinWidth(larguraConteudo);
            timelineContent.setPrefWidth(larguraConteudo);
        }

        if (timelineTracksBox != null) {
            timelineTracksBox.setMinWidth(larguraConteudo);
            timelineTracksBox.setPrefWidth(larguraConteudo);
        }

        for (Pane linha : timelineRows.values()) {
            linha.setMinWidth(larguraTimeline);
            linha.setPrefWidth(larguraTimeline);
        }
    }

    private Node criarMixer() {
        VBox wrapper = new VBox(10);
        wrapper.setPadding(new Insets(10));
        wrapper.setPrefHeight(190);
        wrapper.setStyle("-fx-background-color: #242424;");

        HBox botoes = new HBox(10);
        botoes.setAlignment(Pos.CENTER_LEFT);

        Button btnPlay = new Button("▶");
        Button btnPause = new Button("⏸");
        Button btnStop = new Button("⏹");
        Button btnAddTrack = new Button("+ Track");
        Button btnLoadAudio = new Button("Carregar WAV");
        Button btnCriarMidi = new Button("Criar MIDI Clip");
        Button btnExport = new Button("Exportar");

        btnPlay.setOnAction(e -> {
            pararPonteiroTimeline(true);
            controller.play();
            iniciarPonteiroTimeline();
            log("controller.play()");
        });

        btnPause.setOnAction(e -> {
            controller.pause();
            pararPonteiroTimeline(false);
            log("controller.pause()");
        });

        btnStop.setOnAction(e -> {
            controller.parar();
            pararPonteiroTimeline(true);
            log("controller.parar()");
        });

        btnAddTrack.setOnAction(e -> adicionarTrack());
        btnLoadAudio.setOnAction(e -> carregarAudioNaTrackSelecionada());
        btnCriarMidi.setOnAction(e -> criarMidiClipNaTrackSelecionada());
        btnExport.setOnAction(e -> exportarAudio());

        botoes.getChildren().addAll(
                btnPlay,
                btnPause,
                btnStop,
                btnAddTrack,
                btnLoadAudio,
                btnCriarMidi,
                btnExport
        );

        Label mixerTitle = new Label("Mixer");
        mixerTitle.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        mixerBox = new HBox(12);
        mixerBox.setAlignment(Pos.BOTTOM_LEFT);
        mixerBox.setPadding(new Insets(8));

        wrapper.getChildren().addAll(botoes, mixerTitle, mixerBox);

        return wrapper;
    }

    private void adicionarTrack() {
        Track track = controller.criarTrack();
        int index = controller.getTimeline().getTracks().size() - 1;

        criarTrackNaLista(index, track);
        criarTrackNaTimeline(index, track);
        criarCanalMixer(index, track);

        selecionarTrack(index);

        log("Track criada: " + track.getNome());
    }

    private void criarTrackNaLista(int index, Track track) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8));
        row.setStyle("-fx-background-color: #333333; -fx-background-radius: 6;");

        Label nome = new Label(index + " - " + track.getNome());
        nome.setStyle("-fx-text-fill: white;");
        nome.setPrefWidth(130);

        row.getChildren().add(nome);

        row.setOnMouseClicked(e -> selecionarTrack(index));

        trackRows.put(index, row);

        if (tracksListBox == null) {
            tracksListBox = new VBox(6);
        }

        pluginsBox.getChildren().add(row);
    }

    private void criarTrackNaTimeline(int index, Track track) {
        HBox row = new HBox(4);
        row.setMinHeight(ALTURA_LINHA_TIMELINE);
        row.setMinWidth(getLarguraConteudoTimeline());
        row.setPrefWidth(getLarguraConteudoTimeline());
        row.setPadding(new Insets(6));
        row.setStyle("-fx-background-color: #202020; -fx-border-color: #333333;");

        Label nome = new Label(track.getNome());
        nome.setStyle("-fx-text-fill: #bbbbbb;");
        nome.setMinWidth(TRACK_HEADER_WIDTH - 12);
        nome.setPrefWidth(TRACK_HEADER_WIDTH - 12);

        Pane areaBlocos = new Pane();
        areaBlocos.setMinWidth(larguraTimeline);
        areaBlocos.setPrefWidth(larguraTimeline);
        areaBlocos.setMinHeight(45);
        areaBlocos.setStyle("-fx-background-color: #151515;");

        row.getChildren().addAll(nome, areaBlocos);
        row.setOnMouseClicked(e -> selecionarTrack(index));

        timelineRows.put(index, areaBlocos);
        timelineTracksBox.getChildren().add(row);
    }

    private void criarCanalMixer(int index, Track track) {
        VBox canal = new VBox(6);
        canal.setAlignment(Pos.BOTTOM_CENTER);
        canal.setPadding(new Insets(8));
        canal.setStyle("-fx-background-color: #2f2f2f; -fx-background-radius: 8;");
        canal.setPrefWidth(90);

        Label nome = new Label("Track " + index);
        nome.setStyle("-fx-text-fill: white;");

        Slider volume = new Slider(0, 1, 1);
        volume.setOrientation(javafx.geometry.Orientation.VERTICAL);
        volume.setPrefHeight(85);

        Button mute = new Button("M");

        volume.valueProperty().addListener((obs, oldVal, newVal) -> {
            controller.setVolumeTrack(index, newVal.doubleValue());
            log("controller.setVolumeTrack(" + index + ", " + newVal.doubleValue() + ")");
        });

        mute.setOnAction(e -> {
            controller.toggleMuteTrack(index);
            log("controller.toggleMuteTrack(" + index + ")");
        });

        canal.setOnMouseClicked(e -> selecionarTrack(index));

        canal.getChildren().addAll(nome, volume, mute);
        mixerBox.getChildren().add(canal);
    }

    private void selecionarTrack(int index) {
        trackSelecionada = index;

        selectedTrackLabel.setText("Track selecionada: " + index);

        for (Map.Entry<Integer, HBox> entry : trackRows.entrySet()) {
            if (entry.getKey() == index) {
                entry.getValue().setStyle("-fx-background-color: #6b4cff; -fx-background-radius: 6;");
            } else {
                entry.getValue().setStyle("-fx-background-color: #333333; -fx-background-radius: 6;");
            }
        }

        log("Track selecionada: " + index);
    }

    private void carregarAudioNaTrackSelecionada() {
        if (trackSelecionada < 0) {
            log("Nenhuma track selecionada.");
            return;
        }

        FileChooser fc = new FileChooser();
        fc.setTitle("Escolher WAV");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Arquivos WAV", "*.wav")
        );

        File file = fc.showOpenDialog(null);

        if (file == null) {
            log("Carregamento cancelado.");
            return;
        }

        Som som = controller.carregarAudioNaTrackERetornarSom(
                trackSelecionada,
                file.getAbsolutePath(),
                file.getName()
        );

        if (som != null) {
            int somIndex = controller
                    .getTimeline()
                    .getTracks()
                    .get(trackSelecionada)
                    .getSons()
                    .size() - 1;

            adicionarBlocoAudioNaTimeline(
                    trackSelecionada,
                    somIndex,
                    file.getName()
            );

            log("controller.carregarAudioNaTrackERetornarSom("
                    + trackSelecionada + ", "
                    + file.getName() + ") -> true");
        } else {
            log("controller.carregarAudioNaTrackERetornarSom("
                    + trackSelecionada + ", "
                    + file.getName() + ") -> false");
        }
    }

    private void adicionarBlocoAudioNaTimeline(int trackIndex, int somIndex, String nomeArquivo) {
        Pane linha = timelineRows.get(trackIndex);

        if (linha == null) {
            return;
        }

        Label bloco = new Label("🎵 " + nomeArquivo);
        bloco.setStyle(
                "-fx-background-color: #6b4cff;" +
                "-fx-text-fill: white;" +
                "-fx-padding: 8;" +
                "-fx-background-radius: 6;"
        );

        Som som = controller
                .getTimeline()
                .getTracks()
                .get(trackIndex)
                .getSons()
                .get(somIndex);
        double larguraBloco = Math.max(120, som.getDuracao() * PIXELS_POR_SEGUNDO);

        bloco.setPrefWidth(larguraBloco);
        bloco.setMinHeight(30);
        bloco.setLayoutX(0);
        bloco.setLayoutY(7);
        garantirLarguraTimeline(larguraBloco + 400);

        final double[] mouseOffsetX = new double[1];

        bloco.setOnMousePressed(e -> {
            mouseOffsetX[0] = e.getSceneX() - bloco.getLayoutX();
        });

        bloco.setOnMouseDragged(e -> {
            double novoX = e.getSceneX() - mouseOffsetX[0];

            if (novoX < 0) {
                novoX = 0;
            }

            bloco.setLayoutX(novoX);
            garantirLarguraTimeline(novoX + larguraBloco + 400);
        });

        bloco.setOnMouseReleased(e -> {
            double inicioSegundos = bloco.getLayoutX() / PIXELS_POR_SEGUNDO;

            controller.moverSomNaTimeline(
                    trackIndex,
                    somIndex,
                    inicioSegundos
            );

            log(
                    "Bloco movido: track=" + trackIndex +
                    " som=" + somIndex +
                    " x=" + bloco.getLayoutX() +
                    " inicio=" + inicioSegundos + "s"
            );
        });

        linha.getChildren().add(bloco);
    }

    private void criarMidiClipNaTrackSelecionada() {
        if (trackSelecionada < 0) {
            log("Selecione uma track antes de criar MIDI Clip.");
            return;
        }

        MidiClip clip = controller.criarMidiClipNaTrack(trackSelecionada, "MIDI Clip");

        if (clip == null) {
            log("Não foi possível criar MIDI Clip.");
            return;
        }

        int clipIndex = controller
                .getTimeline()
                .getTracks()
                .get(trackSelecionada)
                .getMidiClips()
                .size() - 1;

        adicionarBlocoMidiNaTimeline(trackSelecionada, clipIndex, clip.getNome());

        log("MIDI Clip criado: track=" + trackSelecionada + " clip=" + clipIndex);

        PianoRollUI pianoRoll = new PianoRollUI(controller, trackSelecionada, clipIndex);
        pianoRoll.show();
        log("PianoRoll aberto: track=" + trackSelecionada + " clip=" + clipIndex);
    }

    private void adicionarBlocoMidiNaTimeline(int trackIndex, int clipIndex, String nomeClip) {
        Pane linha = timelineRows.get(trackIndex);

        if (linha == null) {
            return;
        }

        Label bloco = new Label("🎹 " + nomeClip);
        bloco.setStyle(
                "-fx-background-color: #2ecc71;" +
                "-fx-text-fill: white;" +
                "-fx-padding: 8;" +
                "-fx-background-radius: 6;" +
                "-fx-font-weight: bold;"
        );

        MidiClip clip = controller.getMidiClip(trackIndex, clipIndex);
        double larguraBloco = clip != null
                ? Math.max(120, clip.getDuracao() * PIXELS_POR_SEGUNDO)
                : 180;

        bloco.setPrefWidth(larguraBloco);
        bloco.setMinHeight(30);
        bloco.setLayoutX(0);
        bloco.setLayoutY(7);
        garantirLarguraTimeline(larguraBloco + 400);

        final double[] mouseOffsetX = new double[1];

        bloco.setOnMousePressed(e -> {
            mouseOffsetX[0] = e.getSceneX() - bloco.getLayoutX();
        });

        bloco.setOnMouseDragged(e -> {
            double novoX = e.getSceneX() - mouseOffsetX[0];

            if (novoX < 0) {
                novoX = 0;
            }

            bloco.setLayoutX(novoX);
            garantirLarguraTimeline(novoX + larguraBloco + 400);
        });

        bloco.setOnMouseReleased(e -> {
            double inicioSegundos = bloco.getLayoutX() / PIXELS_POR_SEGUNDO;

            controller.moverMidiClipNaTimeline(
                    trackIndex,
                    clipIndex,
                    inicioSegundos
            );

            log(
                    "MIDI Clip movido: track=" + trackIndex +
                    " clip=" + clipIndex +
                    " inicio=" + inicioSegundos + "s"
            );
        });

        bloco.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                PianoRollUI pianoRoll = new PianoRollUI(controller, trackIndex, clipIndex);
                pianoRoll.show();
                log("PianoRoll aberto: track=" + trackIndex + " clip=" + clipIndex);
            }
        });

        linha.getChildren().add(bloco);
    }

    private void selecionarInstrumento(String instrumento) {
        if (trackSelecionada < 0) {
            log("Selecione uma track antes de escolher instrumento.");
            return;
        }

        controller.selecionarInstrumento(trackSelecionada, instrumento);

        log("controller.selecionarInstrumento(" + trackSelecionada + ", " + instrumento + ")");
    }

    private void exportarAudio() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exportar áudio");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo WAV", "*.wav"));
        fc.setInitialFileName("kiwistudio-export.wav");

        File file = fc.showSaveDialog(null);

        if (file == null) {
            log("Exportação cancelada.");
            return;
        }

        boolean exportou = controller.exportarAudio(file.getAbsolutePath());
        log("controller.exportarAudio(" + file.getAbsolutePath() + ") -> " + exportou);
    }

    private void iniciarPonteiroTimeline() {
        if (playhead == null) {
            return;
        }

        playhead.setTranslateX(TRACK_HEADER_WIDTH);
        playStartNano = System.nanoTime();

        if (playheadTimer != null) {
            playheadTimer.stop();
        }

        playheadTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double segundos = (now - playStartNano) / 1_000_000_000.0;
                double x = Math.min(larguraTimeline, segundos * PIXELS_POR_SEGUNDO);
                if (x >= larguraTimeline) {
                    stop();
                }
                playhead.setTranslateX(TRACK_HEADER_WIDTH + x);
            }
        };

        playheadTimer.start();
    }

    private void pararPonteiroTimeline(boolean resetar) {
        if (playheadTimer != null) {
            playheadTimer.stop();
        }

        if (resetar && playhead != null) {
            playhead.setTranslateX(TRACK_HEADER_WIDTH);
        }
    }

    private void log(String mensagem) {
        System.out.println(mensagem);

        if (logArea != null) {
            logArea.appendText(mensagem + "\n");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
