package org.example.bean;

import java.time.LocalDateTime;

/**
 * Un messaggio della chat così come lo mostrano le interfacce.
 */
public record MessaggioBean(int id, String testo, LocalDateTime data, boolean delBot) {
}
