package org.example.cli;

import org.example.applicativo.GestioneRoleplayController;
import org.example.bean.MessaggioBean;
import org.example.bean.RoleplayBean;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * La conversazione nella CLI: quello che l'utente scrive è un messaggio, mentre le righe che iniziano con / sono
 * comandi, gli stessi dei menu della chat nella GUI. I messaggi sono numerati, così i comandi possono indicarli.
 */
final class SessioneChatCli {
    private static final String PREFISSO_COMANDO = "/";
    private static final int ULTIMI_MESSAGGI = 10;

    /**
     * Un comando della chat: la descrizione per /aiuto e l'azione, che riceve quello che segue il nome.
     */
    private record Comando(String descrizione, Consumer<String> azione) {
    }

    private final Terminale terminale;
    private final GestioneRoleplayController gestione = new GestioneRoleplayController();
    private final Map<String, Comando> comandi = new LinkedHashMap<>();

    private RoleplayBean chat;
    private List<MessaggioBean> messaggi = List.of();
    private boolean aperta;

    SessioneChatCli(Terminale terminale) {
        this.terminale = terminale;
        comandi.put("aiuto", new Comando("mostra i comandi", _ -> mostraComandi()));
        comandi.put("tutti", new Comando("mostra tutti i messaggi", _ -> mostraMessaggi(messaggi.size())));
        comandi.put("rigenera", new Comando("il bot riscrive la sua ultima risposta", _ -> rigenera()));
        comandi.put("rinvia", new Comando("il bot risponde di nuovo al tuo ultimo messaggio", _ -> rinvia()));
        comandi.put("elimina", new Comando("elimina N: cancella il messaggio N", n -> conMessaggio(n, messaggio -> {
            if (terminale.conferma("Vuoi eliminare questo messaggio?")
                    && terminale.esegui(() -> gestione.eliminaMessaggio(chat.id(), messaggio.id()))) {
                aggiorna();
                mostraMessaggi(ULTIMI_MESSAGGI);
            }
        })));
        comandi.put("esci", new Comando("torna alle tue chat", _ -> aperta = false));
    }

    void apri(int idChat) {
        aperta = carica(idChat);
        while (aperta) {
            String riga = terminale.chiedi(chat.nomePersona());
            if (riga.startsWith(PREFISSO_COMANDO)) {
                eseguiComando(riga.substring(1));
            } else if (!riga.isEmpty()) {
                invia(riga);
            }
        }
    }

    private void eseguiComando(String riga) {
        String[] parti = riga.split(" ", 2);
        Comando comando = comandi.get(parti[0].toLowerCase(Locale.ROOT));
        if (comando == null) {
            terminale.errore("Comando sconosciuto: scrivi /aiuto per l'elenco.");
        } else {
            comando.azione().accept(parti.length > 1 ? parti[1].strip() : "");
        }
    }

    // ==================== VISTA ====================

    private boolean carica(int idChat) {
        Optional<RoleplayBean> trovata = terminale.calcola(() -> gestione.caricaRoleplay(idChat));
        trovata.ifPresent(caricata -> {
            chat = caricata;
            terminale.titolo(chat.nomeBot() + " con " + chat.nomePersona() + " (" + chat.modello().nome() + ")");
            terminale.scrivi("Scrivi un messaggio, oppure /aiuto per i comandi. Le azioni vanno tra *asterischi*.");
            aggiorna();
            mostraMessaggi(ULTIMI_MESSAGGI);
        });
        return trovata.isPresent();
    }

    private void aggiorna() {
        terminale.calcola(() -> gestione.elencaMessaggi(chat.id())).ifPresent(letti -> messaggi = letti);
    }

    private void mostraMessaggi(int quanti) {
        int primo = Math.max(0, messaggi.size() - quanti);
        if (primo > 0) {
            terminale.scrivi("(" + primo + " messaggi precedenti: /tutti per vederli)");
        }
        for (int numero = primo + 1; numero <= messaggi.size(); numero++) {
            mostraMessaggio(numero);
        }
    }

    private void mostraMessaggio(int numero) {
        MessaggioBean messaggio = messaggi.get(numero - 1);
        terminale.scrivi("");
        terminale.scrivi("#" + numero + " " + (messaggio.delBot() ? chat.nomeBot() : chat.nomePersona()) + ": "
                + messaggio.testo());
    }

    private void mostraComandi() {
        comandi.forEach((nome, comando) ->
                terminale.scrivi("  " + PREFISSO_COMANDO + nome + " - " + comando.descrizione()));
    }

    // ==================== MESSAGGI ====================

    private void invia(String testo) {
        if (terminale.esegui(() -> gestione.scriviMessaggio(chat.id(), testo))) {
            genera(() -> gestione.generaRisposta(chat.id()));
        }
    }

    private void rigenera() {
        if (messaggi.isEmpty() || !messaggi.getLast().delBot()) {
            terminale.errore("L'ultimo messaggio non è del bot: usa /rinvia per farlo rispondere.");
        } else {
            genera(() -> gestione.rigeneraRisposta(chat.id()));
        }
    }

    private void rinvia() {
        if (messaggi.isEmpty() || messaggi.getLast().delBot()) {
            terminale.errore("Il bot ha già risposto: usa /rigenera per una risposta diversa.");
        } else {
            genera(() -> gestione.generaRisposta(chat.id()));
        }
    }

    private void genera(Terminale.Compito<MessaggioBean> generazione) {
        terminale.scrivi("... " + chat.nomeBot() + " sta scrivendo");
        boolean riuscita = terminale.calcola(generazione).isPresent();
        aggiorna();
        if (riuscita) {
            mostraMessaggio(messaggi.size());
        }
    }

    /**
     * Esegue l'azione sul messaggio con il numero scritto dopo il comando.
     */
    private void conMessaggio(String numero, Consumer<MessaggioBean> azione) {
        Terminale.numero(numero, messaggi.size()).filter(n -> n > 0).ifPresentOrElse(
                n -> azione.accept(messaggi.get(n - 1)),
                () -> terminale.errore("Indica il numero di un messaggio, per esempio /elimina 2."));
    }
}
