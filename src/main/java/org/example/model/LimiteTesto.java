package org.example.model;

import org.example.exception.DatiNonValidiException;

/**
 * Limiti dei testi che finiscono nel contesto letto dal modello a ogni messaggio: i campi di bot e identità
 * e i messaggi della chat. Con questi limiti, anche tutti pieni, scheda e ultimo messaggio
 * lasciano spazio alla conversazione anche in una finestra di 8.192 token, la più piccola usata finora.
 * <p>
 * Le emoji non sono ammesse: con alcuni modelli una sola emoji vale più di 3 token (misurato),
 * quindi pochi caratteri basterebbero a riempire la finestra. Restano lettere accentate e punteggiatura.
 */
public enum LimiteTesto {
    NOME("Nome", 40),
    INTRODUZIONE("Introduzione", 200),
    // Aspetto, carattere e scenario allargati il 01/11/2026 insieme alle finestre di 16K e 32K: con tutti i campi
    // pieni regole e schede passano da circa 3.500 a 4.200 token, e una finestra di 8K ricorda circa 19 messaggi invece di 24.
    // Il carattere è il più largo perché è quello che il modello usa di più per restare nel personaggio.
    ASPETTO_FISICO("Aspetto fisico", 1200),
    CARATTERE("Carattere", 1500),
    SCENARIO("Scenario", 1000),
    ALTRE_INFO("Altre info", 600),
    BENVENUTO("Messaggio di benvenuto", 800),
    GUSTI_PIACE("Cosa mi piace", 300),
    GUSTI_NON_PIACE("Cosa non mi piace", 300),
    MESSAGGIO("Messaggio", 3000);

    private static final int ULTIMO_LATINO_1 = 0x00FF;
    private static final int UNISCI_EMOJI = 0x200D;        // Zero Width Joiner, unisce più emoji in una
    private static final int VARIANTE_EMOJI = 0xFE0F;      // chiede di disegnare il simbolo precedente come emoji

    private final String campo;
    private final int massimo;

    LimiteTesto(String campo, int massimo) {
        this.campo = campo;
        this.massimo = massimo;
    }

    /**
     * @throws DatiNonValidiException se il testo è troppo lungo o contiene emoji, con un messaggio
     *                                che dice quale campo correggere
     */
    public void verifica(String testo) throws DatiNonValidiException {
        if (testo == null) {
            return;
        }
        if (testo.length() > massimo) {
            throw new DatiNonValidiException("Il campo \"" + campo + "\" può avere al massimo " + massimo
                    + " caratteri (ora sono " + testo.length() + ").");
        }
        if (testo.codePoints().anyMatch(LimiteTesto::isEmoji)) {
            throw new DatiNonValidiException("Il campo \"" + campo + "\" non può contenere emoji:"
                    + " per azioni ed emozioni usa il testo tra asterischi.");
        }
    }

    /**
     * Emoji e pittogrammi (anche quelli composti). Non lo sono lettere accentate, punteggiatura
     * e i simboli comuni dell'alfabeto latino come © e °.
     */
    public static boolean isEmoji(int codePoint) {
        return Character.isSupplementaryCodePoint(codePoint)
                || codePoint == UNISCI_EMOJI
                || codePoint == VARIANTE_EMOJI
                || (codePoint > ULTIMO_LATINO_1 && Character.getType(codePoint) == Character.OTHER_SYMBOL);
    }

    public String getCampo() { return campo; }
    public int getMassimo() { return massimo; }
}
