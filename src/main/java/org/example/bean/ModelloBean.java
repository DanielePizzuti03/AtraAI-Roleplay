package org.example.bean;

/**
 * Scheda di un modello da mostrare all'utente mentre sceglie con cosa fare roleplay.
 * Il codice identifica il modello quando si crea la sessione. L'icona è il codice Ikonli da mostrare accanto
 * al nome (es. "mdi2p-pizza").
 */
public record ModelloBean(String codice, String nome, String icona, String descrizione) {
}
