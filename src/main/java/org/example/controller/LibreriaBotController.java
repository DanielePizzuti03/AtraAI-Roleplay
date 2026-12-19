package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.applicativo.GestioneBotController;
import org.example.bean.BotBean;
import org.example.model.StatoBot;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller grafico della Libreria Bot: disegna le card in elenco; cliccandone una si apre il modulo
 * con i suoi dati. Le voci del menu a tre puntini sono in {@link AzioniSchede}.
 */
public class LibreriaBotController implements Initializable {

    @FXML private VBox listaBotContainer;
    @FXML private Button backButton;
    @FXML private Button nuovoBotButton;

    private final GestioneBotController gestione = new GestioneBotController();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        aggiornaVista();
    }

    private void aggiornaVista() {
        listaBotContainer.getChildren().clear();
        Avvisi.calcola(gestione::elencaBot).ifPresent(bots -> ElementiGrafici.riempi(listaBotContainer, bots,
                "Non hai ancora creato nessun bot: premi + CREA BOT.", this::creaCard));
    }

    private HBox creaCard(BotBean bot) {
        VBox testi = new VBox(4, ElementiGrafici.titolo(bot.getNome()));
        if (bot.getStato() == StatoBot.RIFIUTATO && !bot.getMotivazione().isEmpty()) {
            testi.getChildren().add(ElementiGrafici.testo("Motivazione: " + bot.getMotivazione(), ElementiGrafici.ROSSO));
        }

        Label stato = Icona.su(new Label(bot.getStato().getEtichetta()), MaterialDesignC.CIRCLE);
        stato.setStyle("-fx-text-fill: " + coloreStato(bot.getStato()) + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        HBox card = ElementiGrafici.card();
        card.getChildren().addAll(testi, ElementiGrafici.spazio(), stato,
                ElementiGrafici.menuAzioni(AzioniSchede.perBot(bot, listaBotContainer, this::aggiornaVista)));
        ElementiGrafici.apriAlClic(card, () -> AzioniSchede.apriModificaBot(listaBotContainer, bot.getId()));
        return card;
    }

    private static String coloreStato(StatoBot stato) {
        return switch (stato) {
            case APPROVATO -> "#a6e3a1";
            case IN_ATTESA -> "#f9e2af";
            case RIFIUTATO -> ElementiGrafici.ROSSO;
        };
    }

    // ==================== NAVIGAZIONE ====================

    @FXML
    protected void tornaIndietro() {
        Navigazione.vaiA(backButton, "Homepage.fxml", "Centro di Controllo");
    }

    @FXML
    protected void apriCreazioneBot() {
        Navigazione.vaiA(nuovoBotButton, "CreazioneBot.fxml", "Creazione Bot");
    }
}
