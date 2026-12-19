package org.example.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextFlow;
import org.example.bean.MessaggioBean;
import org.example.bean.RoleplayBean;

/**
 * La chat: fumetti scuri a tutta larghezza e la foto del bot come sfondo.
 * Invio, risposta del modello e menu sono la parte comune di {@link SessioneChatBase}.
 */
public class SessioneChatController extends SessioneChatBase {

    private static final String STILE_FUMETTO_BOT =
            "-fx-background-color: rgba(49, 50, 68, 0.9); -fx-background-radius: 15; -fx-padding: 15;";
    private static final String STILE_FUMETTO_UTENTE =
            "-fx-background-color: rgba(137, 180, 250, 0.9); -fx-background-radius: 15; -fx-padding: 15;";
    private static final double LARGHEZZA_FUMETTO = 600.0;
    private static final Color COLORE_SFONDO = Color.web("#1e1e2e");   // lo stesso di SessioneChat.fxml

    @FXML private StackPane radice;
    @FXML private Button backButton;
    @FXML private Label botNameLabel;
    @FXML private Label personaLabel;
    @FXML private Label modelloLabel;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatContainer;
    @FXML private TextArea inputArea;
    @FXML private Button asteriscoButton;
    @FXML private Button inviaButton;

    @Override
    protected TextInputControl campoMessaggio() {
        return inputArea;
    }

    @Override
    protected VBox contenitoreMessaggi() {
        return chatContainer;
    }

    @Override
    protected ScrollPane scorrimentoMessaggi() {
        return chatScrollPane;
    }

    @Override
    protected void mostraIntestazione() {
        RoleplayBean chat = chatAperta();
        botNameLabel.setText(chat.nomeBot());
        personaLabel.setText(chat.nomePersona());
        ElementiGrafici.mostraModello(modelloLabel, chat.modello());
        impostaSfondo(chat);
    }

    /**
     * Come nel design: la foto del bot fa da sfondo alla chat, scurita per leggere bene i messaggi.
     * Lo stile scritto nell'FXML si toglie, altrimenti il suo colore coprirebbe lo sfondo impostato da qui.
     */
    private void impostaSfondo(RoleplayBean chat) {
        ElementiGrafici.sfondoConFoto(chat.fotoBot(), COLORE_SFONDO).ifPresent(sfondo -> {
            radice.setStyle("");
            radice.setBackground(sfondo);
            chatScrollPane.setStyle("-fx-background: rgba(17, 17, 27, 0.6); -fx-background-color: transparent;");
        });
    }

    @Override
    protected Node creaFumetto(MessaggioBean messaggio, MenuButton menu) {
        boolean bot = messaggio.delBot();
        TextFlow testo = ElementiGrafici.testoRoleplay(messaggio.testo(),
                bot ? "white" : "#11111b", bot ? "#bac2de" : "#313244");
        VBox fumetto = new VBox(testo);
        fumetto.setMaxWidth(LARGHEZZA_FUMETTO);
        fumetto.setStyle(bot ? STILE_FUMETTO_BOT : STILE_FUMETTO_UTENTE);

        HBox riga = bot ? new HBox(10, fumetto, menu) : new HBox(10, menu, fumetto);
        riga.setAlignment(bot ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        return riga;
    }

    @Override
    protected Node creaIndicatoreAttesa() {
        Label scrive = new Label(chatAperta().nomeBot() + " sta scrivendo…");
        scrive.setStyle("-fx-text-fill: #bac2de; -fx-font-style: italic; -fx-font-size: 14px;");
        VBox fumetto = new VBox(scrive);
        fumetto.setStyle(STILE_FUMETTO_BOT);
        HBox riga = new HBox(fumetto);
        riga.setAlignment(Pos.CENTER_LEFT);
        return riga;
    }

    @Override
    protected void bloccaComandi(boolean bloccati) {
        inviaButton.setDisable(bloccati);
        asteriscoButton.setDisable(bloccati);
        backButton.setDisable(bloccati);
    }
}
