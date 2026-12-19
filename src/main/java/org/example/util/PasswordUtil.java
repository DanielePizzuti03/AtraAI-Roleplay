package org.example.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

/**
 * Calcola e verifica l'hash delle password, così la password in chiaro non viene mai salvata.
 * Si usa PBKDF2-HMAC-SHA256 con salt casuale: a differenza di uno SHA-256 semplice è lento apposta,
 * quindi chi rubasse i dati non potrebbe provare miliardi di password al secondo. Le 600.000 iterazioni
 * sono quelle raccomandate da OWASP per PBKDF2-HMAC-SHA256 (circa 0,1 s per login).
 * <p>
 * Formato salvato: "pbkdf2-sha256:iterazioni:saltBase64:hashBase64". Gli hash del formato precedente
 * ("saltBase64:hashBase64", calcolati con 210.000 iterazioni) restano validi.
 */
public final class PasswordUtil {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFISSO = "pbkdf2-sha256";
    private static final String SEPARATORE = ":";
    private static final int ITERAZIONI = 600_000;
    private static final int ITERAZIONI_FORMATO_PRECEDENTE = 210_000;
    private static final int LUNGHEZZA_CHIAVE = 256;
    private static final int LUNGHEZZA_SALT = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[LUNGHEZZA_SALT];
        RANDOM.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return String.join(SEPARATORE, PREFISSO, String.valueOf(ITERAZIONI),
                encoder.encodeToString(salt), encoder.encodeToString(calcola(password, salt, ITERAZIONI)));
    }

    public static boolean verifica(String password, String hashSalvato) {
        Optional<HashLetto> letto = leggi(hashSalvato);
        if (letto.isEmpty()) {
            return false;
        }
        HashLetto h = letto.get();
        // Confronto a tempo costante: non rivela quanti byte coincidono
        return MessageDigest.isEqual(h.hash, calcola(password, h.salt, h.iterazioni));
    }

    /**
     * Vero se il testo è un hash in uno dei formati accettati (es. quelli scritti in dati-iniziali.properties).
     */
    public static boolean formatoValido(String hashSalvato) {
        return leggi(hashSalvato).isPresent();
    }

    private static Optional<HashLetto> leggi(String hashSalvato) {
        if (hashSalvato == null) {
            return Optional.empty();
        }
        String[] parti = hashSalvato.strip().split(SEPARATORE, -1);
        Base64.Decoder decoder = Base64.getDecoder();
        try {
            HashLetto letto = null;
            if (parti.length == 4 && PREFISSO.equals(parti[0])) {
                letto = new HashLetto(Integer.parseInt(parti[1]), decoder.decode(parti[2]), decoder.decode(parti[3]));
            } else if (parti.length == 2) {
                letto = new HashLetto(ITERAZIONI_FORMATO_PRECEDENTE, decoder.decode(parti[0]), decoder.decode(parti[1]));
            }
            return Optional.ofNullable(letto).filter(HashLetto::completo);
        } catch (IllegalArgumentException _) {
            // Base64 o numero di iterazioni non validi: non è un hash di questa applicazione
            return Optional.empty();
        }
    }

    private static byte[] calcola(String password, byte[] salt, int iterazioni) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterazioni, LUNGHEZZA_CHIAVE);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            // PBKDF2WithHmacSHA256 è garantito da ogni JDK: se manca, l'ambiente è rotto
            throw new IllegalStateException("Algoritmo di hashing non disponibile: " + ALGORITMO, e);
        } finally {
            spec.clearPassword();
        }
    }

    /**
     * Le parti di un hash salvato.
     */
    private static final class HashLetto {
        private final int iterazioni;
        private final byte[] salt;
        private final byte[] hash;

        private HashLetto(int iterazioni, byte[] salt, byte[] hash) {
            this.iterazioni = iterazioni;
            this.salt = salt;
            this.hash = hash;
        }

        private boolean completo() {
            return iterazioni > 0 && salt.length > 0 && hash.length > 0;
        }
    }
}
