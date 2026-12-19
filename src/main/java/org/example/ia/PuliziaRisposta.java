package org.example.ia;

/**
 * Toglie dalla risposta del modello le parti che l'utente non deve vedere:
 * il ragionamento (think / thinking), i marcatori RESPONSE di alcuni fine-tune
 * e il nome del personaggio messo davanti alla battuta (es. "Dante: ...").
 */
public final class PuliziaRisposta {
    private static final String[] FINI_RAGIONAMENTO = {"</think>", "</thinking>"};
    private static final String INIZIO_RISPOSTA = "<RESPONSE>";
    private static final String FINE_RISPOSTA = "</RESPONSE>";

    private PuliziaRisposta() {
    }

    public static String ripulisci(String testo, String nomePersonaggio) {
        String risposta = testo;
        for (String fine : FINI_RAGIONAMENTO) {
            risposta = dopoUltimo(risposta, fine);
        }
        risposta = dopoUltimo(risposta, INIZIO_RISPOSTA).replace(FINE_RISPOSTA, "").strip();
        return senzaNome(risposta, nomePersonaggio);
    }

    private static String dopoUltimo(String testo, String marcatore) {
        int posizione = testo.lastIndexOf(marcatore);
        return posizione >= 0 ? testo.substring(posizione + marcatore.length()) : testo;
    }

    /**
     * Accetta sia il nome completo ("Dante Alighieri:") sia il solo primo nome ("Dante:").
     */
    private static String senzaNome(String testo, String nomePersonaggio) {
        String nome = nomePersonaggio.strip();
        if (nome.isEmpty()) {
            return testo;
        }
        String primoNome = nome.split("\\s+")[0];
        for (String candidato : new String[]{nome, primoNome}) {
            String prefisso = candidato + ":";
            if (testo.startsWith(prefisso)) {
                return testo.substring(prefisso.length()).strip();
            }
        }
        return testo;
    }
}
