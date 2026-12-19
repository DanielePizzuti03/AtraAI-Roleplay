package org.example.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.config.Configurazione;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cambio di schermata centralizzato (principio DRY): prima ogni controller
 * ripeteva lo stesso blocco FXMLLoader + Stage + Scene.
 * <p>
 * Le schermate si alternano nella stessa scena, dentro {@link ContenitoreSchermate}: così la finestra resta grande
 * (o ingrandita) come l'ha lasciata l'utente, e ogni schermata si ingrandisce in proporzione alla finestra.
 */
public final class Navigazione {
    private static final Logger LOGGER = Logger.getLogger(Navigazione.class.getName());
    private static final String CARTELLA_VISTE = "/org/example/";
    // Prima i colori (variabili -atra-*), poi le regole che li usano
    private static final String[] FOGLI_DI_STILE = {"colori.css", "stile.css"};

    private Navigazione() {
    }

    public static void vaiA(Node sorgente, String fxml, String titolo) {
        vaiA(sorgente, fxml, titolo, Object.class);
    }

    /**
     * Mostra la vista nella finestra che contiene il nodo e restituisce il suo controller grafico,
     * utile per passargli dati (es. il bot da modificare).
     */
    public static <T> Optional<T> vaiA(Node sorgente, String fxml, String titolo, Class<T> tipoController) {
        Scene scena = sorgente.getScene();
        Stage stage = (Stage) scena.getWindow();
        FXMLLoader loader = new FXMLLoader(vista(fxml));
        try {
            Parent schermata = loader.load();
            if (scena.getRoot() instanceof ContenitoreSchermate contenitore) {
                contenitore.mostra(schermata);
            } else {
                scena.setRoot(schermata);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, e, () -> "Errore nel caricamento di " + fxml);
            Avvisi.errore("Impossibile aprire la schermata " + fxml + ".");
            return Optional.empty();
        }
        stage.setTitle(titolo(titolo));
        return Optional.of(tipoController.cast(loader.getController()));
    }

    public static URL vista(String fxml) {
        return Objects.requireNonNull(Navigazione.class.getResource(CARTELLA_VISTE + fxml), fxml);
    }

    /**
     * La scena della finestra principale: 1080 x 720 quando la finestra non è ingrandita, la misura per cui
     * sono disegnate le schermate.
     */
    public static Scene scenaPrincipale(Parent schermata) {
        return nuovaScena(new ContenitoreSchermate(schermata),
                ContenitoreSchermate.LARGHEZZA_SCHERMATA, ContenitoreSchermate.ALTEZZA_SCHERMATA);
    }

    /**
     * Ogni scena dell'app nasce da qui, così riceve i fogli di stile.
     */
    public static Scene nuovaScena(Parent radice) {
        return conStile(new Scene(radice));
    }

    public static Scene nuovaScena(Parent radice, double larghezza, double altezza) {
        return conStile(new Scene(radice, larghezza, altezza));
    }

    private static Scene conStile(Scene scena) {
        for (String foglio : FOGLI_DI_STILE) {
            scena.getStylesheets().add(vista(foglio).toExternalForm());
        }
        return scena;
    }

    /**
     * Titolo della finestra; nella versione demo lo ricorda all'utente.
     */
    public static String titolo(String sezione) {
        return "AtraAI - " + sezione + (Configurazione.isDemo() ? " [DEMO]" : "");
    }
}
