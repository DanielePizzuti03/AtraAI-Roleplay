package org.example.controller;

import javafx.beans.binding.Bindings;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Un'icona del pacchetto Material Design 2 (libreria Ikonli), usata per pulsanti, menu e modelli.
 * È un nodo di testo disegnato con un font di icone: resta nitida a ogni ingrandimento e si colora come il testo.
 * Si mette come graphic di pulsanti, etichette e voci di menu, anche negli FXML:
 * {@code <graphic><Icona iconLiteral="mdi2c-cog" /></graphic>}. I codici sono quelli del catalogo di Ikonli.
 * <p>
 * Prende da sola il colore e la grandezza del testo che accompagna, anche quando cambiano (passaggio del mouse,
 * voci in rosso, menu ingranditi). Quella creata con {@link #colorata} tiene invece un colore suo.
 */
public final class Icona extends FontIcon {
    // Le icone hanno un piccolo margine interno: un po' più grandi del testo sembrano alte quanto le maiuscole
    private static final double PROPORZIONE = 1.25;

    private boolean seguiTesto = true;

    /**
     * Per gli FXML, che poi impostano il codice con iconLiteral.
     */
    public Icona() {
        ascoltaSchermata();
    }

    public Icona(Ikon icona) {
        super(icona);
        ascoltaSchermata();
    }

    /**
     * @param codice il codice dell'icona, es. "mdi2p-pizza"
     */
    public Icona(String codice) {
        super(codice);
        ascoltaSchermata();
    }

    /**
     * Mette l'icona davanti al testo del controllo e restituisce il controllo, per usarlo subito.
     */
    public static <L extends Labeled> L su(L controllo, Ikon icona) {
        controllo.setGraphic(new Icona(icona));
        return controllo;
    }

    public static <L extends Labeled> L su(L controllo, String codice) {
        controllo.setGraphic(new Icona(codice));
        return controllo;
    }

    /**
     * Un'icona con un colore suo, che non segue il testo accanto (es. un'icona dentro un testo a più colori).
     *
     * @param colore un colore CSS o una variabile -atra-* di colori.css
     */
    public static Icona colorata(Ikon icona, String colore, int grandezza) {
        return colora(new Icona(icona), colore, grandezza);
    }

    public static Icona colorata(String codice, String colore, int grandezza) {
        return colora(new Icona(codice), colore, grandezza);
    }

    /**
     * Il colore si aggiunge allo stile senza sostituirlo: Ikonli ci ha già scritto il font delle icone.
     */
    private static Icona colora(Icona icona, String colore, int grandezza) {
        icona.seguiTesto = false;
        icona.setIconSize(grandezza);
        String stile = icona.getStyle().strip();
        icona.setStyle(stile + (stile.isEmpty() || stile.endsWith(";") ? "" : ";") + " -fx-icon-color: " + colore + ";");
        return icona;
    }

    /**
     * Il testo accanto si conosce solo quando l'icona entra nella schermata: JavaFX la mette dentro il pulsante
     * o la voce di menu quando li disegna per la prima volta.
     */
    private void ascoltaSchermata() {
        sceneProperty().addListener((_, _, scena) -> {
            if (scena != null && seguiTesto) {
                seguiIlTesto();
            }
        });
    }

    private void seguiIlTesto() {
        Labeled testo = testoAccanto();
        if (testo != null) {
            iconColorProperty().bind(testo.textFillProperty());
            iconSizeProperty().bind(Bindings.createIntegerBinding(
                    () -> (int) Math.round(testo.getFont().getSize() * PROPORZIONE), testo.fontProperty()));
        }
    }

    /**
     * Il testo che l'icona accompagna: il controllo di cui è il graphic, oppure l'etichetta della sua voce di menu
     * (nei menu JavaFX mette l'icona e il testo della voce uno accanto all'altro, nello stesso contenitore).
     */
    private Labeled testoAccanto() {
        for (Parent antenato = getParent(); antenato != null; antenato = antenato.getParent()) {
            if (antenato instanceof Labeled controllo && controllo.getGraphic() == this) {
                return controllo;
            }
            if (antenato.getStyleClass().contains("menu-item")) {
                return antenato.getChildrenUnmodifiable().stream()
                        .filter(Labeled.class::isInstance).map(Labeled.class::cast).findFirst().orElse(null);
            }
        }
        return null;
    }
}
