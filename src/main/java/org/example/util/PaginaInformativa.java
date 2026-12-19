package org.example.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Le pagine informative delle due interfacce: le Note Legali (dal Login e dalla Homepage) e i Termini di Servizio.
 * Il testo sta in un file di risorse, così si può correggere senza toccare il codice: ogni sezione inizia con una
 * riga "## Titolo", le righe che iniziano con "- " diventano punti elenco
 * e quello che precede la prima sezione è un commento per chi modifica il file.
 */
public enum PaginaInformativa {
    NOTE_LEGALI("NOTE LEGALI", "Note Legali", "note-legali.txt"),
    TOS("TERMINI DI SERVIZIO (TOS)", "TOS", "tos.txt");

    private static final String CARTELLA = "/org/example/";
    private static final String INIZIO_SEZIONE = "## ";
    private static final String PUNTO_ELENCO = "- ";

    private final String intestazione;
    private final String titoloFinestra;
    private final String file;

    PaginaInformativa(String intestazione, String titoloFinestra, String file) {
        this.intestazione = intestazione;
        this.titoloFinestra = titoloFinestra;
        this.file = file;
    }

    /**
     * Una sezione della pagina: il titolo e il testo, già con i punti elenco.
     */
    public record Sezione(String titolo, String testo) {
    }

    public List<Sezione> sezioni() throws IOException {
        List<Sezione> sezioni = new ArrayList<>();
        String titolo = null;
        StringBuilder testo = new StringBuilder();
        for (String riga : righe()) {
            if (riga.startsWith(INIZIO_SEZIONE)) {
                aggiungi(sezioni, titolo, testo);
                titolo = riga.substring(INIZIO_SEZIONE.length()).strip();
                testo.setLength(0);
            } else if (titolo != null) {
                testo.append(riga.startsWith(PUNTO_ELENCO) ? "•  " + riga.substring(PUNTO_ELENCO.length()) : riga)
                        .append('\n');
            }
        }
        aggiungi(sezioni, titolo, testo);
        return sezioni;
    }

    private static void aggiungi(List<Sezione> sezioni, String titolo, StringBuilder testo) {
        if (titolo != null) {
            sezioni.add(new Sezione(titolo, testo.toString().strip()));
        }
    }

    private List<String> righe() throws IOException {
        try (InputStream in = PaginaInformativa.class.getResourceAsStream(CARTELLA + file)) {
            if (in == null) {
                throw new IOException("Testo non trovato: " + CARTELLA + file);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        }
    }

    public String getIntestazione() { return intestazione; }
    public String getTitoloFinestra() { return titoloFinestra; }
}
