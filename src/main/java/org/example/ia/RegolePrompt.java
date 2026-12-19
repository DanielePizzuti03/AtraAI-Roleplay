package org.example.ia;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Le regole del system prompt, scritte nel file di testo regole.txt invece che nel codice: le regole del gioco,
 * i limiti Safe For Work sui contenuti e il promemoria finale. In ogni sezione {{bot}} diventa
 * il nome del personaggio interpretato dal bot e {{char}} quello dell'identità dell'utente.
 * <p>
 * Il file si legge una volta sola e si controlla tutto subito: se manca una sezione, o è vuota, si ferma l'app
 * (Main la controlla all'avvio), perché un prompt senza regole non deve mai arrivare al modello.
 */
public final class RegolePrompt {
    private static final String RISORSA = "/org/example/regole.txt";
    private static final String INIZIO_SEZIONE = "## ";
    private static final String COMMENTO = "#";
    private static final String SEZIONE_ROLEPLAY = "Roleplay";
    private static final String SEZIONE_SFW = "SFW";
    private static final String SEZIONE_PROMEMORIA = "Promemoria";
    private static final List<String> OBBLIGATORIE = List.of(SEZIONE_ROLEPLAY, SEZIONE_SFW, SEZIONE_PROMEMORIA);
    private static final String SEGNAPOSTO_BOT = "{{bot}}";
    private static final String SEGNAPOSTO_PERSONA = "{{char}}";
    private static final Pattern SEGNAPOSTO = Pattern.compile("\\{\\{[^{}]*}}");

    private static RegolePrompt dellApp;

    private final Map<String, String> sezioni;

    private RegolePrompt(Map<String, String> sezioni) {
        this.sezioni = sezioni;
        sezioni.forEach(RegolePrompt::verificaSegnaposto);
        OBBLIGATORIE.forEach(titolo -> obbligatoria(sezioni, titolo));
    }

    /**
     * Le regole di regole.txt, lette alla prima richiesta.
     *
     * @throws IllegalStateException se il file manca o non ha tutte le sezioni
     */
    public static synchronized RegolePrompt dellApp() {
        if (dellApp == null) {
            dellApp = daTesto(testoDellaRisorsa());
        }
        return dellApp;
    }

    /**
     * Le regole scritte nel testo di un file come regole.txt: sezioni "## Nome", righe "#" di commento.
     * Ogni regola è un paragrafo: può andare a capo per leggerla meglio, e una riga vuota la separa dalla successiva.
     * Nel prompt ogni paragrafo diventa una riga sola.
     */
    static RegolePrompt daTesto(String testo) {
        return new RegolePrompt(sezioni(testo.lines().toList()));
    }

    /**
     * Le regole del gioco seguite dai limiti Safe For Work, una per riga, con i nomi del bot e dell'identità.
     */
    public String regole(String nomeBot, String nomePersona) {
        return conNomi(sezioni.get(SEZIONE_ROLEPLAY) + "\n" + sezioni.get(SEZIONE_SFW), nomeBot, nomePersona);
    }

    /**
     * L'ultima frase del prompt: ricorda al modello il confine tra storia e realtà.
     */
    public String promemoria(String nomeBot, String nomePersona) {
        return conNomi(sezioni.get(SEZIONE_PROMEMORIA), nomeBot, nomePersona);
    }

    private static String conNomi(String testo, String nomeBot, String nomePersona) {
        return testo.replace(SEGNAPOSTO_BOT, nomeBot).replace(SEGNAPOSTO_PERSONA, nomePersona);
    }

    /**
     * Un segnaposto scritto male (es. {{Bot}}) arriverebbe al modello così com'è: meglio fermarsi subito.
     */
    private static void verificaSegnaposto(String titolo, String testo) {
        Matcher segnaposto = SEGNAPOSTO.matcher(testo);
        while (segnaposto.find()) {
            String trovato = segnaposto.group();
            if (!trovato.equals(SEGNAPOSTO_BOT) && !trovato.equals(SEGNAPOSTO_PERSONA)) {
                throw new IllegalStateException("In " + RISORSA + ", sezione \"" + titolo + "\", c'è il segnaposto "
                        + trovato + ": si possono usare solo " + SEGNAPOSTO_BOT + " e " + SEGNAPOSTO_PERSONA + ".");
            }
        }
    }

    private static Map<String, String> sezioni(List<String> righe) {
        Map<String, String> sezioni = new HashMap<>();
        String titolo = null;
        List<String> paragrafi = new ArrayList<>();
        StringBuilder paragrafo = new StringBuilder();
        for (String riga : righe) {
            String pulita = riga.strip();
            if (riga.startsWith(INIZIO_SEZIONE)) {
                chiudiParagrafo(paragrafi, paragrafo);
                aggiungi(sezioni, titolo, paragrafi);
                titolo = riga.substring(INIZIO_SEZIONE.length()).strip();
                paragrafi = new ArrayList<>();
            } else if (pulita.isEmpty()) {
                chiudiParagrafo(paragrafi, paragrafo);
            } else if (titolo != null && !pulita.startsWith(COMMENTO)) {
                paragrafo.append(paragrafo.isEmpty() ? "" : " ").append(pulita);
            }
        }
        chiudiParagrafo(paragrafi, paragrafo);
        aggiungi(sezioni, titolo, paragrafi);
        return sezioni;
    }

    private static void chiudiParagrafo(List<String> paragrafi, StringBuilder paragrafo) {
        if (!paragrafo.isEmpty()) {
            paragrafi.add(paragrafo.toString());
            paragrafo.setLength(0);
        }
    }

    private static void aggiungi(Map<String, String> sezioni, String titolo, List<String> paragrafi) {
        if (titolo != null) {
            sezioni.put(titolo, String.join("\n", paragrafi));
        }
    }

    private static String obbligatoria(Map<String, String> sezioni, String titolo) {
        String testo = sezioni.getOrDefault(titolo, "");
        if (testo.isEmpty()) {
            throw new IllegalStateException("In " + RISORSA + " manca la sezione \"" + INIZIO_SEZIONE + titolo
                    + "\" (o è vuota): senza regole il modello non può rispondere.");
        }
        return testo;
    }

    private static String testoDellaRisorsa() {
        try (InputStream in = RegolePrompt.class.getResourceAsStream(RISORSA)) {
            if (in == null) {
                throw new IllegalStateException("File delle regole non trovato: " + RISORSA);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile leggere il file delle regole " + RISORSA + ".", e);
        }
    }
}
