package kiwistudio.ui;

import kiwistudio.controller.MainController;
import kiwistudio.controller.PianoRollController;
import kiwistudio.model.Nota;

import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PianoRollUI extends Stage {

    private static final double KEY_WIDTH = 82.0;
    private static final double STEP_WIDTH = 34.0;
    private static final double ROW_HEIGHT = 22.0;

    private final PianoRollController controller;
    private final GridPane grid;
    private final Label statusLabel;
    private final Label oitavaLabel;
    private final Map<String, StackPane> cells;

    public PianoRollUI(MainController mainController, int trackIndex, int clipIndex) {
        this.controller = mainController.criarPianoRollController(trackIndex, clipIndex);
        this.grid = new GridPane();
        this.statusLabel = new Label();
        this.oitavaLabel = new Label();
        this.cells = new HashMap<>();

        setTitle("Piano Roll - " + controller.getClip().getNome());
        setScene(new Scene(criarLayout(), 1120, 680));
        atualizarGrid();
    }

    private BorderPane criarLayout() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: #191919;");

        root.setTop(criarTopo());
        root.setCenter(criarEditor());

        return root;
    }

    private VBox criarTopo() {
        Label titulo = new Label("Piano Roll - " + controller.getClip().getNome());
        titulo.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> instrumentos = new ComboBox<>();
        instrumentos.getItems().addAll("Piano", "Guitarra", "Bateria");
        instrumentos.setValue(controller.getInstrumento());
        instrumentos.setOnAction(e -> {
            controller.selecionarInstrumento(instrumentos.getValue());
            atualizarStatus();
        });

        Button oitavaMenos = new Button("- Oitava");
        Button oitavaMais = new Button("+ Oitava");
        Button tocar = new Button("Tocar Clip");
        Button limpar = new Button("Limpar");
        Button fechar = new Button("Fechar");

        oitavaMenos.setOnAction(e -> {
            controller.setOitavaBase(controller.getOitavaBase() - 1);
            atualizarStatus();
        });

        oitavaMais.setOnAction(e -> {
            controller.setOitavaBase(controller.getOitavaBase() + 1);
            atualizarStatus();
        });

        tocar.setOnAction(e -> controller.tocarClip());

        limpar.setOnAction(e -> {
            controller.limparNotas();
            atualizarGrid();
        });

        fechar.setOnAction(e -> close());

        oitavaLabel.setStyle("-fx-text-fill: #dddddd;");
        statusLabel.setStyle("-fx-text-fill: #9bd8b4;");

        HBox controles = new HBox(8,
                new Label("Instrumento:"),
                instrumentos,
                oitavaMenos,
                oitavaMais,
                tocar,
                limpar,
                fechar
        );
        controles.setAlignment(Pos.CENTER_LEFT);
        controles.setStyle("-fx-text-fill: white;");

        VBox topo = new VBox(8, titulo, controles, oitavaLabel, statusLabel);
        topo.setPadding(new Insets(0, 0, 10, 0));

        return topo;
    }

    private ScrollPane criarEditor() {
        grid.setHgap(1);
        grid.setVgap(1);
        grid.setPadding(new Insets(8));
        grid.setStyle("-fx-background-color: #101010;");

        criarCabecalho();
        criarNotas();

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setPannable(true);
        scroll.setFitToWidth(false);
        scroll.setFitToHeight(false);
        scroll.setStyle("-fx-background: #101010; -fx-background-color: #101010;");

        return scroll;
    }

    private void criarCabecalho() {
        Label vazio = criarHeader("");
        grid.add(vazio, 0, 0);

        for (int passo = 0; passo < controller.getQuantidadePassos(); passo++) {
            Label header = criarHeader(String.valueOf(passo + 1));
            grid.add(header, passo + 1, 0);
        }
    }

    private void criarNotas() {
        int linha = 1;

        for (int nota = controller.getNotaMaxima(); nota >= controller.getNotaMinima(); nota--) {
            Label tecla = criarTecla(nota);
            grid.add(tecla, 0, linha);

            for (int passo = 0; passo < controller.getQuantidadePassos(); passo++) {
                StackPane celula = criarCelula(nota, passo);
                cells.put(chave(nota, passo), celula);
                grid.add(celula, passo + 1, linha);
            }

            linha++;
        }
    }

    private Label criarHeader(String texto) {
        Label label = new Label(texto);
        label.setMinSize(STEP_WIDTH, ROW_HEIGHT);
        label.setPrefSize(STEP_WIDTH, ROW_HEIGHT);
        label.setAlignment(Pos.CENTER);
        label.setStyle("-fx-background-color: #252525; -fx-text-fill: #cccccc;");
        return label;
    }

    private Label criarTecla(int midiNote) {
        Label tecla = new Label(controller.nomeDaNota(midiNote));
        tecla.setMinSize(KEY_WIDTH, ROW_HEIGHT);
        tecla.setPrefSize(KEY_WIDTH, ROW_HEIGHT);
        tecla.setAlignment(Pos.CENTER_RIGHT);
        tecla.setPadding(new Insets(0, 8, 0, 0));
        tecla.setStyle(estiloTecla(midiNote));
        tecla.setOnMouseClicked(e -> controller.tocarNota(midiNote));
        return tecla;
    }

    private StackPane criarCelula(int midiNote, int passo) {
        StackPane celula = new StackPane();
        celula.setMinSize(STEP_WIDTH, ROW_HEIGHT);
        celula.setPrefSize(STEP_WIDTH, ROW_HEIGHT);
        celula.setMaxSize(STEP_WIDTH, ROW_HEIGHT);
        celula.setOnMouseClicked(e -> {
            controller.alternarNota(midiNote, passo);
            atualizarGrid();
        });
        return celula;
    }

    private void atualizarGrid() {
        for (int nota = controller.getNotaMinima(); nota <= controller.getNotaMaxima(); nota++) {
            for (int passo = 0; passo < controller.getQuantidadePassos(); passo++) {
                StackPane celula = cells.get(chave(nota, passo));

                if (celula != null) {
                    Nota notaAtiva = controller.encontrarNota(nota, passo);
                    celula.setStyle(estiloCelula(notaAtiva != null, passo));
                }
            }
        }

        atualizarStatus();
    }

    private void atualizarStatus() {
        oitavaLabel.setText("Oitava base: " + controller.getOitavaBase());
        statusLabel.setText(
                "Instrumento: " + controller.getInstrumento()
                + " | Notas: " + controller.getClip().getQuantidadeNotas()
                + " | Passos: " + controller.getQuantidadePassos()
                + " | Duracao do passo: " + String.format("%.2fs", controller.getDuracaoPasso())
        );
    }

    private String estiloTecla(int midiNote) {
        if (controller.notaPreta(midiNote)) {
            return "-fx-background-color: #111111; -fx-text-fill: white; -fx-border-color: #333333;";
        }

        return "-fx-background-color: #e8e8e8; -fx-text-fill: #111111; -fx-border-color: #cfcfcf;";
    }

    private String estiloCelula(boolean ativa, int passo) {
        String background = ativa ? "#2ecc71" : "#1d1d1d";
        String border = passo % 4 == 0 ? "#565656" : "#303030";

        return "-fx-background-color: " + background + ";"
                + "-fx-border-color: " + border + ";"
                + "-fx-border-width: 1;";
    }

    private String chave(int midiNote, int passo) {
        return midiNote + ":" + passo;
    }
}
