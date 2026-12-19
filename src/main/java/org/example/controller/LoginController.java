package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.applicativo.AutenticazioneController;
import org.example.bean.CredenzialiBean;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.util.PaginaInformativa;

import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginController {

    private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AutenticazioneController autenticazione = new AutenticazioneController();

    @FXML
    protected void handleLogin() {
        CredenzialiBean credenziali = new CredenzialiBean(usernameField.getText(), passwordField.getText());
        try {
            autenticazione.login(credenziali);
            errorLabel.setText("");
            Navigazione.vaiA(usernameField, "Homepage.fxml", "Centro di Controllo");
        } catch (DatiNonValidiException e) {
            // L'errore resta in rosso sotto il form, senza finestre in più
            errorLabel.setText(e.getMessage());
            passwordField.clear();
        } catch (PersistenzaException e) {
            LOGGER.log(Level.SEVERE, "Impossibile leggere gli utenti", e);
            errorLabel.setText("Errore nella lettura dei dati: riprova.");
        }
    }

    @FXML
    protected void switchToRegister() {
        Navigazione.vaiA(usernameField, "Register.fxml", "Registrazione");
    }

    @FXML
    protected void apriNoteLegali() {
        InformazioniController.apri(usernameField, PaginaInformativa.NOTE_LEGALI, "Login.fxml", "Login");
    }
}
