package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.applicativo.AutenticazioneController;
import org.example.bean.RegistrazioneBean;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;

import java.util.logging.Level;
import java.util.logging.Logger;

public class RegisterController {

    private static final Logger LOGGER = Logger.getLogger(RegisterController.class.getName());

    @FXML private TextField regUsernameField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regConfirmPasswordField;
    @FXML private CheckBox ageCheckBox;
    @FXML private CheckBox tosCheckBox;
    @FXML private Label registerErrorLabel;

    private final AutenticazioneController autenticazione = new AutenticazioneController();

    @FXML
    protected void handleRegister() {
        RegistrazioneBean dati = new RegistrazioneBean();
        dati.setUsername(regUsernameField.getText());
        dati.setEmail(regEmailField.getText());
        dati.setPassword(regPasswordField.getText());
        dati.setConfermaPassword(regConfirmPasswordField.getText());
        dati.setMaggiorenne(ageCheckBox.isSelected());
        dati.setTosAccettati(tosCheckBox.isSelected());

        try {
            autenticazione.registra(dati);
            registerErrorLabel.setText("");
            Navigazione.vaiA(regUsernameField, "Homepage.fxml", "Centro di Controllo");
        } catch (DatiNonValidiException e) {
            registerErrorLabel.setText(e.getMessage());
        } catch (PersistenzaException e) {
            LOGGER.log(Level.SEVERE, "Registrazione non salvata", e);
            registerErrorLabel.setText("Impossibile salvare il nuovo account: riprova.");
        }
    }

    @FXML
    protected void switchToLogin() {
        Navigazione.vaiA(regUsernameField, "Login.fxml", "Login");
    }

    @FXML
    protected void showTOS() {
        TosController.mostra();
    }
}
