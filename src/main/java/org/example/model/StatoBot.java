package org.example.model;

/**
 * Stati di moderazione di un Bot. Un bot nasce IN_ATTESA e torna IN_ATTESA
 * ogni volta che il proprietario lo modifica.
 */
public enum StatoBot {
    IN_ATTESA("In Attesa"),
    APPROVATO("Approvato"),
    RIFIUTATO("Rifiutato");

    private final String etichetta;

    StatoBot(String etichetta) {
        this.etichetta = etichetta;
    }

    public String getEtichetta() { return etichetta; }
}
