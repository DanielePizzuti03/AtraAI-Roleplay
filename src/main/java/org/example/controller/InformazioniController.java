package org.example.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.util.PaginaInformativa;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Schermata delle pagine informative (le Note Legali): mostra le sezioni della pagina, una per scheda.
 * Si apre sia dal Login sia dalla Homepage, e INDIETRO riporta alla schermata di partenza.
 */
public class InformazioniController {
    private static final Logger LOGGER = Logger.getLogger(InformazioniController.class.getName());

    @FXML private Label titoloLabel;
    @FXML private VBox contenuto;

    private String fxmlRitorno;
    private String titoloRitorno;

    /**
     * Mostra la pagina nella finestra del nodo sorgente; INDIETRO tornerà alla vista fxmlRitorno.
     */
    public static void apri(Node sorgente, PaginaInformativa pagina, String fxmlRitorno, String titoloRitorno) {
        Navigazione.vaiA(sorgente, "Informazioni.fxml", pagina.getTitoloFinestra(), InformazioniController.class)
                .ifPresent(controller -> controller.mostra(pagina, fxmlRitorno, titoloRitorno));
    }

    private void mostra(PaginaInformativa pagina, String fxmlRitorno, String titoloRitorno) {
        this.fxmlRitorno = fxmlRitorno;
        this.titoloRitorno = titoloRitorno;
        titoloLabel.setText(pagina.getIntestazione());
        contenuto.getChildren().clear();
        try {
            for (PaginaInformativa.Sezione sezione : pagina.sezioni()) {
                contenuto.getChildren().add(scheda(sezione));
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, e, () -> "Impossibile leggere la pagina " + pagina);
            contenuto.getChildren().add(ElementiGrafici.listaVuota("Impossibile caricare il testo di questa pagina."));
        }
    }

    private static VBox scheda(PaginaInformativa.Sezione sezione) {
        Label titolo = new Label(sezione.titolo());
        titolo.setWrapText(true);
        titolo.setStyle("-fx-text-fill: -atra-titolo; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label testo = new Label(sezione.testo());
        testo.setWrapText(true);
        testo.setLineSpacing(3);
        testo.setStyle("-fx-text-fill: -atra-testo-secondario; -fx-font-size: 14px;");
        VBox scheda = new VBox(8, titolo, testo);
        scheda.setPadding(new Insets(16, 20, 16, 20));
        scheda.setStyle(ElementiGrafici.STILE_CARD);
        return scheda;
    }

    @FXML
    protected void tornaIndietro() {
        Navigazione.vaiA(titoloLabel, fxmlRitorno, titoloRitorno);
    }
}
