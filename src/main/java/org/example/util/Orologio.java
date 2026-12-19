package org.example.util;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * L'unico punto da cui l'applicazione prende data e ora, con il fuso orario del computer
 * dichiarato in modo esplicito invece di lasciarlo implicito in ogni {@code now()}.
 */
public final class Orologio {

    private static final Clock SISTEMA = Clock.systemDefaultZone();

    private Orologio() {
    }

    public static LocalDate oggi() {
        return LocalDate.now(SISTEMA);
    }

    public static LocalDateTime adesso() {
        return LocalDateTime.now(SISTEMA);
    }
}
