package org.example.ia;

import org.example.model.Messaggio;

import java.util.List;

/**
 * Tutto ciò che viene inviato al modello: un system prompt (regole + schede dei personaggi)
 * e lo storico recente con i ruoli utente/bot, nel formato chiesto dalle API chat.
 * Il nome del personaggio serve a ripulire la risposta (es. "Dante: ...").
 */
public record ContestoIA(String nomePersonaggio, String systemPrompt, List<Messaggio> storico) {

    public ContestoIA {
        storico = List.copyOf(storico);
    }
}
