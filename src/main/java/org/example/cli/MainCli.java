package org.example.cli;

import org.example.applicativo.DatiIniziali;
import org.example.config.Configurazione;
import org.example.exception.PersistenzaException;
import org.example.ia.RegolePrompt;

import java.io.UncheckedIOException;
import java.util.List;

/**
 * Avvio dell'interfaccia a riga di comando, che non usa JavaFX. Gli argomenti sono gli stessi della GUI:
 * nessuno per la demo, {@code --full} per SQLite, {@code --full --file} per il file system e
 * {@code --ollama=indirizzo} per un Ollama su un altro computer.
 */
public final class MainCli {

    private MainCli() {
    }

    public static void main(String[] args) {
        avvia(Terminale.diSistema(), List.of(args));
    }

    static void avvia(Terminale terminale, List<String> argomenti) {
        try {
            Configurazione.inizializza(argomenti);
            // Senza regole il modello non deve mai rispondere: regole.txt si controlla subito, come nella GUI
            RegolePrompt.dellApp();
            DatiIniziali.creaAccountIniziali(Configurazione.getDAOFactory());
        } catch (IllegalArgumentException | IllegalStateException | PersistenzaException e) {
            terminale.errore("Avvio non riuscito: " + e.getMessage());
            return;
        }
        try {
            new AccessoCli(terminale).apri();
            terminale.scrivi("Arrivederci.");
        } catch (UncheckedIOException _) {
            // Ingresso chiuso (Ctrl+D, Ctrl+Z o fine del file): si esce senza altre domande
            terminale.scrivi("");
        }
    }
}
