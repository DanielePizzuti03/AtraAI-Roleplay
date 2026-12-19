package org.example.bean;

import org.example.model.TipoNotifica;

import java.time.LocalDateTime;

public record NotificaBean(TipoNotifica tipo, String testo, LocalDateTime data, boolean letta) {
}
