package org.example.controller;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.StringConverter;
import org.example.bean.ModelloBean;
import org.example.model.LimiteTesto;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Pezzi grafici riusati dalle liste generate da codice (librerie, chat e moderazione).
 * I colori sono le variabili -atra-* di colori.css.
 */
public final class ElementiGrafici {
    public static final String STILE_CARD = "-fx-background-color: -atra-scheda; -fx-background-radius: 10; "
            + "-fx-border-color: -atra-bordo; -fx-border-radius: 10;";
    public static final String ROSSO = "-atra-pericolo";
    public static final String GIALLO = "-atra-avviso";
    private static final String SENZA_SCELTA = "senza-scelta";
    private static final double MARGINE_RISOLUZIONE = 2.5;
    private static final double LATO_SFONDO = 2560;

    private ElementiGrafici() {
    }

    /**
     * Testo di roleplay: le parti tra asterischi (azioni e pensieri) in corsivo e di un colore più tenue.
     */
    public static TextFlow testoRoleplay(String testo, String coloreDialogo, String coloreAzioni) {
        TextFlow flusso = new TextFlow();
        String[] parti = testo.split("\\*", -1);
        for (int i = 0; i < parti.length; i++) {
            if (!parti[i].isEmpty()) {
                boolean azione = i % 2 == 1;
                Text pezzo = new Text(parti[i]);
                pezzo.setStyle("-fx-font-size: 16px; -fx-fill: " + (azione ? coloreAzioni : coloreDialogo) + ";"
                        + (azione ? " -fx-font-style: italic;" : ""));
                flusso.getChildren().add(pezzo);
            }
        }
        return flusso;
    }

    /**
     * Mostra nell'etichetta il modello con la sua icona.
     */
    public static void mostraModello(Label etichetta, ModelloBean modello) {
        Icona.su(etichetta, modello.icona()).setText(modello.nome());
    }

    /**
     * L'identità e il modello di una chat, ognuno con la sua icona, nelle schede delle chat.
     *
     * @param etichetta crea un'etichetta con lo stile della GUI
     */
    public static HBox personaEModello(String persona, ModelloBean modello, Function<String, Label> etichetta) {
        HBox riga = new HBox(14, Icona.su(etichetta.apply(persona), MaterialDesignD.DRAMA_MASKS),
                Icona.su(etichetta.apply(modello.nome()), modello.icona()));
        riga.setAlignment(Pos.CENTER_LEFT);
        return riga;
    }

    /**
     * Prepara una ComboBox: come mostrarne le voci, il cursore a manina e la classe senza-scelta (vedi stile.css),
     * presente finché non si sceglie nulla. Serve perché JavaFX segna come ":filled" anche la casella
     * che mostra il suggerimento, quindi da CSS non si potrebbe renderlo più tenue del valore scelto.
     */
    public static <T> void preparaScelta(ComboBox<T> combo, Function<T, String> etichetta) {
        combo.setConverter(convertitore(etichetta));
        combo.setCursor(Cursor.HAND);
        segnaSenzaScelta(combo, combo.getValue() == null);
        combo.valueProperty().addListener((_, _, scelto) -> segnaSenzaScelta(combo, scelto == null));
    }

    /**
     * Come sopra, con l'icona di ogni voce (es. quella del modello) sia nell'elenco sia nella voce scelta.
     *
     * @param icona il codice dell'icona di una voce
     */
    public static <T> void preparaScelta(ComboBox<T> combo, Function<T, String> etichetta, Function<T, String> icona) {
        preparaScelta(combo, etichetta);
        combo.setCellFactory(_ -> cellaConIcona(etichetta, icona));
        combo.setButtonCell(cellaConIcona(etichetta, icona));
    }

