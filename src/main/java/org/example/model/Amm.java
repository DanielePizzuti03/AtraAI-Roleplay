package org.example.model;

import java.time.LocalDate;

/**
 * Amministratore della piattaforma. La logica di moderazione (approva/rifiuta + notifica)
 * sta nel controller applicativo; qui resta solo il ruolo.
 */
public class Amm extends User {

    public Amm(int id, String username, String passwordHash, String email, LocalDate dataReg) {
        super(id, username, passwordHash, email, dataReg);
    }

    @Override
    public boolean isAmministratore() { return true; }
}
