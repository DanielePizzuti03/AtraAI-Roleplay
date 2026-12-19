package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.applicativo.GestionePersonaController;
import org.example.bean.PersonaBean;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller grafico della Libreria Persona: le identità dell'utente in elenco; cliccandone una
 * si apre il modulo con i suoi dati. Le voci del menu a tre puntini sono in {@link AzioniSchede}.
 */
public class LibreriaPersonaController implements Initializable {

    @FXML private VBox listaPersonaContainer;
    @FXML private Button backButton;
    @FXML private Button nuovaPersonaButton;

    private final GestionePersonaController gestione = new GestionePersonaController();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        aggiornaVista();
    }

    private void aggiornaVista() {
        listaPersonaContainer.getChildren().clear();
        Avvisi.calcola(gestione::elencaPersona).ifPresent(persone -> ElementiGrafici.riempi(listaPersonaContainer, persone,
                "Non hai ancora creato nessuna identità: premi + CREA PERSONA.", this::creaCard));
    }

    private HBox creaCard(PersonaBean persona) {
        // Badge sesso ed età (es. "M - 24")
        Label badge = new Label(persona.getSesso() + " - " + persona.getEta());
        badge.setStyle("-fx-background-color: #313244; -fx-text-fill: #cdd6f4; -fx-font-size: 12px; "
                + "-fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 10;");

        HBox card = ElementiGrafici.card();
        card.getChildren().addAll(
                ElementiGrafici.titolo(persona.getNome()),
                ElementiGrafici.spazio(),
                badge,
                ElementiGrafici.menuAzioni(AzioniSchede.perPersona(persona, listaPersonaContainer, this::aggiornaVista)));
        ElementiGrafici.apriAlClic(card, () -> AzioniSchede.apriModificaPersona(listaPersonaContainer, persona.getId()));
        return card;
    }

    // ==================== NAVIGAZIONE ====================

    @FXML
    protected void tornaIndietro() {
        Navigazione.vaiA(backButton, "Homepage.fxml", "Centro di Controllo");
    }

    @FXML
    protected void apriCreazionePersona() {
        Navigazione.vaiA(nuovaPersonaButton, "CreazionePersona.fxml", "Creazione Persona");
    }
}
