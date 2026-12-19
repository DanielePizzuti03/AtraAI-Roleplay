package org.example.applicativo;

import org.example.model.User;

/**
 * Singleton con l'utente autenticato. Solo i controller applicativi
 * (stesso package) possono aprire o chiudere la sessione.
 */
public final class Sessione {
    private static final Sessione ISTANZA = new Sessione();

    private User utente;

    private Sessione() {
    }

    public static Sessione getInstance() {
        return ISTANZA;
    }

    synchronized void apri(User utente) {
        this.utente = utente;
    }

    synchronized void chiudi() {
        this.utente = null;
    }

    public synchronized boolean isAperta() {
        return utente != null;
    }

    synchronized User getUtente() {
        if (utente == null) {
            throw new IllegalStateException("Nessun utente autenticato.");
        }
        return utente;
    }
}
