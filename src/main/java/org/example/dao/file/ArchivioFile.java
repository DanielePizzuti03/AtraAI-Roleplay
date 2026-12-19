package org.example.dao.file;

import org.example.exception.PersistenzaException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Stream;

/**
 * Una cartella che contiene un file .properties per ogni elemento salvato,
 * chiamato con il suo id (es. dati/file/bot/3.properties). I file sono leggibili a mano.
 */
public class ArchivioFile {
    private static final String ESTENSIONE = ".properties";
    // Un file così rimasto dopo un'interruzione non è un elemento: ids() lo ignora e il salvataggio dopo lo sovrascrive
    private static final String ESTENSIONE_TEMPORANEA = ".tmp";

    private final Path cartella;

    public ArchivioFile(Path cartella) {
        this.cartella = cartella;
    }

    public int nuovoId() throws PersistenzaException {
        return ids().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    /**
     * Scrive prima su un file temporaneo e poi lo sostituisce all'originale in un colpo solo: se il salvataggio
     * si interrompe a metà (es. il PC si spegne), il file precedente resta intatto. Conta soprattutto per le chat,
     * che stanno in un solo file riscritto a ogni messaggio.
     */
    public void scrivi(int id, Properties dati) throws PersistenzaException {
        Path file = file(id);
        Path temporaneo = cartella.resolve(id + ESTENSIONE_TEMPORANEA);
        try {
            Files.createDirectories(cartella);
            try (FileChannel canale = FileChannel.open(temporaneo, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
                 Writer writer = Channels.newWriter(canale, StandardCharsets.UTF_8)) {
                dati.store(writer, null);
                canale.force(true);
            }
            sostituisci(temporaneo, file);
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile salvare il file " + file.toAbsolutePath(), e);
        }
    }

    private static void sostituisci(Path temporaneo, Path file) throws IOException {
        try {
            Files.move(temporaneo, file, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException _) {
            Files.move(temporaneo, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public Optional<Properties> leggi(int id) throws PersistenzaException {
        Path file = file(id);
        return Files.exists(file) ? Optional.of(carica(file)) : Optional.empty();
    }

    public List<Properties> leggiTutti() throws PersistenzaException {
        List<Properties> tutti = new ArrayList<>();
        for (int id : ids()) {
            tutti.add(carica(file(id)));
        }
        return tutti;
    }

    public void elimina(int id) throws PersistenzaException {
        Path file = file(id);
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile eliminare il file " + file.toAbsolutePath(), e);
        }
    }

    /**
     * Gli id presenti, ricavati dai nomi dei file e in ordine crescente.
     */
    private List<Integer> ids() throws PersistenzaException {
        if (!Files.isDirectory(cartella)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(cartella)) {
            return files.map(f -> f.getFileName().toString())
                    .filter(nome -> nome.endsWith(ESTENSIONE))
                    .map(nome -> nome.substring(0, nome.length() - ESTENSIONE.length()))
                    .filter(nome -> nome.matches("\\d+"))
                    .map(Integer::valueOf)
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile leggere la cartella " + cartella.toAbsolutePath(), e);
        }
    }

    private static Properties carica(Path file) throws PersistenzaException {
        Properties dati = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            dati.load(reader);
            return dati;
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile leggere il file " + file.toAbsolutePath(), e);
        }
    }

    private Path file(int id) {
        return cartella.resolve(id + ESTENSIONE);
    }
}
