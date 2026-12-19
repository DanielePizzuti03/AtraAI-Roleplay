package org.example.model;

public enum TipoNotifica {
    BOT_DA_REVISIONARE, // Utente -> Amministratore: c'è un nuovo bot da moderare
    BOT_APPROVATO,      // Amministratore -> Utente
    BOT_RIFIUTATO       // Amministratore -> Utente
}
