package org.example.controller;

import javafx.beans.binding.BooleanBinding;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import org.example.applicativo.GestioneRoleplayController;
import org.example.bean.MessaggioBean;
import org.example.bean.RoleplayBean;
import org.example.exception.DatiNonValidiException;
import org.example.exception.ModelloNonDisponibileException;
import org.example.exception.PersistenzaException;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;
import org.kordamp.ikonli.materialdesign2.MaterialDesignF;
import org.kordamp.ikonli.materialdesign2.MaterialDesignR;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * La conversazione vera e propria, nella parte che non dipende dal disegno (pattern Template Method).
 * Qui stanno l'apertura della chat, l'invio dei messaggi, la risposta del modello chiesta in un thread
 * separato (così la finestra non si blocca) e il menu dei messaggi.
 * La sottoclasse decide solo come disegnare intestazione, fumetti e attesa.
 */
public abstract class SessioneChatBase {

    private static final Logger LOGGER = Logger.getLogger(SessioneChatBase.class.getName());
    private static final String ASTERISCO = "*";
    private static final String ID_ATTESA = "indicatoreScrittura";
    private static final int LUNGHEZZA_MASSIMA_MESSAGGIO = GestioneRoleplayController.LUNGHEZZA_MASSIMA_MESSAGGIO;
    private static final int SOGLIA_CONTATORE = LUNGHEZZA_MASSIMA_MESSAGGIO * 8 / 10;

    @FunctionalInterface
    private interface Generazione {
        MessaggioBean genera() throws DatiNonValidiException, PersistenzaException, ModelloNonDisponibileException;
    }

    private final GestioneRoleplayController gestione = new GestioneRoleplayController();
    private RoleplayBean chat;

    // ==================== PARTI DISEGNATE DALLA SOTTOCLASSE ====================

    /**
     * Il campo in cui l'utente scrive.
     */
    protected abstract TextInputControl campoMessaggio();

    /**
     * Il contenitore dei fumetti e lo scorrimento che lo ospita.
     */
    protected abstract VBox contenitoreMessaggi();

    protected abstract ScrollPane scorrimentoMessaggi();

    /**
     * Nome del bot, identità, modello ed eventuale sfondo della chat aperta ({@link #chatAperta()}).
     */
    protected abstract void mostraIntestazione();

    /**
     * Il fumetto di un messaggio, con accanto il suo menu a tre puntini già pronto.
     */
    protected abstract Node creaFumetto(MessaggioBean messaggio, MenuButton menu);

    /**
     * Il fumetto provvisorio "… sta scrivendo" mostrato mentre il modello risponde.
     */
    protected abstract Node creaIndicatoreAttesa();

    /**
     * Blocca o sblocca i pulsanti (invio, indietro…) mentre il modello risponde.
     */
    protected abstract void bloccaComandi(boolean bloccati);

    // ==================== PARTE COMUNE ====================

    @FXML
    public void initialize() {
        // Scorrimento automatico verso il basso quando si aggiungono messaggi
        contenitoreMessaggi().heightProperty().addListener((_, _, _) -> scorrimentoMessaggi().setVvalue(1.0));
        // Invio spedisce il messaggio, Maiusc+Invio va a capo
        campoMessaggio().addEventFilter(KeyEvent.KEY_PRESSED, evento -> {
            if (evento.getCode() == KeyCode.ENTER && !evento.isShiftDown()) {
                evento.consume();
                inviaMessaggio();
            }
        });
        // Messaggi lunghi al massimo LUNGHEZZA_MASSIMA_MESSAGGIO e senza emoji; il contatore compare solo vicino al limite
        Label contatore = ElementiGrafici.limitaConContatore(campoMessaggio(), LUNGHEZZA_MASSIMA_MESSAGGIO);
        BooleanBinding vicinoAlLimite = campoMessaggio().lengthProperty().greaterThan(SOGLIA_CONTATORE);
        contatore.visibleProperty().bind(vicinoAlLimite);
        contatore.managedProperty().bind(vicinoAlLimite);
    }

    /**
     * Chiamato da chi apre la schermata (elenco chat o Crea Roleplay) con la chat da mostrare.
     */
    public void apri(int idRoleplay) {
        Avvisi.calcola(() -> gestione.caricaRoleplay(idRoleplay)).ifPresent(trovata -> {
            chat = trovata;
            mostraIntestazione();
            ridisegnaMessaggi();
        });
    }

    protected RoleplayBean chatAperta() {
        return chat;
    }

    private void ridisegnaMessaggi() {
        Avvisi.calcola(() -> gestione.elencaMessaggi(chat.id())).ifPresent(messaggi -> {
            List<Node> fumetti = new ArrayList<>();
            for (int i = 0; i < messaggi.size(); i++) {
                MessaggioBean messaggio = messaggi.get(i);
                fumetti.add(creaFumetto(messaggio, menuMessaggio(messaggio, i == messaggi.size() - 1)));
            }
            contenitoreMessaggi().getChildren().setAll(fumetti);
        });
    }

