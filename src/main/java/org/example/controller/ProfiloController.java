package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import org.example.applicativo.AutenticazioneController;
import org.example.applicativo.NotificheController;
import org.example.bean.NotificaBean;
import org.example.bean.UtenteBean;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignS;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class ProfiloController implements Initializable {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int ICONA_COMUNICAZIONE = 16;

    @FXML private Label usernameLabel;
    @FXML private Label emailLabel;
    @FXML private ListView<NotificaBean> comunicazioniList;

    private final AutenticazioneController autenticazione = new AutenticazioneController();
    private final NotificheController notifiche = new NotificheController();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        UtenteBean utente = autenticazione.utenteCorrente();
        usernameLabel.setText("Username: " + utente.username() + (utente.amministratore() ? "  (Amministratore)" : ""));
        emailLabel.setText("Email: " + utente.email());

        comunicazioniList.setPlaceholder(ElementiGrafici.listaVuota("Nessuna comunicazione."));
        comunicazioniList.setCellFactory(_ -> cellaComunicazione());
        Avvisi.calcola(notifiche::elencaNotifiche).ifPresent(comunicazioniList.getItems()::setAll);
        // Aprendo il profilo le comunicazioni risultano lette
        Avvisi.esegui(notifiche::segnaTutteLette);
    }

    /**
     * Una comunicazione dell'elenco: l'icona dell'esito, poi data e testo.
     */
    private static ListCell<NotificaBean> cellaComunicazione() {
        return new ListCell<>() {
            @Override
            protected void updateItem(NotificaBean notifica, boolean vuota) {
                super.updateItem(notifica, vuota);
                boolean niente = vuota || notifica == null;
                setText(niente ? null : formatta(notifica));
                setGraphic(niente ? null : icona(notifica));
            }
        };
    }

    private static String formatta(NotificaBean notifica) {
        return (notifica.letta() ? "" : "[NUOVA] ") + notifica.data().format(FORMATO_DATA) + "  " + notifica.testo();
    }

    private static Icona icona(NotificaBean notifica) {
        return switch (notifica.tipo()) {
            case BOT_APPROVATO -> Icona.colorata(MaterialDesignC.CHECK_CIRCLE, "-atra-conferma", ICONA_COMUNICAZIONE);
            case BOT_RIFIUTATO -> Icona.colorata(MaterialDesignC.CLOSE_CIRCLE, ElementiGrafici.ROSSO, ICONA_COMUNICAZIONE);
            case BOT_DA_REVISIONARE -> Icona.colorata(MaterialDesignS.SHIELD_ACCOUNT, ElementiGrafici.GIALLO, ICONA_COMUNICAZIONE);
        };
    }

    @FXML
    protected void tornaIndietro() {
        Navigazione.vaiA(usernameLabel, "Homepage.fxml", "Centro di Controllo");
    }
}
