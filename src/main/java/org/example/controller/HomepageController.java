package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.example.applicativo.AutenticazioneController;
import org.example.bean.UtenteBean;
import org.example.util.PaginaInformativa;

import java.net.URL;
import java.util.ResourceBundle;

public class HomepageController implements Initializable {
    private static final String VISTA = "Homepage.fxml";
    private static final String TITOLO = "Centro di Controllo";

    @FXML private Button logoutButton;
    @FXML private Button chatButton;
    @FXML private Button profiloButton;
    @FXML private Button botButton;
    @FXML private Button personaButton;
    @FXML private Button moderazioneButton;
    @FXML private Label benvenutoLabel;

    private final AutenticazioneController autenticazione = new AutenticazioneController();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        UtenteBean utente = autenticazione.utenteCorrente();
        benvenutoLabel.setText("Benvenuto, " + utente.username());
        // Il pannello di moderazione esiste solo per l'amministratore
        moderazioneButton.setVisible(utente.amministratore());
        moderazioneButton.setManaged(utente.amministratore());
    }

    /**
     * Si esce solo dopo una conferma: il tasto è in un angolo e un clic per sbaglio riporterebbe al Login.
     */
    @FXML
    protected void handleLogout() {
        if (Avvisi.conferma("Vuoi davvero uscire dal tuo account?")) {
            autenticazione.logout();
            Navigazione.vaiA(logoutButton, "Login.fxml", "Login");
        }
    }

    // Pagina informativa: INDIETRO riporta qui, senza dover uscire dall'account
    @FXML
    protected void apriNoteLegali() {
        InformazioniController.apri(benvenutoLabel, PaginaInformativa.NOTE_LEGALI, VISTA, TITOLO);
    }

    @FXML
    protected void switchToChat() {
        Navigazione.vaiA(chatButton, "Chat.fxml", "Le Tue Chat");
    }

    @FXML
    protected void apriProfilo() {
        Navigazione.vaiA(profiloButton, "Profilo.fxml", "Il Tuo Profilo");
    }

    @FXML
    protected void switchToLibreria() {
        Navigazione.vaiA(botButton, "LibreriaBot.fxml", "Libreria Bot");
    }

    @FXML
    protected void switchToIdentita() {
        Navigazione.vaiA(personaButton, "LibreriaPersona.fxml", "Libreria Identità");
    }

    @FXML
    protected void apriModerazione() {
        Navigazione.vaiA(moderazioneButton, "Moderazione.fxml", "Moderazione Bot");
    }
}
