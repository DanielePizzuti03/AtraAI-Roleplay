package org.example.util;

import org.junit.jupiter.api.Test;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test dell'hashing delle password (PasswordUtil): la password in chiaro non viene salvata,
 * solo quella giusta supera la verifica e gli hash già salvati nel formato precedente restano validi.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class PasswordUtilTest {

    private static final String PASSWORD = "Segreta123";

    @Test
    void soloLaPasswordGiustaSuperaLaVerifica() {
        String hash = PasswordUtil.hash(PASSWORD);

        assertFalse(hash.contains(PASSWORD), "la password in chiaro non deve comparire nell'hash");
        assertTrue(PasswordUtil.verifica(PASSWORD, hash));
        assertFalse(PasswordUtil.verifica("segreta123", hash));
    }

    @Test
    void laStessaPasswordDaHashDiversiGrazieAlSalt() {
        String primo = PasswordUtil.hash(PASSWORD);
        String secondo = PasswordUtil.hash(PASSWORD);

        assertNotEquals(primo, secondo);
        assertTrue(PasswordUtil.verifica(PASSWORD, secondo));
    }

    @Test
    void gliHashDelFormatoPrecedenteRestanoValidi() throws Exception {
        // "salt:hash" con 210.000 iterazioni: il formato degli account già salvati nella versione full
        byte[] salt = new byte[16];
        byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(PASSWORD.toCharArray(), salt, 210_000, 256)).getEncoded();
        String salvato = Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);

        assertTrue(PasswordUtil.verifica(PASSWORD, salvato));
        assertFalse(PasswordUtil.verifica("Sbagliata123", salvato));
    }

    @Test
    void unaPasswordInChiaroNonEUnHashValido() {
        assertFalse(PasswordUtil.formatoValido(PASSWORD));
        assertFalse(PasswordUtil.formatoValido("pbkdf2-sha256:0:AAAA:AAAA"));
        assertFalse(PasswordUtil.verifica(PASSWORD, PASSWORD));
    }
}
