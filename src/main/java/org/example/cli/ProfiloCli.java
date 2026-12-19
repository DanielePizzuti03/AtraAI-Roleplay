package org.example.cli;

import org.example.applicativo.AutenticazioneController;
import org.example.applicativo.NotificheController;
import org.example.bean.NotificaBean;
import org.example.bean.UtenteBean;

import java.time.format.DateTimeFormatter;

/**
 * Profilo dell'utente nella CLI: i dati dell'account e le comunicazioni.
 */
final class ProfiloCli {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Terminale terminale;
    private final AutenticazioneController autenticazione = new AutenticazioneController();
    private final NotificheController notifiche = new NotificheController();

    ProfiloCli(Terminale terminale) {
        this.terminale = terminale;
    }

    void apri() {
        UtenteBean utente = autenticazione.utenteCorrente();
        terminale.titolo("Il tuo profilo");
        terminale.campo("Username", utente.username() + (utente.amministratore() ? " (Amministratore)" : ""));
        terminale.campo("Email", utente.email());
        terminale.calcola(notifiche::elencaNotifiche).ifPresent(lista -> {
            terminale.scrivi(lista.isEmpty() ? "Nessuna comunicazione." : "Comunicazioni:");
            lista.forEach(notifica -> terminale.scrivi(formatta(notifica)));
        });
        // Aprendo il profilo le comunicazioni risultano lette
        terminale.esegui(notifiche::segnaTutteLette);
    }

    private static String formatta(NotificaBean notifica) {
        return "  " + (notifica.letta() ? "" : "[NUOVA] ") + notifica.data().format(FORMATO_DATA) + "  " + notifica.testo();
    }
}
