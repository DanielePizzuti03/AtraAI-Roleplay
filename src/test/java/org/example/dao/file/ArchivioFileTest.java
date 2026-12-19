package org.example.dao.file;

import org.example.exception.PersistenzaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test del salvataggio su file (ArchivioFile): un salvataggio interrotto non deve mai rovinare il file già presente,
 * che per una chat contiene tutti i messaggi.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class ArchivioFileTest {
    private static final String TESTO = "testo";

    @TempDir
    Path cartella;

    private ArchivioFile archivio;

    @BeforeEach
    void preparaArchivio() {
        archivio = new ArchivioFile(cartella);
    }

    @Test
    void unNuovoSalvataggioSostituisceIlFileSenzaLasciareTemporanei() throws Exception {
        archivio.scrivi(1, dati("prima"));
        archivio.scrivi(1, dati("dopo"));

        assertEquals("dopo", archivio.leggi(1).orElseThrow().getProperty(TESTO));
        assertEquals(List.of("1.properties"), nomiDeiFile());
    }

    @Test
    void seIlSalvataggioFallisceIlFileGiaPresenteRestaIntatto() throws Exception {
        archivio.scrivi(1, dati("originale"));
        // Una cartella al posto del file temporaneo: la scrittura non può riuscire
        Files.createDirectory(cartella.resolve("1.tmp"));

        Properties nuovi = dati("nuovo");
        assertThrows(PersistenzaException.class, () -> archivio.scrivi(1, nuovi));

        assertEquals("originale", archivio.leggi(1).orElseThrow().getProperty(TESTO));
    }

    @Test
    void unTemporaneoRimastoDopoUnInterruzioneNonEUnElemento() throws Exception {
        archivio.scrivi(1, dati("salvato"));
        Files.writeString(cartella.resolve("7.tmp"), "testo=scritto a met");

        assertEquals(1, archivio.leggiTutti().size());
        assertEquals(2, archivio.nuovoId(), "il numero del temporaneo non va contato");

        archivio.scrivi(7, dati("riscritto"));
        assertEquals("riscritto", archivio.leggi(7).orElseThrow().getProperty(TESTO));
    }

    private static Properties dati(String testo) {
        Properties dati = new Properties();
        dati.setProperty(TESTO, testo);
        return dati;
    }

    private List<String> nomiDeiFile() throws IOException {
        try (Stream<Path> files = Files.list(cartella)) {
            return files.map(f -> f.getFileName().toString()).toList();
        }
    }
}
