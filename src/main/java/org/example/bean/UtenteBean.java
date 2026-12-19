package org.example.bean;

import java.time.LocalDate;

/**
 * Dati dell'utente da mostrare nelle interfacce (mai l'hash della password).
 */
public record UtenteBean(int id, String username, String email, boolean amministratore, LocalDate dataRegistrazione) {
}
