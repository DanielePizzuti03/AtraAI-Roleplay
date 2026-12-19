package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.applicativo.ModerazioneBotController;
import org.example.bean.BotBean;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Pannello dell'amministratore: per ogni bot in attesa mostra la scheda completa
 * e permette di approvarlo o rifiutarlo con una motivazione.
 */
public class ModerazioneController implements Initializable {

    private static final String GRIGIO = "-atra-testo-secondario";

    @FXML private VBox listaBotContainer;
    @FXML private Button backButton;

    private final ModerazioneBotController moderazione = new ModerazioneBotController();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        aggiornaVista();
    }

    private void aggiornaVista() {
        listaBotContainer.getChildren().clear();
        Avvisi.calcola(moderazione::botInAttesa).ifPresent(bots -> ElementiGrafici.riempi(listaBotContainer, bots,
                "Nessun bot in attesa di revisione.", this::creaScheda));
    }

    private VBox creaScheda(BotBean bot) {
        VBox scheda = new VBox(8);
        scheda.setPadding(new Insets(15, 20, 15, 20));
        scheda.setStyle(ElementiGrafici.STILE_CARD);

        scheda.getChildren().add(ElementiGrafici.titolo(bot.getNome() + "  (" + bot.getEta() + " anni, " + bot.getSesso() + ")"));
        scheda.getChildren().add(ElementiGrafici.testo("Creato da " + bot.getProprietario(), "-atra-primario-testo"));
        aggiungiCampo(scheda, "Introduzione", bot.getIntroduzione());
        aggiungiCampo(scheda, "Aspetto fisico", bot.getAspettoFisico());
        aggiungiCampo(scheda, "Carattere", bot.getCarattere());
        aggiungiCampo(scheda, "Scenario", bot.getScenario());
        aggiungiCampo(scheda, "Messaggio di benvenuto", bot.getMsgBenvenuto());
        aggiungiCampo(scheda, "Altre info", bot.getInfoSec());

        TextField motivazione = new TextField();
        motivazione.setPromptText("Motivazione (obbligatoria in caso di rifiuto)");
        motivazione.setStyle("-fx-background-color: -atra-campo; -fx-text-fill: -atra-testo; -fx-prompt-text-fill: -atra-testo-spento;");
        HBox.setHgrow(motivazione, Priority.ALWAYS);

        HBox azioni = getAzioni(bot, motivazione);
        scheda.getChildren().add(azioni);
        return scheda;
    }

    private HBox getAzioni(BotBean bot, TextField motivazione) {
        Button approva = Icona.su(new Button("Approva"), MaterialDesignC.CHECK);
        approva.setStyle("-fx-background-color: -atra-conferma; -fx-text-fill: -atra-su-colore; -fx-font-weight: bold; -fx-cursor: hand;");
        approva.setOnAction(e -> esegui(() -> moderazione.approva(bot.getId(), motivazione.getText())));

        Button rifiuta = Icona.su(new Button("Rifiuta"), MaterialDesignC.CLOSE);
        rifiuta.setStyle("-fx-background-color: " + ElementiGrafici.ROSSO
                + "; -fx-text-fill: -atra-su-pericolo; -fx-font-weight: bold; -fx-cursor: hand;");
        rifiuta.setOnAction(e -> esegui(() -> moderazione.rifiuta(bot.getId(), motivazione.getText())));

        HBox azioni = new HBox(10, motivazione, approva, rifiuta);
        azioni.setPadding(new Insets(6, 0, 0, 0));
        return azioni;
    }

    private static void aggiungiCampo(VBox scheda, String etichetta, String valore) {
        if (!valore.isEmpty()) {
            scheda.getChildren().add(ElementiGrafici.testo(etichetta + ": " + valore, GRIGIO));
        }
    }

    /**
     * Se la decisione non va a buon fine (es. rifiuto senza motivazione) la scheda resta com'è.
     */
    private void esegui(Avvisi.Operazione operazione) {
        if (Avvisi.esegui(operazione)) {
            aggiornaVista();
        }
    }

    @FXML
    protected void tornaIndietro() {
        Navigazione.vaiA(backButton, "Homepage.fxml", "Centro di Controllo");
    }
}
