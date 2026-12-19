package org.example.model;

/**
 * Chi ha scritto un messaggio: l'utente (tramite la sua Persona) o il Bot.
 * Corrisponde ai ruoli "user" e "assistant" delle API dei modelli.
 */
public enum Mittente {
    UTENTE,
    BOT
}
