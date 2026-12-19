package org.example.model;

import org.example.exception.DatiNonValidiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test dei limiti sui testi che finiscono nel contesto del modello (LimiteTesto):
 * lunghezza massima ed emoji vietate.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class LimiteTestoTest {

    @Test
    void unMessaggioLungoQuantoIlLimiteVieneAccettato() {
        String testo = "a".repeat(LimiteTesto.MESSAGGIO.getMassimo());
        assertDoesNotThrow(() -> LimiteTesto.MESSAGGIO.verifica(testo));
    }

    @Test
    void unMessaggioOltreIlLimiteVieneRifiutatoDicendoQualeCampoCorreggere() {
        String testo = "a".repeat(LimiteTesto.MESSAGGIO.getMassimo() + 1);
        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> LimiteTesto.MESSAGGIO.verifica(testo));
        assertTrue(errore.getMessage().contains("Messaggio"));
        assertTrue(errore.getMessage().contains(String.valueOf(LimiteTesto.MESSAGGIO.getMassimo())));
    }

    @Test
    void leEmojiVengonoRifiutate() {
        assertThrows(DatiNonValidiException.class, () -> LimiteTesto.MESSAGGIO.verifica("Ciao! 😀 *sorride*"));
        assertThrows(DatiNonValidiException.class, () -> LimiteTesto.CARATTERE.verifica("🔥 fa caldo"));
    }

    @Test
    void accentiPunteggiaturaESimboliComuniSonoAmmessi() {
        assertDoesNotThrow(() -> LimiteTesto.CARATTERE.verifica("«Perché?» disse — sì, è così… 20°, © Dante"));
    }

    @Test
    void unCampoNonCompilatoNonVieneControllato() {
        assertDoesNotThrow(() -> LimiteTesto.SCENARIO.verifica(null));
    }
}
