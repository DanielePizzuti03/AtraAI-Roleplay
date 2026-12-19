package org.example.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Finestre di dialogo e gestione in un solo punto delle eccezioni che arrivano
 * dai controller applicativi: i dati non validi vengono spiegati all'utente,
 * gli errori di persistenza vengono anche registrati nel log.
 */
public final class Avvisi {
    private static final Logger LOGGER = Logger.getLogger(Avvisi.class.getName());

    @FunctionalInterface
    public interface Operazione {
        void esegui() throws DatiNonValidiException, PersistenzaException;
    }

    @FunctionalInterface
    public interface Calcolo<T> {
        T calcola() throws DatiNonValidiException, PersistenzaException;
    }

    private Avvisi() {
    }

    /**
     * @return true se l'operazione è andata a buon fine
     */
    public static boolean esegui(Operazione operazione) {
        return calcola(() -> {
            operazione.esegui();
            return Boolean.TRUE;
        }).isPresent();
    }

    /**
     * @return il risultato, oppure vuoto se c'è stato un errore (già mostrato all'utente)
     */
    public static <T> Optional<T> calcola(Calcolo<T> calcolo) {
        try {
            return Optional.ofNullable(calcolo.calcola());
        } catch (DatiNonValidiException e) {
            errore(e.getMessage());
        } catch (PersistenzaException e) {
            LOGGER.log(Level.SEVERE, "Errore di persistenza", e);
            errore("Non è stato possibile leggere o salvare i dati.\n" + e.getMessage());
        }
        return Optional.empty();
    }

    public static void errore(String messaggio) {
        mostra(Alert.AlertType.ERROR, "Attenzione", messaggio);
    }

    public static void info(String messaggio) {
        mostra(Alert.AlertType.INFORMATION, "AtraAI", messaggio);
    }

    public static boolean conferma(String domanda) {
        Alert alert = preparato(new Alert(Alert.AlertType.CONFIRMATION, domanda, ButtonType.OK, ButtonType.CANCEL));
        alert.setTitle("Conferma");
        alert.setHeaderText(null);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private static void mostra(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = preparato(new Alert(tipo, messaggio, ButtonType.OK));
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * Le finestre di dialogo sono finestre a parte: il testo si ingrandisce come la finestra principale
     * ({@link ContenitoreSchermate}), così non restano minuscole sopra una schermata ingrandita.
     */
    private static <D extends Dialog<?>> D preparato(D dialogo) {
        if (ContenitoreSchermate.ingrandimentoAttuale() > 1) {
            dialogo.getDialogPane().setStyle("-fx-font-size: " + ContenitoreSchermate.testoIngrandito() + ";");
        }
        return dialogo;
    }
}
