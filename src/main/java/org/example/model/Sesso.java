package org.example.model;

public enum Sesso {
    M("maschio"),
    F("femmina"),
    N("non binario");

    private final String descrizione; // Forma estesa usata nel prompt per l'IA

    Sesso(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getDescrizione() { return descrizione; }
}
