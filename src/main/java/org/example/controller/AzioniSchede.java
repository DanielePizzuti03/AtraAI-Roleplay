package org.example.controller;

import javafx.scene.Node;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import org.example.applicativo.GestioneBotController;
import org.example.applicativo.GestionePersonaController;
import org.example.applicativo.GestioneRoleplayController;
import org.example.bean.BotBean;
import org.example.bean.PersonaBean;
import org.example.bean.RoleplayBean;

/**
 * Le voci dei menu a tre puntini di bot, identità e chat, uguali in tutte le librerie.
 * Le azioni che modificano i dati chiamano poi {@code aggiorna}, così la schermata si ridisegna;
 * quelle che aprono un'altra schermata partono dal nodo {@code sorgente}.
 */
public final class AzioniSchede {
    private static final String MODIFICA_BOT = "Modifica Bot";

    private AzioniSchede() {
    }

    public static MenuItem[] perBot(BotBean bot, Node sorgente, Runnable aggiorna) {
        GestioneBotController gestione = new GestioneBotController();
        return new MenuItem[]{
                ElementiGrafici.voce(MaterialDesignP.PENCIL, MODIFICA_BOT, () -> apriModificaBot(sorgente, bot.getId())),
                new SeparatorMenuItem(),
                ElementiGrafici.vocePericolosa(MaterialDesignD.DELETE, "Elimina Bot", () -> {
                    if (Avvisi.conferma("Vuoi davvero eliminare il bot '" + bot.getNome() + "'?")) {
                        esegui(() -> gestione.eliminaBot(bot.getId()), aggiorna);
                    }
                })
        };
    }

    public static MenuItem[] perPersona(PersonaBean persona, Node sorgente, Runnable aggiorna) {
        GestionePersonaController gestione = new GestionePersonaController();
        return new MenuItem[]{
                ElementiGrafici.voce(MaterialDesignP.PENCIL, "Modifica Persona",
                        () -> apriModificaPersona(sorgente, persona.getId())),
                new SeparatorMenuItem(),
                ElementiGrafici.vocePericolosa(MaterialDesignD.DELETE, "Elimina Persona", () -> {
                    if (Avvisi.conferma("Vuoi davvero eliminare l'identità '" + persona.getNome() + "'?")) {
                        esegui(() -> gestione.eliminaPersona(persona.getId()), aggiorna);
                    }
                })
        };
    }

    public static MenuItem[] perChat(RoleplayBean chat, Node sorgente, Runnable aggiorna) {
        GestioneRoleplayController gestione = new GestioneRoleplayController();
        return new MenuItem[]{
                ElementiGrafici.voce(MaterialDesignP.PENCIL, MODIFICA_BOT, () -> apriModificaBot(sorgente, chat.idBot())),
                new SeparatorMenuItem(),
                ElementiGrafici.vocePericolosa(MaterialDesignD.DELETE, "Elimina Chat", () -> {
                    if (Avvisi.conferma("Vuoi eliminare la chat con " + chat.nomeBot() + " e tutti i suoi messaggi?")) {
                        esegui(() -> gestione.eliminaRoleplay(chat.id()), aggiorna);
                    }
                })
        };
    }

    /**
     * Apre la conversazione nella schermata della chat.
     */
    public static void apriChat(Node sorgente, int idRoleplay) {
        Navigazione.vaiA(sorgente, "SessioneChat.fxml", "Sessione Attiva", SessioneChatBase.class)
                .ifPresent(sessione -> sessione.apri(idRoleplay));
    }

    /**
     * Apre il modulo del bot con i suoi dati: dal menu a tre puntini (Modifica) o con un clic sulla scheda.
     */
    public static void apriModificaBot(Node sorgente, int idBot) {
        Avvisi.calcola(() -> new GestioneBotController().caricaBot(idBot)).ifPresent(bot ->
                Navigazione.vaiA(sorgente, "CreazioneBot.fxml", MODIFICA_BOT, CreazioneBotController.class)
                        .ifPresent(form -> form.preparaModifica(bot)));
    }

    /**
     * Apre il modulo dell'identità con i suoi dati: dal menu a tre puntini (Modifica) o con un clic sulla scheda.
     */
    public static void apriModificaPersona(Node sorgente, int idPersona) {
        Avvisi.calcola(() -> new GestionePersonaController().caricaPersona(idPersona)).ifPresent(persona ->
                Navigazione.vaiA(sorgente, "CreazionePersona.fxml", "Modifica Persona", CreazionePersonaController.class)
                        .ifPresent(form -> form.preparaModifica(persona)));
    }

    private static void esegui(Avvisi.Operazione operazione, Runnable aggiorna) {
        Avvisi.esegui(operazione);
        aggiorna.run();
    }
}
