package org.example.ia;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.model.Bot;
import org.example.model.Messaggio;
import org.example.model.Mittente;
import org.example.model.Modello;
import org.example.model.Persona;
import org.example.model.RolePlay;
import org.example.model.Sesso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test della memoria del bot (CostruttoreContesto): con una chat lunga il contesto resta nella finestra
 * di token del modello e l'ultimo messaggio c'è sempre.
 * Si usa una finestra piccola (2048 token) per riempirla con pochi messaggi.
 * Si controlla anche la lettura delle regole da regole.txt (RegolePrompt) e come arrivano al modello (OllamaService).
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class CostruttoreContestoTest {

    private static final int FINESTRA = 2048;
    private static final String FRASE = "Avanziamo tra gli alberi della selva oscura e le fiere ci seguono. ";

    private Bot bot;
    private Persona persona;
    private RolePlay roleplay;
    private final CostruttoreContesto costruttore = new CostruttoreContesto(FINESTRA);

    @BeforeEach
    void preparaUnaChat() throws Exception {
        bot = new Bot(1, 1, "Virgilio", 70, Sesso.M, LocalDate.now());
        bot.setCarattere("Saggio e paziente.");
        bot.setMsgBenvenuto("Sono Virgilio, la tua guida.");
        bot.approva("Prova");
        persona = new Persona(1, 1, "Dante", 35, Sesso.M, LocalDate.now());
        roleplay = chatCon(Modello.MARGHERITA);
    }

    @Test
    void conUnaChatLungaIlContestoRestaNellaFinestraDelModello() {
        scriviMessaggi(roleplay, 80);

        ContestoIA contesto = costruttore.costruisci(roleplay);

        assertTrue(contesto.storico().size() < roleplay.getConversazione().getMessaggi().size(),
                "i messaggi più vecchi restano fuori");
        int stimati = CostruttoreContesto.stimaToken(contesto.systemPrompt()) + contesto.storico().stream()
                .mapToInt(messaggio -> CostruttoreContesto.stimaToken(messaggio.getTesto())).sum();
        assertTrue(stimati <= FINESTRA - Modello.MARGHERITA.getRispostaToken(),
                "stimati " + stimati + " token: non resta spazio per la risposta");
    }

    @Test
    void lUltimoMessaggioEntraSempreAncheSeDaSoloSforaLaFinestra() {
        scriviMessaggi(roleplay, 10);
        // Il messaggio più lungo che l'app permette di scrivere (LimiteTesto.MESSAGGIO)
        Messaggio enorme = roleplay.getConversazione().aggiungi(FRASE.repeat(50).substring(0, 3000), Mittente.UTENTE);

        List<Messaggio> storico = costruttore.costruisci(roleplay).storico();

        assertEquals(enorme, storico.getLast());
    }

    @Test
    void ogniPizzaUsaLaSuaFinestraDiContesto() {
        // 250 messaggi stanno nei 32K token di Margherita, ma non nei 16K di Bufalina
        CostruttoreContesto conLaFinestraDellaPizza = new CostruttoreContesto();
        RolePlay conBufalina = chatCon(Modello.BUFALINA);
        scriviMessaggi(roleplay, 250);
        scriviMessaggi(conBufalina, 250);

        int margherita = conLaFinestraDellaPizza.costruisci(roleplay).storico().size();
        int bufalina = conLaFinestraDellaPizza.costruisci(conBufalina).storico().size();

        assertEquals(roleplay.getConversazione().getMessaggi().size(), margherita, "Margherita ricorda tutta la chat");
        assertTrue(bufalina < margherita, "Bufalina ha una finestra più piccola e ricorda meno messaggi");
    }

    @Test
    void ilPromptHaLeSchedeDeiDuePersonaggiELeRegoleSafeForWork() {
        String systemPrompt = costruttore.costruisci(roleplay).systemPrompt();

        assertTrue(systemPrompt.startsWith("=== REGOLE ===\nStai partecipando a un gioco di ruolo testuale"));
        assertTrue(systemPrompt.contains("Modalità Safe For Work (SFW) attiva"));
        assertTrue(systemPrompt.contains("=== IL TUO PERSONAGGIO ===\nNome: Virgilio (70 anni"));
        assertTrue(systemPrompt.contains("Carattere: Saggio e paziente."));
        assertTrue(systemPrompt.contains("=== IL PERSONAGGIO DELL'UTENTE ===\nNome: Dante (35 anni"));
        assertFalse(systemPrompt.contains("Aspetto fisico:"), "i campi vuoti delle schede non arrivano al modello");
    }

    @Test
    void leRegoleSulConfineTraStoriaERealtaSonoSempreNelPrompt() {
        String systemPrompt = costruttore.costruisci(roleplay).systemPrompt();

        assertTrue(systemPrompt.contains("Non è mai ammesso ciò che serve ad agire nella realtà"));
        assertTrue(systemPrompt.contains("Telefono Amico"));
        assertTrue(systemPrompt.endsWith("veleni, droghe e armi sono sempre di fantasia."));
    }

    @Test
    void ogniPizzaRiceveLeRegoleComeMessaggioDiSistema() {
        for (Modello pizza : Modello.values()) {
            ContestoIA contesto = costruttore.costruisci(chatCon(pizza));

            JsonObject corpo = JsonParser.parseString(OllamaService.corpoRichiesta(pizza, contesto)).getAsJsonObject();
            JsonArray messaggi = corpo.getAsJsonArray("messages");

            assertEquals(pizza.getIdOllama(), corpo.get("model").getAsString());
            assertFalse(corpo.get("think").getAsBoolean(), "niente ragionamento nascosto");
            JsonObject regole = messaggi.get(0).getAsJsonObject();
            assertEquals("system", regole.get("role").getAsString(), pizza.getNome());
            assertEquals(contesto.systemPrompt(), regole.get("content").getAsString());
            assertEquals("assistant", messaggi.get(1).getAsJsonObject().get("role").getAsString(), "il benvenuto del bot");
        }
    }

    @Test
    void leRegoleSiLeggonoAParagrafiEDevonoAvereTutteLeSezioni() {
        String regole = """
                ## Roleplay
                # un commento, che non arriva al modello
                Prima regola,
                scritta su due righe.

                Seconda regola per {{bot}}.
                ## SFW
                Regole SFW.
                ## Promemoria
                Rispondi come {{bot}}, mai come {{char}}.
                """;

        RegolePrompt lette = RegolePrompt.daTesto(regole);

        assertEquals("Prima regola, scritta su due righe.\nSeconda regola per Virgilio.\nRegole SFW.",
                lette.regole("Virgilio", "Dante"));
        assertEquals("Rispondi come Virgilio, mai come Dante.", lette.promemoria("Virgilio", "Dante"));
        String senzaPromemoria = regole.substring(0, regole.indexOf("## Promemoria"));
        assertThrows(IllegalStateException.class, () -> RegolePrompt.daTesto(senzaPromemoria));
        String segnapostoSbagliato = regole.replace("{{char}}", "{{Char}}");
        assertThrows(IllegalStateException.class, () -> RegolePrompt.daTesto(segnapostoSbagliato));
    }

    private RolePlay chatCon(Modello pizza) {
        return RolePlay.avvia(1, 1, bot, persona, pizza);
    }

    private static void scriviMessaggi(RolePlay chat, int quanti) {
        for (int i = 0; i < quanti; i++) {
            chat.getConversazione().aggiungi(i + ") " + FRASE.repeat(4), i % 2 == 0 ? Mittente.UTENTE : Mittente.BOT);
        }
    }
}
