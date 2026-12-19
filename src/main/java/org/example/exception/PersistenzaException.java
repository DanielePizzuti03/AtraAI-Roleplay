package org.example.exception;

import java.io.Serial;

/**
 * Lanciata dai DAO quando la lettura o il salvataggio dei dati fallisce
 * (database non raggiungibile, file illeggibile, dati corrotti).
 * Nasconde ai livelli superiori se sotto c'è SQLite oppure il file system.
 */
public class PersistenzaException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public PersistenzaException(String messaggio) {
        super(messaggio);
    }

    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
