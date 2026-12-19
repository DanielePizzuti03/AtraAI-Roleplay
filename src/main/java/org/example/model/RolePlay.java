package org.example.model;

import org.example.util.Orologio;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sessione di roleplay: accoppia un Bot, una Persona e un Modello dello stesso utente
 * e contiene la conversazione. Bot e Persona sono privati, quindi devono appartenere al proprietario.
 */
public class RolePlay {
    private final int id;
    private final int idProprietario;
    private final Bot bot;
    private final Persona persona;
    private final Modello modello;
    private final LocalDateTime dataCreazione;
    private final Conversazione conversazione = new Conversazione();

    /**
     * Costruttore usato anche dai DAO per ricaricare un roleplay salvato (i messaggi si ricaricano a parte).
     */
    public RolePlay(int id, int idProprietario, Bot bot, Persona persona, Modello modello, LocalDateTime dataCreazione) {
        verificaProprietario(bot, idProprietario);
        verificaProprietario(persona, idProprietario);
        this.id = id;
        this.idProprietario = idProprietario;
        this.bot = bot;
        this.persona = persona;
        this.modello = modello;
        this.dataCreazione = dataCreazione;
    }

    /**
     * Avvia un nuovo roleplay: la chat si apre con il messaggio di benvenuto del bot.
     */
    public static RolePlay avvia(int id, int idProprietario, Bot bot, Persona persona, Modello modello) {
        if (!bot.isUtilizzabile()) {
            throw new IllegalStateException("Il bot '" + bot.getNome() + "' non è ancora stato approvato.");
        }
        RolePlay roleplay = new RolePlay(id, idProprietario, bot, persona, modello, Orologio.adesso());
        if (!bot.getMsgBenvenuto().isBlank()) {
            roleplay.conversazione.aggiungi(bot.getMsgBenvenuto(), Mittente.BOT);
        }
        return roleplay;
    }

    /**
     * Data dell'ultimo messaggio (o della creazione): serve a mettere in cima le chat più recenti.
     */
    public LocalDateTime getUltimaAttivita() {
        List<Messaggio> messaggi = conversazione.getMessaggi();
        return messaggi.isEmpty() ? dataCreazione : messaggi.getLast().getData();
    }

    private static void verificaProprietario(Entita entita, int idProprietario) {
        if (entita.getIdProprietario() != idProprietario) {
            throw new IllegalArgumentException("'" + entita.getNome() + "' appartiene a un altro utente.");
        }
    }

    // Getter
    public int getId() { return id; }
    public int getIdProprietario() { return idProprietario; }
    public Bot getBot() { return bot; }
    public Persona getPersona() { return persona; }
    public Modello getModello() { return modello; }
    public LocalDateTime getDataCreazione() { return dataCreazione; }
    public Conversazione getConversazione() { return conversazione; }
}
