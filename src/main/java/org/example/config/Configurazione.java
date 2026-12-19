package org.example.config;

import org.example.dao.DAOFactory;
import org.example.dao.file.FileDAOFactory;
import org.example.dao.jdbc.JdbcDAOFactory;
import org.example.dao.memoria.MemoriaDAOFactory;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Modalità di avvio dell'applicazione, scelta con gli argomenti da riga di comando:
 * <ul>
 *     <li>nessun argomento: versione demo, tutto in memoria</li>
 *     <li>{@code --full}: versione full su database SQLite</li>
 *     <li>{@code --full --file}: versione full su file system</li>
 * </ul>
 * In più {@code --ollama=indirizzo} indica il computer su cui gira Ollama, se non è questo (vedi {@link #indirizzoOllama}).
 */
public final class Configurazione {
    private static final Path CARTELLA_DATI = Path.of("dati");
    private static final String OPZIONE_OLLAMA = "--ollama=";
    // La stessa variabile che usa Ollama per sapere dove ascoltare o a chi collegarsi
    private static final String VARIABILE_OLLAMA = "OLLAMA_HOST";
    private static final URI OLLAMA_LOCALE = URI.create("http://localhost:11434");
    private static final int PORTA_OLLAMA = 11434;

    private static TipoPersistenza persistenza = TipoPersistenza.MEMORIA;
    private static URI ollama = OLLAMA_LOCALE;
    private static DAOFactory factory;

    private Configurazione() {
    }

    /**
     * @throws IllegalArgumentException se l'indirizzo di Ollama (argomento o variabile OLLAMA_HOST) non è valido
     */
    public static synchronized void inizializza(List<String> argomenti) {
        if (!argomenti.contains("--full")) {
            persistenza = TipoPersistenza.MEMORIA;
        } else if (argomenti.contains("--file")) {
            persistenza = TipoPersistenza.FILE;
        } else {
            persistenza = TipoPersistenza.JDBC;
        }
        // Prima l'argomento, poi la variabile d'ambiente, altrimenti Ollama su questo computer
        ollama = argomenti.stream()
                .filter(argomento -> argomento.startsWith(OPZIONE_OLLAMA))
                .map(argomento -> argomento.substring(OPZIONE_OLLAMA.length()))
                .findFirst()
                .or(() -> Optional.ofNullable(System.getenv(VARIABILE_OLLAMA)))
                .filter(testo -> !testo.isBlank())
                .map(Configurazione::indirizzoOllama)
                .orElse(OLLAMA_LOCALE);
        factory = null;
    }

    /**
     * La factory concreta dipende dalla modalità: l'applicazione vede solo l'interfaccia dei DAO.
     */
    public static synchronized DAOFactory getDAOFactory() {
        if (factory == null) {
            factory = switch (persistenza) {
                case MEMORIA -> new MemoriaDAOFactory();
                case JDBC -> new JdbcDAOFactory(CARTELLA_DATI);
                case FILE -> new FileDAOFactory(CARTELLA_DATI.resolve("file"));
            };
        }
        return factory;
    }

    public static synchronized boolean isDemo() {
        return persistenza == TipoPersistenza.MEMORIA;
    }

    /**
     * Dove gira Ollama: questo computer, oppure un altro raggiungibile in rete (rete di casa, Tailscale, tunnel).
     */
    public static synchronized URI getIndirizzoOllama() {
        return ollama;
    }

    /**
     * Legge l'indirizzo di Ollama scritto come lo accetta Ollama stesso: "192.168.1.20", "100.64.0.5:11434",
     * "http://pc-di-casa:11434" oppure l'indirizzo https di un tunnel. Senza protocollo vale http; con http e senza
     * porta, la 11434 di Ollama. 0.0.0.0 vuol dire "ascolta su tutte le reti": per collegarsi vale questo computer.
     *
     * @throws IllegalArgumentException se il testo non è un indirizzo
     */
    static URI indirizzoOllama(String testo) {
        String pulito = testo.strip();
        if (pulito.startsWith(":")) {
            pulito = "localhost" + pulito;
        }
        if (!pulito.contains("://")) {
            pulito = "http://" + pulito;
        }
        try {
            URI letto = new URI(pulito);
            String host = letto.getHost();
            if (host == null || host.isBlank()) {
                throw new IllegalArgumentException("Indirizzo di Ollama non valido: " + testo);
            }
            if ("0.0.0.0".equals(host) || "[::]".equals(host)) {
                host = "localhost";
            }
            String protocollo = letto.getScheme().toLowerCase(Locale.ROOT);
            int porta = letto.getPort() == -1 && "http".equals(protocollo) ? PORTA_OLLAMA : letto.getPort();
            return new URI(protocollo, null, host, porta, null, null, null);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Indirizzo di Ollama non valido: " + testo, e);
        }
    }
}
