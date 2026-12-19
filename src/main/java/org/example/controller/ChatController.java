package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.applicativo.GestioneRoleplayController;
import org.example.bean.ModelloBean;
import org.example.bean.RoleplayBean;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * "Le Tue Chat": una card per ogni roleplay, cliccandola si apre la conversazione.
 * Le voci del menu a tre puntini sono in {@link AzioniSchede}.
 */
public class ChatController implements Initializable {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final int LUNGHEZZA_ANTEPRIMA = 90;

    @FXML private Button homeButton;
    @FXML private Button nuovaChatButton;
    @FXML private VBox listaChatContainer;

    private final GestioneRoleplayController gestione = new GestioneRoleplayController();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        aggiornaVista();
    }

    private void aggiornaVista() {
        listaChatContainer.getChildren().clear();
        Avvisi.calcola(gestione::elencaRoleplay).ifPresent(chat -> ElementiGrafici.riempi(listaChatContainer, chat,
                "Non hai ancora nessuna chat: premi + NUOVA CHAT.", this::creaCard));
    }

    private HBox creaCard(RoleplayBean chat) {
        ModelloBean modello = chat.modello();
        VBox testi = new VBox(4,
                ElementiGrafici.titolo(chat.nomeBot()),
                ElementiGrafici.personaEModello(chat.nomePersona(), modello, testo -> ElementiGrafici.testo(testo, "#89b4fa")),
                ElementiGrafici.testo(ElementiGrafici.anteprima(chat.ultimoMessaggio(), LUNGHEZZA_ANTEPRIMA), "#a6adc8"));
        if (!chat.botUtilizzabile()) {
            testi.getChildren().add(Icona.su(ElementiGrafici.testo(
                    "Bot modificato e in attesa di approvazione: la chat riprenderà dopo l'approvazione.",
                    ElementiGrafici.GIALLO), MaterialDesignC.CIRCLE));
        }
        HBox.setHgrow(testi, Priority.ALWAYS);

        MenuButton menu = ElementiGrafici.menuAzioni(AzioniSchede.perChat(chat, listaChatContainer, this::aggiornaVista));

        HBox card = ElementiGrafici.card();
        card.getChildren().addAll(testi, ElementiGrafici.testo(chat.ultimaAttivita().format(FORMATO_DATA), "#7f849c"), menu);
        ElementiGrafici.apriAlClic(card, () -> AzioniSchede.apriChat(listaChatContainer, chat.id()));
        return card;
    }

    @FXML
    protected void switchToHomepage() {
        Navigazione.vaiA(homeButton, "Homepage.fxml", "Centro di Controllo");
    }

    @FXML
    protected void apriNuovaChat() {
        Navigazione.vaiA(nuovaChatButton, "CreaRolePlay.fxml", "Crea Roleplay");
    }
}
