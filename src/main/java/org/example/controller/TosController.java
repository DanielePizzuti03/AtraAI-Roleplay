package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.util.PaginaInformativa;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Finestra dei Termini di Servizio, aperta dalla Registrazione.
 */
public class TosController {
    private static final Logger LOGGER = Logger.getLogger(TosController.class.getName());

    @FXML
    private Button closeButton;
    @FXML
    private TextArea testoTos;

    @FXML
    public void initialize() throws IOException {
        testoTos.setText(PaginaInformativa.TOS.sezioni().stream()
                .map(sezione -> sezione.titolo() + "\n" + sezione.testo())
                .collect(Collectors.joining("\n\n")));
    }

    /**
     * Apre i TOS in una finestra a parte che blocca le altre finché non viene chiusa.
     */
    public static void mostra() {
        try {
            Stage finestra = new Stage();
            finestra.setTitle("TOS - AtraAI");
            finestra.setScene(Navigazione.nuovaScena(new FXMLLoader(Navigazione.vista("Tos.fxml")).load()));
            finestra.initModality(Modality.APPLICATION_MODAL);
            finestra.showAndWait();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Errore nel caricamento di Tos.fxml", e);
            Avvisi.errore("Impossibile aprire i Termini di Servizio.");
        }
    }

    @FXML
    protected void closeWindow() {
        // Recupera la "Finestra" (Stage) a cui appartiene il bottone e la chiude
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }
}