    private static <T> ListCell<T> cellaConIcona(Function<T, String> etichetta, Function<T, String> icona) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T oggetto, boolean vuota) {
                super.updateItem(oggetto, vuota);
                boolean niente = vuota || oggetto == null;
                setText(niente ? null : etichetta.apply(oggetto));
                setGraphic(niente ? null : new Icona(icona.apply(oggetto)));
            }
        };
    }

    private static void segnaSenzaScelta(ComboBox<?> combo, boolean senzaScelta) {
        combo.getStyleClass().remove(SENZA_SCELTA);
        if (senzaScelta) {
            combo.getStyleClass().add(SENZA_SCELTA);
        }
    }

    /**
     * Come mostrare un oggetto in una ComboBox (le combo dell'app non sono modificabili a mano).
     */
    private static <T> StringConverter<T> convertitore(Function<T, String> etichetta) {
        return new StringConverter<>() {
            @Override
            public String toString(T oggetto) {
                return oggetto == null ? "" : etichetta.apply(oggetto);
            }

            @Override
            public T fromString(String testo) {
                return null;
            }
        };
    }

    /**
     * Mostra una foto grande larghezza × altezza, ritagliata al centro con quelle proporzioni:
     * così in un cerchio o in una scheda non si deforma. La foto si carica già rimpicciolita
     * (con un margine per gli schermi ad alta densità): non serve tutta la risoluzione.
     *
     * @return false se la foto manca, è stata spostata o non si legge: chi chiama mostra il segnaposto
     */
    public static boolean mostraFoto(ImageView vista, String percorso, double larghezza, double altezza) {
        File file = new File(percorso);
        Image immagine = percorso.isEmpty() || !file.isFile()
                ? null
                : new Image(file.toURI().toString(), Math.max(larghezza, altezza) * MARGINE_RISOLUZIONE, 0, true, true);
        boolean presente = immagine != null && !immagine.isError();
        if (presente) {
            double proporzione = larghezza / altezza;
            double w = Math.min(immagine.getWidth(), immagine.getHeight() * proporzione);
            double h = w / proporzione;
            vista.setViewport(new Rectangle2D((immagine.getWidth() - w) / 2, (immagine.getHeight() - h) / 2, w, h));
            vista.setFitWidth(larghezza);
            vista.setFitHeight(altezza);
            vista.setImage(immagine);
        }
        vista.setVisible(presente);
        return presente;
    }

    /**
     * Lo sfondo della chat con la foto del bot, sopra il colore indicato: copre tutta la schermata, ritagliato
     * al centro. La foto si carica già ridotta (lato lungo al massimo LATO_SFONDO pixel, la risoluzione degli
     * schermi più grandi): così anche una foto da 15 MB resta nitida ma occupa poca memoria.
     *
     * @return vuoto se la foto manca, è stata spostata o non si legge
     */
    public static Optional<Background> sfondoConFoto(String percorso, Paint colore) {
        File file = new File(percorso);
        if (percorso.isEmpty() || !file.isFile()) {
            return Optional.empty();
        }
        Image immagine = new Image(file.toURI().toString(), LATO_SFONDO, LATO_SFONDO, true, true);
        if (immagine.isError()) {
            return Optional.empty();
        }
        BackgroundImage foto = new BackgroundImage(immagine, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO,
                false, false, false, true));
        return Optional.of(new Background(new BackgroundFill[]{new BackgroundFill(colore, CornerRadii.EMPTY, Insets.EMPTY)},
                new BackgroundImage[]{foto}));
    }

    /**
     * Un messaggio su una riga sola e accorciato, per le anteprime nelle schede delle chat.
     */
    public static String anteprima(String testo, int lunghezzaMassima) {
        String rigaUnica = testo.replace('\n', ' ').strip();
        return rigaUnica.length() > lunghezzaMassima ? rigaUnica.substring(0, lunghezzaMassima) + "…" : rigaUnica;
    }

    /**
     * Limita un campo a un numero di caratteri: oltre non si scrive, e di un testo incollato troppo lungo
     * si tiene la parte che ci sta, così quello che si è scritto non va perso. Le emoji vengono scartate
     * (vedi LimiteTesto: costano troppi token al modello).
     */
    public static void limitaCaratteri(TextInputControl campo, int massimo) {
        campo.setTextFormatter(new TextFormatter<String>(modifica -> limita(modifica, massimo)));
    }

    private static TextFormatter.Change limita(TextFormatter.Change modifica, int massimo) {
        String senzaEmoji = senzaEmoji(modifica.getText());
        if (senzaEmoji.length() != modifica.getText().length()) {
            modifica.setText(senzaEmoji);
        }
        int eccesso = modifica.getControlNewText().length() - massimo;
        if (eccesso <= 0) {
            return modifica;
        }
        String inserito = modifica.getText();
        if (eccesso > inserito.length()) {
            return null;
        }
        modifica.setText(inserito.substring(0, inserito.length() - eccesso));
        return modifica;
    }

    private static String senzaEmoji(String testo) {
        StringBuilder pulito = new StringBuilder(testo.length());
        testo.codePoints().filter(c -> !LimiteTesto.isEmoji(c)).forEach(pulito::appendCodePoint);
        return pulito.toString();
    }

    /**
     * Il contatore "usati / massimo caratteri" di un campo, aggiornato mentre si scrive.
     */
    private static Label contatoreCaratteri(TextInputControl campo, int massimo) {
        Label contatore = new Label();
        contatore.textProperty().bind(Bindings.createStringBinding(
                () -> campo.getLength() + " / " + massimo + " caratteri", campo.textProperty()));
        return contatore;
    }

    /**
     * Limita il campo e mette il suo contatore subito dopo, nel contenitore che già lo ospita
     * (sotto il campo in una colonna, accanto in una riga).
     *
     * @return il contatore, per chi vuole mostrarlo solo in certi casi
     */
    public static Label limitaConContatore(TextInputControl campo, int massimo) {
        limitaCaratteri(campo, massimo);
        Label contatore = contatoreCaratteri(campo, massimo);
        contatore.setStyle("-fx-text-fill: -atra-testo-spento; -fx-font-size: 11px;");
        contatore.setMaxWidth(Double.MAX_VALUE);
        contatore.setAlignment(Pos.CENTER_RIGHT);
        Pane contenitore = (Pane) campo.getParent();
        contenitore.getChildren().add(contenitore.getChildren().indexOf(campo) + 1, contatore);
        return contatore;
    }

    public static HBox card() {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMinHeight(70.0);
        card.setPadding(new Insets(12, 20, 12, 20));
        card.setStyle(STILE_CARD);
        return card;
    }

    public static Label titolo(String testo) {
        Label label = new Label(testo);
        label.setStyle("-fx-text-fill: -atra-testo; -fx-font-size: 18px; -fx-font-weight: bold;");
        return label;
    }

    public static Label testo(String testo, String colore) {
        Label label = new Label(testo);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + colore + "; -fx-font-size: 12px;");
        return label;
    }

    public static Label listaVuota(String messaggio) {
        Label label = new Label(messaggio);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: -atra-testo-tenue; -fx-font-size: 14px;");
        return label;
    }

    /**
     * Riempie un elenco vuoto con una scheda per elemento, oppure con il messaggio se non ce ne sono.
     */
    public static <T> void riempi(Pane elenco, List<T> elementi, String messaggioVuoto, Function<T, Node> scheda) {
        if (elementi.isEmpty()) {
            elenco.getChildren().add(listaVuota(messaggioVuoto));
        }
        elementi.forEach(elemento -> elenco.getChildren().add(scheda.apply(elemento)));
    }

    public static Region spazio() {
        Region spazio = new Region();
        HBox.setHgrow(spazio, Priority.ALWAYS);
        return spazio;
    }

    public static MenuItem voce(Ikon icona, String testo, Runnable azione) {
        MenuItem voce = new MenuItem(testo, new Icona(icona));
        voce.setOnAction(e -> azione.run());
        return voce;
    }

    /**
     * Voce in rosso (classe voce-pericolosa di stile.css), per le azioni che cancellano qualcosa:
     * chiedono sempre conferma prima.
     */
    public static MenuItem vocePericolosa(Ikon icona, String testo, Runnable azione) {
        MenuItem voce = voce(icona, testo, azione);
        voce.getStyleClass().add("voce-pericolosa");
        return voce;
    }

    /**
     * Menu con i tre puntini, senza la freccia ▾ (classe menu-icona di stile.css): l'icona basta ad aprirlo.
     * Il clic sul menu non arriva alla scheda che lo contiene, che magari si apre al clic.
     */
    public static MenuButton menuAzioni(MenuItem... voci) {
        MenuButton menu = new MenuButton(null, new Icona(MaterialDesignD.DOTS_VERTICAL));
        menu.getStyleClass().add("menu-icona");
        menu.setCursor(Cursor.HAND);
        menu.getItems().addAll(voci);
        menu.addEventHandler(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);
        return menu;
    }

    /**
     * Scheda che si apre con un clic in un punto qualsiasi (la chat, o il modulo di bot e identità);
     * il suo menu ⋮ resta a parte.
     */
    public static void apriAlClic(Node scheda, Runnable apri) {
        scheda.setCursor(Cursor.HAND);
        scheda.setOnMouseClicked(e -> apri.run());
    }
}
