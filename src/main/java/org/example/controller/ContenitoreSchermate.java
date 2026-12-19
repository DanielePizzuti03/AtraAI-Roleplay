package org.example.controller;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.transform.Scale;
import javafx.stage.Window;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

/**
 * Radice della finestra principale: contiene la schermata attiva e la ingrandisce in proporzione alla finestra.
 * Le schermate sono disegnate per 1080 x 720: in una finestra più grande testi, campi, pulsanti e foto crescono
 * tutti insieme invece di lasciare spazio vuoto, e la schermata occupa comunque tutta la finestra.
 * Sotto 1080 x 720 non si rimpicciolisce: le schermate si stringono come sempre.
 * <p>
 * Menu ⋮, tendine e suggerimenti sono finestre a parte, che l'ingrandimento non raggiunge: un foglio di stile
 * aggiunto alla scena dà loro un testo ingrandito nella stessa misura.
 */
public final class ContenitoreSchermate extends Pane {
    public static final double LARGHEZZA_SCHERMATA = 1080;
    public static final double ALTEZZA_SCHERMATA = 720;
    // A scatti di 0,05: mentre si trascina il bordo della finestra il foglio di stile cambia di rado
    private static final double SCATTI = 20;
    // Testo di menu e tendine come in stile.css (14px), suggerimenti come in JavaFX (0,85 del testo normale)
    private static final double TESTO_MENU = 14;
    private static final double TESTO_SUGGERIMENTI = 0.85;
    private static final String FOGLIO_FINESTRE_SECONDARIE = """
            .context-menu { -fx-font-size: %1$.1fpx; }
            .context-menu .menu-item { -fx-padding: %2$.1fpx %3$.1fpx %2$.1fpx %4$.1fpx; }
            .combo-box-popup > .list-view { -fx-font-size: %1$.1fpx; }
            .combo-box-popup > .list-view > .virtual-flow > .clipped-container > .sheet > .list-cell {
                -fx-padding: %5$.1fpx %4$.1fpx %5$.1fpx %4$.1fpx;
            }
            .tooltip { -fx-font-size: %6$.1fpx; }
            """;

    private final Scale scala = new Scale(1, 1, 0, 0);
    private Parent schermata;
    private String foglioFinestreSecondarie;

    public ContenitoreSchermate(Parent schermata) {
        mostra(schermata);
        widthProperty().addListener((_, _, _) -> aggiornaIngrandimento());
        heightProperty().addListener((_, _, _) -> aggiornaIngrandimento());
    }

    /**
     * Sostituisce la schermata attiva: la finestra resta com'è, con il suo ingrandimento.
     */
    public void mostra(Parent nuovaSchermata) {
        schermata = nuovaSchermata;
        schermata.getTransforms().setAll(scala);
        getChildren().setAll(schermata);
    }

    public double getIngrandimento() {
        return scala.getX();
    }

    /**
     * L'ingrandimento della finestra principale, per le finestre di dialogo che le si aprono sopra (1 se non c'è).
     */
    public static double ingrandimentoAttuale() {
        for (Window finestra : Window.getWindows()) {
            if (finestra.getScene() != null && finestra.getScene().getRoot() instanceof ContenitoreSchermate contenitore) {
                return contenitore.getIngrandimento();
            }
        }
        return 1;
    }

    /**
     * Il testo normale di JavaFX ingrandito come la finestra principale, scritto per uno stile CSS (es. "20.4px").
     */
    static String testoIngrandito() {
        return String.format(Locale.ROOT, "%.1fpx", Font.getDefault().getSize() * ingrandimentoAttuale());
    }

    // La schermata, già ingrandita, deve coprire la finestra: quindi è grande quanto la finestra diviso l'ingrandimento
    @Override
    protected void layoutChildren() {
        double ingrandimento = scala.getX();
        schermata.resizeRelocate(0, 0, getWidth() / ingrandimento, getHeight() / ingrandimento);
    }

    private void aggiornaIngrandimento() {
        double adatto = Math.min(getWidth() / LARGHEZZA_SCHERMATA, getHeight() / ALTEZZA_SCHERMATA);
        double ingrandimento = Math.max(1, Math.floor(adatto * SCATTI) / SCATTI);
        if (Double.compare(ingrandimento, scala.getX()) != 0) {
            scala.setX(ingrandimento);
            scala.setY(ingrandimento);
            aggiornaFoglioFinestreSecondarie(ingrandimento);
        }
        requestLayout();
    }

    private void aggiornaFoglioFinestreSecondarie(double ingrandimento) {
        Scene scena = getScene();
        if (scena == null) {
            return;
        }
        scena.getStylesheets().remove(foglioFinestreSecondarie);
        foglioFinestreSecondarie = null;
        if (ingrandimento > 1) {
            // Margini delle voci come in stile.css: menu 6 14 6 10 px, tendine 8 10 px
            String css = String.format(Locale.ROOT, FOGLIO_FINESTRE_SECONDARIE, TESTO_MENU * ingrandimento,
                    6 * ingrandimento, 14 * ingrandimento, 10 * ingrandimento, 8 * ingrandimento,
                    Font.getDefault().getSize() * TESTO_SUGGERIMENTI * ingrandimento);
            foglioFinestreSecondarie = "data:text/css;base64,"
                    + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
            scena.getStylesheets().add(foglioFinestreSecondarie);
        }
    }
}
