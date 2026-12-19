package org.example.cli;

import org.example.applicativo.AutenticazioneController;
import org.example.applicativo.Sessione;
import org.example.bean.RegistrazioneBean;
import org.example.config.Configurazione;
import org.example.dao.DAOFactory;
import org.example.model.Amm;
import org.example.model.Bot;
import org.example.model.Messaggio;
import org.example.model.Persona;
import org.example.model.Sesso;
import org.example.model.StatoBot;
import org.example.model.User;
import org.example.util.PasswordUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test dell'interfaccia a riga di comando sulla versione demo: si scrivono le righe che digiterebbe l'utente e si
 * controllano i dati salvati. Ollama non è raggiungibile, così il modello non risponde mai.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class CliTest {
    private static final String PAROLA_CHIAVE = "Beatrice1300";
    private static final String[] REGISTRAZIONE = {"2", "dante", "dante@esempio.it", PAROLA_CHIAVE, PAROLA_CHIAVE, "s", "s"};

    private final StringWriter schermo = new StringWriter();
    private DAOFactory factory;

    @BeforeEach
    void preparaLaDemo() {
        Configurazione.inizializza(List.of("--ollama=localhost:1"));
        factory = Configurazione.getDAOFactory();
    }

    @AfterEach
    void ripulisci() {
        Sessione sessione = Sessione.getInstance();
        if (sessione.isAperta()) {
            new AutenticazioneController(factory).logout();
        }
        Configurazione.inizializza(List.of("--ollama=localhost"));
    }

    @Test
    void chiSiRegistraPuoCreareUnIdentitaEUnDatoSbagliatoSiRichiede() throws Exception {
        usa(REGISTRAZIONE, righe("3", "1", "Dante", "abc", "35", "M", "", "", "Riflessivo", "", "", "", "s",
                "0", "0", "s", "0"));

        User utente = factory.getUserDAO().trovaPerUsername("dante").orElseThrow();
        List<Persona> identita = factory.getPersonaDAO().trovaPerProprietario(utente.getId());
        assertEquals(1, identita.size());
        assertEquals("Dante", identita.getFirst().getNome());
        assertEquals(35, identita.getFirst().getEta());
        assertTrue(schermo.toString().contains("L'età deve essere un numero intero."));
        assertFalse(Sessione.getInstance().isAperta(), "uscendo dall'account la sessione si chiude");
    }

    @Test
    void unBotCreatoDallaCliPassaDallaModerazione() throws Exception {
        Amm amministratore = new Amm(factory.getUserDAO().nuovoId(), "admin", PasswordUtil.hash(PAROLA_CHIAVE),
                "admin@esempio.it", LocalDate.now());
        factory.getUserDAO().salva(amministratore);

        usa(REGISTRAZIONE, righe("2", "1", "Virgilio", "50", "M", "", "", "Saggio", "", "Benvenuto.", "", "s", "s", "", "s",
                        "0", "0", "s"),
                righe("1", "admin", PAROLA_CHIAVE, "6", "1", "1", "", "0", "0", "s", "0"));

        User utente = factory.getUserDAO().trovaPerUsername("dante").orElseThrow();
        assertEquals(StatoBot.APPROVATO, factory.getBotDAO().trovaPerProprietario(utente.getId()).getFirst().getStato());
        assertEquals(1, factory.getNotificaDAO().trovaPerDestinatario(utente.getId()).size(), "il proprietario è avvisato");
    }

    @Test
    void seIlModelloNonRispondeIlMessaggioRestaNellaChat() throws Exception {
        int idUtente = utenteConBotEIdentita();

        usa(righe("1", "dante", PAROLA_CHIAVE, "1", "1", "1", "1", "1", "s"),
                righe("Dove siamo?", "/rigenera", "/rinvia", "/elimina 9", "/sconosciuto", "/esci"),
                righe("0", "0", "s", "0"));

        List<Messaggio> messaggi = factory.getRolePlayDAO().trovaPerProprietario(idUtente).getFirst()
                .getConversazione().getMessaggi();
        assertEquals(List.of("Benvenuto.", "Dove siamo?"), messaggi.stream().map(Messaggio::getTesto).toList());
        String scritto = schermo.toString();
        assertTrue(scritto.contains("Indica il numero di un messaggio"));
        assertTrue(scritto.contains("Comando sconosciuto"));
        assertTrue(scritto.contains("L'ultimo messaggio non è del bot"));
    }

    @Test
    void unMessaggioSiEliminaSoloDopoLaConferma() throws Exception {
        int idUtente = utenteConBotEIdentita();

        usa(righe("1", "dante", PAROLA_CHIAVE, "1", "1", "1", "1", "1", "s"),
                righe("Dove siamo?", "/elimina 2", "n", "/elimina 1", "s", "/esci"),
                righe("0", "0", "s", "0"));

        List<Messaggio> messaggi = factory.getRolePlayDAO().trovaPerProprietario(idUtente).getFirst()
                .getConversazione().getMessaggi();
        assertEquals(List.of("Dove siamo?"), messaggi.stream().map(Messaggio::getTesto).toList(),
                "rifiutando la conferma il messaggio resta, accettandola sparisce");
    }

    @Test
    void seLIngressoSiChiudeLApplicazioneTerminaSenzaErrori() {
        MainCli.avvia(new Terminale(new StringReader("3\n"), schermo), List.of("--ollama=localhost:1"));

        assertTrue(schermo.toString().contains("Informazioni"));
    }

    private int utenteConBotEIdentita() throws Exception {
        RegistrazioneBean dati = new RegistrazioneBean();
        dati.setUsername("dante");
        dati.setEmail("dante@esempio.it");
        dati.setPassword(PAROLA_CHIAVE);
        dati.setConfermaPassword(PAROLA_CHIAVE);
        dati.setMaggiorenne(true);
        dati.setTosAccettati(true);
        AutenticazioneController autenticazione = new AutenticazioneController(factory);
        int idUtente = autenticazione.registra(dati).id();
        autenticazione.logout();

        Bot bot = new Bot(factory.getBotDAO().nuovoId(), idUtente, "Virgilio", 50, Sesso.M, LocalDate.now());
        bot.setMsgBenvenuto("Benvenuto.");
        bot.approva("");
        factory.getBotDAO().salva(bot);
        factory.getPersonaDAO().salva(
                new Persona(factory.getPersonaDAO().nuovoId(), idUtente, "Dante", 35, Sesso.M, LocalDate.now()));
        return idUtente;
    }

    private void usa(String[]... blocchi) {
        StringBuilder digitato = new StringBuilder();
        for (String[] blocco : blocchi) {
            digitato.append(String.join("\n", blocco)).append('\n');
        }
        new AccessoCli(new Terminale(new StringReader(digitato.toString()), schermo)).apri();
    }

    private static String[] righe(String... righe) {
        return righe;
    }
}
