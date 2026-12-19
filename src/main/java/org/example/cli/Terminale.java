package org.example.cli;

import org.example.exception.DatiNonValidiException;
import org.example.exception.ModelloNonDisponibileException;
import org.example.exception.PersistenzaException;

import java.io.BufferedReader;
import java.io.Console;
import java.io.EOFException;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lettura e scrittura della riga di comando: domande, elenchi numerati, conferme e gestione degli errori.
 * È l'unico punto della CLI che conosce i flussi di ingresso e uscita, quindi i test ne usano di finti.
 */
public final class Terminale {
    /** Scritto al posto di un valore lo cancella: Invio da solo lo lascia com'è. */
    static final String SVUOTA = "-";

    private static final Logger LOGGER = Logger.getLogger(Terminale.class.getName());
    private static final int LUNGHEZZA_ANTEPRIMA = 50;

    /**
     * Un'operazione dei controller applicativi, con gli errori previsti.
     */
    @FunctionalInterface
    public interface Compito<T> {
        T calcola() throws DatiNonValidiException, PersistenzaException, ModelloNonDisponibileException;
    }

    /**
     * Come {@link Compito}, senza risultato.
     */
    @FunctionalInterface
    public interface Azione {
        void esegui() throws DatiNonValidiException, PersistenzaException, ModelloNonDisponibileException;
    }

    private final BufferedReader ingresso;
    private final PrintWriter uscita;
    private final Console console;     // solo in un vero terminale: nasconde le password

    private Terminale(Reader ingresso, Writer uscita, Console console) {
        this.ingresso = new BufferedReader(ingresso);
        this.uscita = new PrintWriter(uscita, true);
        this.console = console;
    }

    public Terminale(Reader ingresso, Writer uscita) {
        this(ingresso, uscita, null);
    }

    /**
     * Il terminale da cui è stata avviata l'applicazione, con la sua codifica dei caratteri.
     */
    public static Terminale diSistema() {
        return new Terminale(new InputStreamReader(System.in, codifica("stdin.encoding")),
                new OutputStreamWriter(new FileOutputStream(FileDescriptor.out), codifica("stdout.encoding")),
                System.console());
    }

    private static Charset codifica(String proprieta) {
        return Charset.forName(System.getProperty(proprieta, Charset.defaultCharset().name()));
    }

    // ==================== SCRITTURA ====================

    public void scrivi(String testo) {
        uscita.println(testo);
    }

    public void titolo(String testo) {
        scrivi("");
        scrivi("=== " + testo + " ===");
    }

    public void errore(String messaggio) {
        scrivi("[!] " + messaggio);
    }

    /**
     * Scrive un campo solo se è compilato.
     */
    public void campo(String etichetta, String valore) {
        if (!valore.isBlank()) {
            scrivi(etichetta + ": " + valore);
        }
    }

    // ==================== LETTURA ====================

    public String chiedi(String domanda) {
        uscita.print(domanda + " > ");
        uscita.flush();
        return leggi();
    }

    /**
     * Chiede un valore mostrando quello attuale: Invio lo lascia com'è, {@link #SVUOTA} lo cancella.
     */
    public String chiedi(String domanda, String attuale) {
        String risposta = chiedi(attuale.isEmpty() ? domanda : domanda + " [" + anteprima(attuale) + "]");
        if (SVUOTA.equals(risposta)) {
            return "";
        }
        return risposta.isEmpty() ? attuale : risposta;
    }

    public String chiediPassword(String domanda) {
        if (console == null) {
            return chiedi(domanda);
        }
        uscita.flush();
        char[] password = console.readPassword("%s > ", domanda);
        if (password == null) {
            throw new UncheckedIOException(new EOFException(domanda));
        }
        return new String(password);
    }

    public boolean conferma(String domanda) {
        return chiedi(domanda + " (s/n)").toLowerCase(Locale.ROOT).startsWith("s");
    }

    /**
     * Fa scegliere un elemento da un elenco numerato.
     *
     * @return vuoto se l'utente ha scelto 0 o se l'elenco è vuoto
     */
    public <T> Optional<T> scegli(String domanda, List<T> elementi, Function<T, String> etichetta) {
        if (elementi.isEmpty()) {
            scrivi("Non ci sono elementi tra cui scegliere.");
            return Optional.empty();
        }
        for (int i = 0; i < elementi.size(); i++) {
            scrivi("  " + (i + 1) + ") " + etichetta.apply(elementi.get(i)));
        }
        int scelta = chiediNumero(domanda + " (0 per annullare)", elementi.size());
        return scelta == 0 ? Optional.empty() : Optional.of(elementi.get(scelta - 1));
    }

    /**
     * Un numero tra 0 e il massimo: finché non è valido lo richiede.
     */
    public int chiediNumero(String domanda, int massimo) {
        while (true) {
            Optional<Integer> numero = numero(chiedi(domanda), massimo);
            if (numero.isPresent()) {
                return numero.get();
            }
            errore("Scrivi un numero da 0 a " + massimo + ".");
        }
    }

    /**
     * Il numero scritto nel testo, se è tra 0 e il massimo.
     */
    static Optional<Integer> numero(String testo, int massimo) {
        try {
            return Optional.of(Integer.parseInt(testo)).filter(n -> n >= 0 && n <= massimo);
        } catch (NumberFormatException _) {
            return Optional.empty();
        }
    }

    static String anteprima(String testo) {
        String riga = testo.replace('\n', ' ');
        return riga.length() <= LUNGHEZZA_ANTEPRIMA ? riga : riga.substring(0, LUNGHEZZA_ANTEPRIMA) + "...";
    }

    private String leggi() {
        try {
            String riga = ingresso.readLine();
            if (riga == null) {
                throw new EOFException("Ingresso chiuso.");
            }
            return riga.strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ==================== ERRORI ====================

    /**
     * @return true se l'operazione è andata a buon fine
     */
    public boolean esegui(Azione azione) {
        return calcola(() -> {
            azione.esegui();
            return Boolean.TRUE;
        }).isPresent();
    }

    /**
     * @return il risultato, oppure vuoto se c'è stato un errore (già mostrato all'utente)
     */
    public <T> Optional<T> calcola(Compito<T> compito) {
        try {
            return Optional.ofNullable(compito.calcola());
        } catch (DatiNonValidiException | ModelloNonDisponibileException e) {
            errore(e.getMessage());
        } catch (PersistenzaException e) {
            LOGGER.log(Level.SEVERE, "Errore di persistenza", e);
            errore("Non è stato possibile leggere o salvare i dati. " + e.getMessage());
        }
        return Optional.empty();
    }
}
