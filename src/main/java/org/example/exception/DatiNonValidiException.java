package org.example.exception;

import java.io.Serial;

/**
 * Lanciata quando i dati inseriti dall'utente violano le regole del dominio
 * (es. età inferiore a 18, campi obbligatori vuoti).
 * Il messaggio è pensato per essere mostrato direttamente nella GUI.
 */
public class DatiNonValidiException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }
}
