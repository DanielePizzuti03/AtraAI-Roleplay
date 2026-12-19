package org.example.model;

import org.example.exception.DatiNonValidiException;
import org.example.util.PasswordUtil;

import java.time.LocalDate;

public class User {
    private static final int LUNGHEZZA_MINIMA_PASSWORD = 8;

    private final int id;
    private final String username;
    private final String passwordHash;
    private final String email;
    private final LocalDate dataReg;

    /**
     * @param passwordHash hash già calcolato con {@link PasswordUtil#hash(String)}, mai la password in chiaro
     */
    public User(int id, String username, String passwordHash, String email, LocalDate dataReg) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.dataReg = dataReg;
    }

    /**
     * Controlla le regole minime di una password, usato in registrazione.
     */
    public static void validaPassword(String password) throws DatiNonValidiException {
        if (password == null || password.length() < LUNGHEZZA_MINIMA_PASSWORD) {
            throw new DatiNonValidiException(
                    "La password deve contenere almeno " + LUNGHEZZA_MINIMA_PASSWORD + " caratteri.");
        }
    }

    public boolean verificaPassword(String password) {
        return password != null && PasswordUtil.verifica(password, passwordHash);
    }

    /**
     * Ridefinito in {@link Amm}: solo l'amministratore può moderare i bot.
     */
    public boolean isAmministratore() { return false; }

    // Getter
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }
    public LocalDate getDataReg() { return dataReg; }
}
