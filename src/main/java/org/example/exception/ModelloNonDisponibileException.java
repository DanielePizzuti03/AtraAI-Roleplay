package org.example.exception;

import java.io.Serial;

/**
 * Il modello IA non ha potuto rispondere: Ollama spento, modello non installato,
 * tempo scaduto o risposta non valida. Il messaggio spiega all'utente cosa fare;
 * la chat resta salvata e la risposta si può rigenerare.
 */
public class ModelloNonDisponibileException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public ModelloNonDisponibileException(String messaggio) {
        super(messaggio);
    }

    public ModelloNonDisponibileException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
