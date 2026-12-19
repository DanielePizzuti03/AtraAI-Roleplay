package org.example.cli;

import org.example.applicativo.AutenticazioneController;
import org.example.bean.CredenzialiBean;
import org.example.bean.RegistrazioneBean;
import org.example.config.Configurazione;
import org.example.util.PaginaInformativa;

/**
 * Prima schermata della CLI: accesso, registrazione e pagine informative.
 */
final class AccessoCli {
    private final Terminale terminale;
    private final AutenticazioneController autenticazione = new AutenticazioneController();

    AccessoCli(Terminale terminale) {
        this.terminale = terminale;
    }

    void apri() {
        String titolo = Configurazione.isDemo() ? "AtraAI [DEMO]" : "AtraAI";
        Menu.ripeti(() -> new Menu(terminale, titolo, "Chiudi AtraAI")
                .voce("Accedi", this::accedi)
                .voce("Registrati", this::registra)
                .voce("Informazioni", () -> new InformazioniCli(terminale).apri()));
    }

    private void accedi() {
        String username = terminale.chiedi("Username");
        String password = terminale.chiediPassword("Password");
        terminale.calcola(() -> autenticazione.login(new CredenzialiBean(username, password)))
                .ifPresent(_ -> new HomepageCli(terminale).apri());
    }

    private void registra() {
        RegistrazioneBean dati = new RegistrazioneBean();
        dati.setUsername(terminale.chiedi("Username (da 3 a 20 lettere, numeri o _)"));
        dati.setEmail(terminale.chiedi("Email"));
        dati.setPassword(terminale.chiediPassword("Password (almeno 8 caratteri)"));
        dati.setConfermaPassword(terminale.chiediPassword("Ripeti la password"));
        dati.setMaggiorenne(terminale.conferma("Ho compiuto 18 anni"));
        new InformazioniCli(terminale).mostra(PaginaInformativa.TOS);
        dati.setTosAccettati(terminale.conferma("Accetto i TOS"));
        terminale.calcola(() -> autenticazione.registra(dati))
                .ifPresent(_ -> new HomepageCli(terminale).apri());
    }
}
