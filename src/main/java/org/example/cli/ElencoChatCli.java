package org.example.cli;

import org.example.applicativo.GestioneBotController;
import org.example.applicativo.GestionePersonaController;
import org.example.applicativo.GestioneRoleplayController;
import org.example.bean.BotBean;
import org.example.bean.ModelloBean;
import org.example.bean.PersonaBean;
import org.example.bean.RoleplayBean;


/**
 * "Le tue chat" nella CLI: elenco, nuova chat e azioni su una chat. Scegliendone una si apre la conversazione.
 */
final class ElencoChatCli {
    private final Terminale terminale;
    private final GestioneRoleplayController gestione = new GestioneRoleplayController();
    private final GestioneBotController gestioneBot = new GestioneBotController();
    private final GestionePersonaController gestionePersona = new GestionePersonaController();

    ElencoChatCli(Terminale terminale) {
        this.terminale = terminale;
    }

    void apri() {
        Menu.ripeti(() -> {
            Menu menu = new Menu(terminale, "Le tue chat", "Indietro").voce("+ Nuova chat", this::crea);
            terminale.calcola(gestione::elencaRoleplay).ifPresent(elenco -> elenco.forEach(
                    chat -> menu.voce(descrivi(chat), () -> azioni(chat).mostra())));
            return menu;
        });
    }

    private static String descrivi(RoleplayBean chat) {
        return chat.nomeBot() + " con " + chat.nomePersona() + " ("
                + chat.modello().nome() + "): " + Terminale.anteprima(chat.ultimoMessaggio());
    }

    private Menu azioni(RoleplayBean chat) {
        int id = chat.id();
        return new Menu(terminale, "Chat con " + chat.nomeBot(), "Indietro")
                .voce("Apri", () -> new SessioneChatCli(terminale).apri(id))
                .voce("Elimina", () -> {
                    if (terminale.conferma("Vuoi eliminare la chat con " + chat.nomeBot() + " e tutti i suoi messaggi?")) {
                        terminale.esegui(() -> gestione.eliminaRoleplay(id));
                    }
                });
    }

    private void crea() {
        terminale.calcola(gestioneBot::elencaBotUtilizzabili)
                .flatMap(elenco -> terminale.scegli("Bot (solo quelli approvati)", elenco, BotBean::getNome))
                .ifPresent(bot -> terminale.calcola(gestionePersona::elencaPersona)
                        .flatMap(elenco -> terminale.scegli("La tua identità", elenco, PersonaBean::getNome))
                        .ifPresent(persona -> terminale.scegli("Modello IA", gestione.elencaModelli(),
                                        modello -> modello.nome() + " - Safe For Work. " + modello.descrizione())
                                .ifPresent(modello -> avvia(bot, persona, modello))));
    }

    private void avvia(BotBean bot, PersonaBean persona, ModelloBean modello) {
        if (!terminale.conferma("Dichiaro di non utilizzare questo canale per diffondere contenuti illegali")) {
            terminale.errore("Devi accettare la dichiarazione sull'uso lecito della chat.");
            return;
        }
        terminale.calcola(() -> gestione.creaRoleplay(bot.getId(), persona.getId(), modello.codice()))
                .ifPresent(chat -> new SessioneChatCli(terminale).apri(chat.id()));
    }
}
