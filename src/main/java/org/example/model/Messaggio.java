package org.example.model;

import java.time.LocalDateTime;

public class Messaggio {
    private final int id;
    private final String testo;
    private final LocalDateTime data;
    private final Mittente mittente;

    public Messaggio(int id, String testo, LocalDateTime data, Mittente mittente) {
        this.id = id;
        this.testo = testo;
        this.data = data;
        this.mittente = mittente;
    }

    public boolean isDelBot() {
        return mittente == Mittente.BOT;
    }

    // Getter
    public int getId() { return id; }
    public String getTesto() { return testo; }
    public LocalDateTime getData() { return data; }
    public Mittente getMittente() { return mittente; }
}
