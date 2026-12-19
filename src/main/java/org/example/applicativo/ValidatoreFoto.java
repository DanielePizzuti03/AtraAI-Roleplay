package org.example.applicativo;

import org.example.exception.DatiNonValidiException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Controlla una foto scelta dall'utente (estensione 6b del caso d'uso): deve esistere, essere un .jpg o un .png
 * e non superare la dimensione massima. La foto è facoltativa: un percorso vuoto vuol dire "nessuna foto".
 * Dal 01/11/2026 sono ammessi anche i PNG (spesso i ritratti dei personaggi sono in PNG) e i limiti sono più larghi:
 * l'app mostra le foto già ridotte alla misura che serve, sfondo della chat compreso.
 */
final class ValidatoreFoto {
    // La foto del bot fa anche da sfondo alla chat, quindi può essere grande
    private static final int MASSIMO_MB = 15;
    private static final long BYTE_PER_MB = 1024L * 1024;

    private ValidatoreFoto() {
    }

    static void valida(String percorso) throws DatiNonValidiException {
        if (percorso == null || percorso.isBlank()) {
            return;
        }
        Path foto;
        try {
            foto = Path.of(percorso);
        } catch (InvalidPathException _) {
            throw new DatiNonValidiException("Il percorso della foto non è valido.");
        }
        Path nomeFile = foto.getFileName();
        String nome = nomeFile == null ? "" : nomeFile.toString().toLowerCase(Locale.ROOT);
        if (!nome.endsWith(".jpg") && !nome.endsWith(".jpeg") && !nome.endsWith(".png")) {
            throw new DatiNonValidiException("Formato non supportato: la foto deve essere un file .jpg o .png.");
        }
        if (!Files.isRegularFile(foto)) {
            throw new DatiNonValidiException("La foto selezionata non esiste più.");
        }
        try {
            if (Files.size(foto) > MASSIMO_MB * BYTE_PER_MB) {
                throw new DatiNonValidiException("La foto è troppo grande: il massimo è " + MASSIMO_MB + " MB.");
            }
        } catch (IOException _) {
            throw new DatiNonValidiException("Impossibile leggere la foto selezionata.");
        }
    }
}