    private MenuButton menuMessaggio(MessaggioBean messaggio, boolean ultimo) {
        MenuButton menu = ElementiGrafici.menuAzioni(vociMessaggio(messaggio, ultimo).toArray(MenuItem[]::new));
        menu.getStyleClass().add("menu-tenue");
        return menu;
    }

    private List<MenuItem> vociMessaggio(MessaggioBean messaggio, boolean ultimo) {
        int id = messaggio.id();
        List<MenuItem> voci = new ArrayList<>();
        if (messaggio.delBot() && ultimo) {
            voci.add(ElementiGrafici.voce(MaterialDesignR.REFRESH, "Rigenera",
                    () -> generaInBackground(() -> gestione.rigeneraRisposta(chat.id()))));
        }
        if (!messaggio.delBot() && ultimo) {
            // Il modello non ha risposto (es. un errore): il bot risponde di nuovo all'ultimo messaggio dell'utente
            voci.add(ElementiGrafici.voce(MaterialDesignF.FAST_FORWARD, "Rinvia Msg",
                    () -> generaInBackground(() -> gestione.generaRisposta(chat.id()))));
        }
        if (!voci.isEmpty()) {
            voci.add(new SeparatorMenuItem());
        }
        voci.add(ElementiGrafici.vocePericolosa(MaterialDesignD.DELETE, "Elimina", () -> elimina(id)));
        return voci;
    }

    @FXML
    protected void inviaMessaggio() {
        String testo = campoMessaggio().getText();
        if (chat == null || testo.isBlank()) {
            return;
        }
        Avvisi.calcola(() -> gestione.scriviMessaggio(chat.id(), testo)).ifPresent(messaggio -> {
            campoMessaggio().clear();
            contenitoreMessaggi().getChildren().add(creaFumetto(messaggio, menuMessaggio(messaggio, false)));
            generaInBackground(() -> gestione.generaRisposta(chat.id()));
        });
    }

    /**
     * Pulsante *: racchiude il testo selezionato tra asterischi; senza selezione inserisce ** e mette
     * il cursore in mezzo. Il testo tra asterischi è un'azione o un pensiero del personaggio dell'utente.
     */
    @FXML
    protected void inserisciAsterischi() {
        TextInputControl campo = campoMessaggio();
        String selezionato = campo.getSelectedText();
        int inizio = campo.getSelection().getStart();
        campo.replaceSelection(ASTERISCO + selezionato + ASTERISCO);
        campo.requestFocus();
        if (selezionato.isEmpty()) {
            campo.positionCaret(inizio + ASTERISCO.length());
        }
    }

    /**
     * Chiede la risposta al modello fuori dal thread grafico. Nel frattempo l'input è bloccato
     * e compare l'indicatore "sta scrivendo"; alla fine la chat viene ridisegnata.
     */
    private void generaInBackground(Generazione generazione) {
        Task<MessaggioBean> compito = new Task<>() {
            @Override
            protected MessaggioBean call() throws DatiNonValidiException, PersistenzaException, ModelloNonDisponibileException {
                return generazione.genera();
            }
        };
        compito.setOnSucceeded(e -> {
            impostaAttesa(false);
            ridisegnaMessaggi();
        });
        compito.setOnFailed(e -> {
            impostaAttesa(false);
            mostraErroreGenerazione(compito.getException());
            ridisegnaMessaggi();
        });
        impostaAttesa(true);
        Thread thread = new Thread(compito, "atraai-generazione");
        thread.setDaemon(true);
        thread.start();
    }

    private void impostaAttesa(boolean inAttesa) {
        campoMessaggio().setDisable(inAttesa);
        contenitoreMessaggi().setMouseTransparent(inAttesa);
        bloccaComandi(inAttesa);
        if (inAttesa) {
            Node indicatore = creaIndicatoreAttesa();
            indicatore.setId(ID_ATTESA);
            contenitoreMessaggi().getChildren().add(indicatore);
        } else {
            contenitoreMessaggi().getChildren().removeIf(nodo -> ID_ATTESA.equals(nodo.getId()));
            campoMessaggio().requestFocus();
        }
    }

    /**
     * Le eccezioni previste hanno già un messaggio per l'utente; le altre finiscono nel log.
     */
    private static void mostraErroreGenerazione(Throwable errore) {
        if (errore instanceof ModelloNonDisponibileException || errore instanceof DatiNonValidiException) {
            Avvisi.errore(errore.getMessage());
        } else if (errore instanceof PersistenzaException) {
            LOGGER.log(Level.SEVERE, "Risposta generata ma non salvata", errore);
            Avvisi.errore("La risposta non è stata salvata.\n" + errore.getMessage());
        } else {
            LOGGER.log(Level.SEVERE, "Errore imprevisto durante la generazione", errore);
            Avvisi.errore("Errore imprevisto durante la generazione della risposta.");
        }
    }

    private void elimina(int idMessaggio) {
        if (Avvisi.conferma("Vuoi eliminare questo messaggio?")) {
            Avvisi.esegui(() -> gestione.eliminaMessaggio(chat.id(), idMessaggio));
            ridisegnaMessaggi();
        }
    }

    @FXML
    protected void tornaAlleChat() {
        Navigazione.vaiA(campoMessaggio(), "Chat.fxml", "Le Tue Chat");
    }
}
