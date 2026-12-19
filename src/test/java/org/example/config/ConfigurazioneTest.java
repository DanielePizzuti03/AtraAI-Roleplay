package org.example.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test dell'indirizzo di Ollama scelto all'avvio (--ollama=indirizzo): si accettano le stesse forme di
 * OLLAMA_HOST, così l'app può usare l'Ollama di un altro computer (rete di casa, Tailscale, tunnel).
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class ConfigurazioneTest {

    @AfterEach
    void tornaAllaDemo() {
        Configurazione.inizializza(List.of("--ollama=localhost"));
    }

    @Test
    void senzaProtocolloNePortaSiUsanoHttpELaPortaDiOllama() {
        assertEquals(URI.create("http://192.168.1.20:11434"), Configurazione.indirizzoOllama("192.168.1.20"));
        assertEquals(URI.create("http://100.64.0.5:8080"), Configurazione.indirizzoOllama(" 100.64.0.5:8080 "));
    }

    @Test
    void lIndirizzoHttpsDiUnTunnelResta() {
        assertEquals(URI.create("https://prova.trycloudflare.com"),
                Configurazione.indirizzoOllama("https://prova.trycloudflare.com/"));
    }

    @Test
    void zeroZeroZeroZeroVuolDireQuestoComputer() {
        assertEquals(URI.create("http://localhost:11434"), Configurazione.indirizzoOllama("0.0.0.0"));
        assertEquals(URI.create("http://localhost:11434"), Configurazione.indirizzoOllama(":11434"));
    }

    @Test
    void lArgomentoDiAvvioSceglieIlComputerConOllama() {
        Configurazione.inizializza(List.of("--full", "--ollama=100.64.0.5"));

        assertEquals(URI.create("http://100.64.0.5:11434"), Configurazione.getIndirizzoOllama());
    }

    @Test
    void unIndirizzoSbagliatoVieneRifiutato() {
        assertThrows(IllegalArgumentException.class, () -> Configurazione.indirizzoOllama("non è un indirizzo"));
    }
}
