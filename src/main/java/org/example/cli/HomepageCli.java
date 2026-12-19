package org.example.cli;

import org.example.applicativo.AutenticazioneController;
import org.example.applicativo.Sessione;
import org.example.bean.UtenteBean;

/**
 * Centro di Controllo della CLI: resta aperto finché l'utente non esce dall'account.
 */
final class HomepageCli {
    private final Terminale terminale;
    private final AutenticazioneController autenticazione = new AutenticazioneController();

    HomepageCli(Terminale terminale) {
        this.terminale = terminale;
    }

    void apri() {
        while (Sessione.getInstance().isAperta()) {
            if (!menu().mostra() && terminale.conferma("Vuoi davvero uscire dal tuo account?")) {
                autenticazione.logout();
            }
        }
    }

    private Menu menu() {
        UtenteBean utente = autenticazione.utenteCorrente();
        Menu menu = new Menu(terminale, "Centro di Controllo - Benvenuto, " + utente.username(), "Esci dall'account")
                .voce("Le tue chat", () -> new ElencoChatCli(terminale).apri())
                .voce("Libreria Bot", () -> new LibreriaBotCli(terminale).apri())
                .voce("Le tue identità (Persona)", () -> new LibreriaPersonaCli(terminale).apri())
                .voce("Il tuo profilo", () -> new ProfiloCli(terminale).apri())
                .voce("Informazioni", () -> new InformazioniCli(terminale).apri());
        // La moderazione esiste solo per l'amministratore
        if (utente.amministratore()) {
            menu.voce("Moderazione Bot", () -> new ModerazioneCli(terminale).apri());
        }
        return menu;
    }
}
