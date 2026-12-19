package org.example.bean;

import java.time.LocalDateTime;

/**
 * Riepilogo di una chat: chi c'è dentro, con quale modello e l'ultimo messaggio scritto.
 *
 * @param botUtilizzabile false se il bot è stato modificato ed è di nuovo in attesa
 */
public record RoleplayBean(int id, int idBot, String nomeBot, String fotoBot, boolean botUtilizzabile,
                           String nomePersona, ModelloBean modello,
                           String ultimoMessaggio, LocalDateTime ultimaAttivita) {
}
