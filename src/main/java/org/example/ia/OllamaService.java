package org.example.ia;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.example.exception.ModelloNonDisponibileException;
import org.example.model.Messaggio;
import org.example.model.Modello;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Parla con Ollama (API /api/chat), senza costi per token: in esecuzione su questo computer oppure su un altro
 * raggiungibile in rete, all'indirizzo scelto all'avvio (Configurazione.getIndirizzoOllama).
 * Invia il system prompt e lo storico con i ruoli user/assistant e riceve una risposta completa.
 */
public class OllamaService implements ServizioIA {
    private static final Duration TIMEOUT_CONNESSIONE = Duration.ofSeconds(5);
    // Il primo messaggio carica il modello nella scheda video; le pizze pesanti non ci stanno
    // per intero e una parte gira sul processore, quindi una risposta può richiedere minuti
    private static final Duration TIMEOUT_RISPOSTA = Duration.ofMinutes(10);
    private static final String CONTENUTO = "content";
    private static final String COME_RIPROVARE = "riprova con Rinvia Msg o Rigenera dal menu dell'ultimo messaggio";
    private static final Logger LOGGER = Logger.getLogger(OllamaService.class.getName());
    private static final List<String> SEGNALI_MEMORIA = List.of("failed to allocate", "unable to allocate",
            "out of memory", "requires more system memory", "cudamalloc failed");

    private final URI indirizzo;
    private final HttpClient client;

    public OllamaService(URI indirizzo) {
        this.indirizzo = indirizzo;
        this.client = HttpClient.newBuilder().connectTimeout(TIMEOUT_CONNESSIONE).build();
    }

    @Override
    public String genera(Modello modello, ContestoIA contesto) throws ModelloNonDisponibileException {
        String idModello = modello.getIdOllama();
        HttpRequest richiesta = HttpRequest.newBuilder(indirizzo.resolve("/api/chat"))
                .timeout(TIMEOUT_RISPOSTA)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpoRichiesta(modello, contesto), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> risposta;
        try {
            risposta = client.send(richiesta, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpConnectTimeoutException | ConnectException e) {
            throw new ModelloNonDisponibileException("Ollama non risponde su " + indirizzo
                    + ": controlla che sia avviato (se è su un altro computer, che sia acceso e raggiungibile)"
                    + " e riprova.", e);
        } catch (HttpTimeoutException e) {
            throw new ModelloNonDisponibileException("Il modello '" + idModello
                    + "' non ha risposto entro " + TIMEOUT_RISPOSTA.toMinutes() + " minuti: " + COME_RIPROVARE + ".", e);
        } catch (IOException e) {
            throw new ModelloNonDisponibileException("Errore di comunicazione con Ollama: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ModelloNonDisponibileException("Generazione della risposta interrotta.", e);
        }
        return leggiRisposta(idModello, contesto.nomePersonaggio(), risposta);
    }

    static String corpoRichiesta(Modello modello, ContestoIA contesto) {
        JsonArray messaggi = new JsonArray();
        messaggi.add(messaggio("system", contesto.systemPrompt()));
        for (Messaggio m : contesto.storico()) {
            messaggi.add(messaggio(m.isDelBot() ? "assistant" : "user", m.getTesto()));
        }
        JsonObject corpo = new JsonObject();
        corpo.addProperty("model", modello.getIdOllama());
        corpo.addProperty("stream", false);
        // Niente ragionamento nascosto: Margherita e Bufalina (Gemma 4) altrimenti spendono i token della
        // risposta in un "thinking" che l'utente non vede, e la risposta visibile resta tagliata.
        corpo.addProperty("think", false);
        corpo.add("messages", messaggi);
        return corpo.toString();
    }

    private static JsonObject messaggio(String ruolo, String testo) {
        JsonObject messaggio = new JsonObject();
        messaggio.addProperty("role", ruolo);
        messaggio.addProperty(CONTENUTO, testo);
        return messaggio;
    }

    /**
     * Gli errori con cui Ollama (e llama.cpp sotto di lui) segnala che RAM o memoria video non bastano.
     */
    private static boolean memoriaInsufficiente(String dettaglio) {
        String testo = dettaglio.toLowerCase(Locale.ROOT);
        return SEGNALI_MEMORIA.stream().anyMatch(testo::contains);
    }

    private static String leggiRisposta(String idModello, String nomePersonaggio, HttpResponse<String> risposta)
            throws ModelloNonDisponibileException {
        if (risposta.statusCode() == 404) {
            throw new ModelloNonDisponibileException("Il modello '" + idModello + "' non è installato in Ollama. "
                    + "Crealo sul computer dove gira Ollama, dalla cartella del progetto, con: "
                    + "ollama create " + idModello
                    + " -f ollama/" + idModello + ".Modelfile");
        }
        if (risposta.statusCode() != 200) {
            // Il dettaglio tecnico di Ollama finisce nel log; all'utente arriva un messaggio che sa leggere
            LOGGER.log(Level.WARNING, () -> "Ollama ha risposto " + risposta.statusCode() + " per '" + idModello
                    + "': " + risposta.body());
            if (memoriaInsufficiente(risposta.body())) {
                throw new ModelloNonDisponibileException("Non c'è abbastanza memoria libera per caricare il modello '"
                        + idModello + "' in questo momento.\n\nChiudi i programmi che ne usano molta (browser, IntelliJ…)"
                        + " e " + COME_RIPROVARE + ", oppure apri una nuova chat con"
                        + " Margherita, il modello più leggero.");
            }
            if (risposta.body().contains("exceeds the available context size")) {
                throw new ModelloNonDisponibileException("La chat è troppo lunga per il modello '" + idModello
                        + "': elimina l'ultimo messaggio dal suo menu e scrivine uno più corto.");
            }
            throw new ModelloNonDisponibileException("Ollama non è riuscito a rispondere (errore "
                    + risposta.statusCode() + "): riprova tra poco. Il dettaglio tecnico è nel log dell'applicazione.");
        }
        String testo;
        try {
            JsonElement radice = JsonParser.parseString(risposta.body());
            JsonObject messaggio = radice.getAsJsonObject().getAsJsonObject("message");
            JsonElement contenuto = messaggio == null ? null : messaggio.get(CONTENUTO);
            if (contenuto == null) {
                throw new ModelloNonDisponibileException("La risposta di Ollama non contiene il testo del bot.");
            }
            testo = PuliziaRisposta.ripulisci(contenuto.getAsString(), nomePersonaggio);
        } catch (JsonParseException | IllegalStateException | ClassCastException e) {
            throw new ModelloNonDisponibileException("La risposta di Ollama non è valida.", e);
        }
        if (testo.isEmpty()) {
            throw new ModelloNonDisponibileException("Il modello ha restituito una risposta vuota: "
                    + COME_RIPROVARE + ".");
        }
        return testo;
    }
}
