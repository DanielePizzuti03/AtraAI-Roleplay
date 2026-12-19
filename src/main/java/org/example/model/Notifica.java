package org.example.model;

import java.time.LocalDateTime;

/**
 * Comunicazione tra persone reali legata a un bot: avviso all'amministratore
 * di un nuovo bot da moderare, oppure esito della moderazione per il proprietario.
 */
public class Notifica {
    private final int id;
    private final int idDestinatario;
    private final int idBot;
    private final TipoNotifica tipo;
    private final String testo;
    private final LocalDateTime data;
    private boolean letta;

    public Notifica(int id, int idDestinatario, int idBot, TipoNotifica tipo, String testo, LocalDateTime data) {
        this.id = id;
        this.idDestinatario = idDestinatario;
        this.idBot = idBot;
        this.tipo = tipo;
        this.testo = testo;
        this.data = data;
        this.letta = false;
    }

    public void segnaComeLetta() {
        this.letta = true;
    }

    // Getter
    public int getId() { return id; }
    public int getIdDestinatario() { return idDestinatario; }
    public int getIdBot() { return idBot; }
    public TipoNotifica getTipo() { return tipo; }
    public String getTesto() { return testo; }
    public LocalDateTime getData() { return data; }
    public boolean isLetta() { return letta; }
}
