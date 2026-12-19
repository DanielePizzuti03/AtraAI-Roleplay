package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.applicativo.GestioneBotController;
import org.example.applicativo.GestionePersonaController;
import org.example.applicativo.GestioneRoleplayController;
import org.example.bean.BotBean;
import org.example.bean.ModelloBean;
import org.example.bean.PersonaBean;

import java.net.URL;
import java.util.ResourceBundle;

public class CreaRoleplayController implements Initializable {

    @FXML private ComboBox<BotBean> botComboBox;
    @FXML private ComboBox<PersonaBean> personaComboBox;
    @FXML private ComboBox<ModelloBean> modelloComboBox;
    @FXML private CheckBox legalCheckBox;

    // Scheda descrittiva del modello selezionato
    @FXML private VBox schedaModello;
    @FXML private Label descrizioneModelloLabel;

    private final GestioneBotController gestioneBot = new GestioneBotController();
    private final GestionePersonaController gestionePersona = new GestionePersonaController();
    private final GestioneRoleplayController gestioneRoleplay = new GestioneRoleplayController();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Le nostre "Pizze", ognuna con la sua icona
        ElementiGrafici.preparaScelta(modelloComboBox, ModelloBean::nome, ModelloBean::icona);
        modelloComboBox.getItems().setAll(gestioneRoleplay.elencaModelli());
        modelloComboBox.valueProperty().addListener((_, _, scelto) -> mostraScheda(scelto));

        // Bot e Persona sono quelli dell'utente: per il roleplay servono bot già approvati
        ElementiGrafici.preparaScelta(botComboBox, BotBean::getNome);
        ElementiGrafici.preparaScelta(personaComboBox, PersonaBean::getNome);
        Avvisi.calcola(gestioneBot::elencaBotUtilizzabili).ifPresent(bots -> {
            botComboBox.getItems().setAll(bots);
            if (bots.isEmpty()) {
                botComboBox.setPromptText("Nessun bot approvato: creane uno e attendi l'approvazione");
            }
        });
        Avvisi.calcola(gestionePersona::elencaPersona).ifPresent(persone -> {
            personaComboBox.getItems().setAll(persone);
            if (persone.isEmpty()) {
                personaComboBox.setPromptText("Nessuna identità: creane una dalla Libreria Persona");
            }
        });
    }

    private void mostraScheda(ModelloBean modello) {
        boolean visibile = modello != null;
        schedaModello.setVisible(visibile);
        schedaModello.setManaged(visibile);
        if (!visibile) {
            return;
        }
        descrizioneModelloLabel.setText(modello.descrizione());
    }

    @FXML
    protected void annulla() {
        Navigazione.vaiA(botComboBox, "Chat.fxml", "Le Tue Chat");
    }

    @FXML
    protected void crea() {
        BotBean bot = botComboBox.getValue();
        PersonaBean persona = personaComboBox.getValue();
        ModelloBean modello = modelloComboBox.getValue();
        if (bot == null || persona == null || modello == null) {
            Avvisi.errore("Scegli un bot, una persona e un modello IA.");
            return;
        }
        if (!legalCheckBox.isSelected()) {
            Avvisi.errore("Devi accettare la dichiarazione sull'uso lecito della chat.");
            return;
        }
        Avvisi.calcola(() -> gestioneRoleplay.creaRoleplay(bot.getId(), persona.getId(), modello.codice()))
                .ifPresent(roleplay -> AzioniSchede.apriChat(legalCheckBox, roleplay.id()));
    }
}
