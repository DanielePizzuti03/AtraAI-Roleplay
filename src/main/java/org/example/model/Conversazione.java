package org.example.model;

import org.example.util.Orologio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Storico dei messaggi di un roleplay, in ordine cronologico.
 * Esiste solo dentro il suo RolePlay (composizione).
 */
public class Conversazione {
    private final List<Messaggio> messaggi = new ArrayList<>();
    private int ultimoId = 0;

    /**
     * Crea un nuovo messaggio con il prossimo id libero e lo accoda alla chat.
     */
    public Messaggio aggiungi(String testo, Mittente mittente) {
        ultimoId++;
        Messaggio messaggio = new Messaggio(ultimoId, testo, Orologio.adesso(), mittente);
        messaggi.add(messaggio);
        return messaggio;
    }

    /**
     * Usato dai DAO per ricaricare un messaggio salvato (vanno caricati in ordine cronologico).
     */
    public void carica(Messaggio messaggio) {
        messaggi.add(messaggio);
        ultimoId = Math.max(ultimoId, messaggio.getId());
    }

    public void elimina(Messaggio messaggio) {
        messaggi.remove(messaggio);
    }

    public Optional<Messaggio> trova(int idMessaggio) {
        return messaggi.stream().filter(m -> m.getId() == idMessaggio).findFirst();
    }

    /**
     * L'ultimo messaggio della chat, se è del bot: è quello che "Rigenera risposta" sostituisce.
     */
    public Optional<Messaggio> ultimaRispostaBot() {
        if (messaggi.isEmpty() || !messaggi.getLast().isDelBot()) {
            return Optional.empty();
        }
        return Optional.of(messaggi.getLast());
    }

    public List<Messaggio> getMessaggi() {
        return Collections.unmodifiableList(messaggi);
    }
}
