package org.example.cli;

import org.example.util.PaginaInformativa;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Le pagine informative nella riga di comando: gli stessi testi della GUI.
 */
final class InformazioniCli {
    private static final Logger LOGGER = Logger.getLogger(InformazioniCli.class.getName());

    private final Terminale terminale;

    InformazioniCli(Terminale terminale) {
        this.terminale = terminale;
    }

    void apri() {
        Menu.ripeti(() -> new Menu(terminale, "Informazioni", "Indietro")
                .voce("Note legali", () -> mostra(PaginaInformativa.NOTE_LEGALI))
                .voce("Termini di Servizio", () -> mostra(PaginaInformativa.TOS)));
    }

    void mostra(PaginaInformativa pagina) {
        terminale.titolo(pagina.getIntestazione());
        try {
            for (PaginaInformativa.Sezione sezione : pagina.sezioni()) {
                terminale.scrivi("");
                terminale.scrivi("# " + sezione.titolo());
                // Nel terminale i punti elenco diventano trattini
                terminale.scrivi(sezione.testo().replace("•  ", "- "));
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, e, () -> "Impossibile leggere la pagina " + pagina);
            terminale.errore("Impossibile caricare il testo di questa pagina.");
        }
    }
}
