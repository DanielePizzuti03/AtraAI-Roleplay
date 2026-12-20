package org.example.ia;

import org.example.model.Bot;
import org.example.model.Entita;
import org.example.model.LimiteTesto;
import org.example.model.Messaggio;
import org.example.model.Persona;
import org.example.model.RolePlay;

import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Prepara il contesto da inviare all'IA a partire da un roleplay. I modelli non ricordano nulla tra una risposta
 * e l'altra, quindi a ogni messaggio ricevono tutto: il system prompt (regole, schede dei personaggi, promemoria)
 * e lo storico. Le regole sono scritte nel file regole.txt ({@link RegolePrompt}).
 * <p>
 * Lo storico è quello che entra nella finestra di contesto del modello: si parte dal messaggio più recente e si
 * torna indietro finché c'è posto, lasciando sempre spazio al system prompt e alla risposta.
 */
public class CostruttoreContesto {
    // Margine per l'imprecisione della stima e per i segni del formato di chat
    private static final int MARGINE = 400;
    private static final int TOKEN_PER_MESSAGGIO = 8;
    // Token per carattere, misurati sui modelli provati (30-31/10/2026) e arrotondati per eccesso. Casi peggiori:
    // italiano 3,3 caratteri per token, simboli 1,3 token ed emoji 3,3 token
    private static final double TOKEN_PER_CARATTERE_ASCII = 1 / 3.0;
    private static final double TOKEN_PER_ALTRO_CARATTERE = 1.5;   // lettere accentate, punteggiatura, simboli
    private static final double TOKEN_PER_EMOJI = 3.5;
    private static final int ULTIMO_ASCII = 0x7F;

    private final ToIntFunction<RolePlay> finestra;
    private final RegolePrompt regole;

    /**
     * Con la finestra di contesto della pizza scelta nella chat (il num_ctx del suo Modelfile).
     */
    public CostruttoreContesto() {
        this(roleplay -> roleplay.getModello().getFinestraToken());
    }

    /**
     * Con una finestra fissa per tutte le chat (es. nei test, per riempirla con pochi messaggi).
     */
    public CostruttoreContesto(int finestraToken) {
        this(roleplay -> finestraToken);
    }

    private CostruttoreContesto(ToIntFunction<RolePlay> finestra) {
        this.finestra = finestra;
        this.regole = RegolePrompt.dellApp();
    }

    public ContestoIA costruisci(RolePlay roleplay) {
        Bot bot = roleplay.getBot();
        String schede = schede(roleplay);
        // Il promemoria finale pesa di più per i modelli: ricorda il confine tra storia e realtà
        String systemPrompt = schede + "\n" + regole.promemoria(bot.getNome(), roleplay.getPersona().getNome());
        // Spazio lasciato alla risposta: è il PARAMETER num_predict del Modelfile della pizza
        int disponibili = finestra.applyAsInt(roleplay) - roleplay.getModello().getRispostaToken() - MARGINE
                - stimaToken(systemPrompt);
        return new ContestoIA(bot.getNome(), systemPrompt,
                scegliStorico(roleplay.getConversazione().getMessaggi(), disponibili));
    }

    /**
     * Il blocco di messaggi più recenti che entra nei token disponibili. L'ultimo messaggio c'è sempre,
     * anche se da solo sfora: è quello a cui il bot deve rispondere.
     */
    private static List<Messaggio> scegliStorico(List<Messaggio> messaggi, int tokenDisponibili) {
        int rimasti = tokenDisponibili;
        int inizio = messaggi.size();
        while (inizio > 0) {
            Messaggio precedente = messaggi.get(inizio - 1);
            int costo = stimaToken(precedente.getTesto()) + TOKEN_PER_MESSAGGIO;
            if (costo > rimasti) {
                break;
            }
            rimasti -= costo;
            inizio--;
        }
        if (inizio == messaggi.size() && !messaggi.isEmpty()) {
            inizio--;
        }
        return List.copyOf(messaggi.subList(inizio, messaggi.size()));
    }

    /**
     * Stima prudente dei token di un testo, senza il tokenizzatore del modello (che sta in Ollama):
     * ogni carattere pesa in base al tipo, perché un'emoji può valere quanto dieci lettere.
     * Le emoji non si possono scrivere (LimiteTesto), ma possono arrivare dalle risposte dei modelli.
     */
    public static int stimaToken(String testo) {
        double token = testo.codePoints().mapToDouble(CostruttoreContesto::pesoInToken).sum();
        return (int) Math.ceil(token);
    }

    private static double pesoInToken(int codePoint) {
        if (codePoint <= ULTIMO_ASCII) {
            return TOKEN_PER_CARATTERE_ASCII;
        }
        return LimiteTesto.isEmoji(codePoint) ? TOKEN_PER_EMOJI : TOKEN_PER_ALTRO_CARATTERE;
    }

    private String schede(RolePlay roleplay) {
        Bot bot = roleplay.getBot();
        Persona persona = roleplay.getPersona();
        StringBuilder prompt = new StringBuilder();

        prompt.append("=== REGOLE ===\n")
                .append(regole.regole(bot.getNome(), persona.getNome())).append("\n\n");

        prompt.append("=== IL TUO PERSONAGGIO ===\n");
        appendScheda(prompt, bot);
        appendRiga(prompt, "Scenario", bot.getScenario());
        appendRiga(prompt, "Altre informazioni", bot.getInfoSec());

        prompt.append("\n=== IL PERSONAGGIO DELL'UTENTE ===\n");
        appendScheda(prompt, persona);
        appendRiga(prompt, "Cose che ama", persona.getGustiPiace());
        appendRiga(prompt, "Cose che non sopporta", persona.getGustiNonPiace());
        return prompt.toString();
    }

    private static void appendScheda(StringBuilder prompt, Entita entita) {
        prompt.append("Nome: ").append(entita.getNome())
                .append(" (").append(entita.getEta()).append(" anni, ")
                .append(entita.getSesso().getDescrizione()).append(")\n");
        appendRiga(prompt, "Aspetto fisico", entita.getAspettoFisico());
        appendRiga(prompt, "Carattere", entita.getCarattere());
    }

    private static void appendRiga(StringBuilder prompt, String etichetta, String valore) {
        if (!valore.isBlank()) {
            prompt.append(etichetta).append(": ").append(valore).append('\n');
        }
    }
}
