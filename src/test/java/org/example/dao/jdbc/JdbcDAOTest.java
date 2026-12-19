package org.example.dao.jdbc;

import org.example.dao.DAOFactory;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Amm;
import org.example.model.Bot;
import org.example.model.Messaggio;
import org.example.model.Mittente;
import org.example.model.Modello;
import org.example.model.Persona;
import org.example.model.RolePlay;
import org.example.model.Sesso;
import org.example.model.StatoBot;
import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test dei DAO su SQLite, con un vero database in una cartella temporanea: i dati si rileggono con una factory nuova,
 * come dopo aver riavviato l'applicazione, e un testo con comandi SQL resta un semplice testo.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class JdbcDAOTest {
    private static final LocalDate OGGI = LocalDate.of(2026, 11, 5);
    private static final String HASH = "hash-di-prova";
    private static final int ID_PROPRIETARIO = 1;

    @TempDir
    Path cartella;

    private DAOFactory factory;

    @BeforeEach
    void apriDatabase() {
        factory = new JdbcDAOFactory(cartella);
    }

    @Test
    void unBotSiRileggeUgualeDopoIlRiavvio() throws Exception {
        Bot bot = salvaBot();
        bot.setMsgBenvenuto("Sono l'ombra di un poeta: è così.");
        bot.rifiuta("Scenario incompleto.");
        factory.getBotDAO().salva(bot);

        Bot letto = dopoIlRiavvio().getBotDAO().trova(bot.getId()).orElseThrow();

        assertEquals("Virgilio", letto.getNome());
        assertEquals(50, letto.getEta());
        assertEquals(Sesso.M, letto.getSesso());
        assertEquals("Sono l'ombra di un poeta: è così.", letto.getMsgBenvenuto());
        assertEquals(StatoBot.RIFIUTATO, letto.getStato());
        assertEquals("Scenario incompleto.", letto.getMotivazione());
    }

    @Test
    void unTestoConComandiSqlRestaUnSempliceTesto() throws Exception {
        String comandi = "'; DROP TABLE bot; --";
        Bot bot = salvaBot();
        bot.setIntroduzione(comandi);
        factory.getBotDAO().salva(bot);

        DAOFactory riaperta = dopoIlRiavvio();

        assertEquals(comandi, riaperta.getBotDAO().trova(bot.getId()).orElseThrow().getIntroduzione());
        assertEquals(1, riaperta.getBotDAO().trovaPerProprietario(ID_PROPRIETARIO).size(), "la tabella deve esistere ancora");
        factory.getUserDAO().salva(new User(1, "dante", HASH, "dante@esempio.it", OGGI));
        assertTrue(riaperta.getUserDAO().trovaPerUsername("' OR '1'='1").isEmpty(), "il testo non deve diventare una condizione");
    }

    @Test
    void lUsernameNonDistingueLeMaiuscoleEIlRuoloResta() throws Exception {
        factory.getUserDAO().salva(new Amm(1, "admin", HASH, "admin@esempio.it", OGGI));
        factory.getUserDAO().salva(new User(2, "dante", HASH, "dante@esempio.it", OGGI));

        DAOFactory riaperta = dopoIlRiavvio();

        assertTrue(riaperta.getUserDAO().trovaPerUsername("ADMIN").orElseThrow().isAmministratore());
        assertFalse(riaperta.getUserDAO().trovaPerUsername("Dante").orElseThrow().isAmministratore());
        assertEquals(1, riaperta.getUserDAO().trovaAmministratori().size());
    }

    @Test
    void unaChatSiRileggeConTuttiIMessaggi() throws Exception {
        String testo = "Prima riga\nseconda riga con l'apostrofo e la è";
        RolePlay chat = nuovaChat();
        chat.getConversazione().aggiungi(testo, Mittente.UTENTE);
        factory.getRolePlayDAO().salva(chat);

        RolePlay letta = dopoIlRiavvio().getRolePlayDAO().trova(chat.getId()).orElseThrow();

        assertEquals(chat.getConversazione().getMessaggi().stream().map(Messaggio::getTesto).toList(),
                letta.getConversazione().getMessaggi().stream().map(Messaggio::getTesto).toList());
        assertTrue(letta.getConversazione().getMessaggi().getFirst().isDelBot(), "il benvenuto è del bot");
        assertFalse(letta.getConversazione().getMessaggi().getLast().isDelBot());
        assertEquals(Modello.MARGHERITA, letta.getModello());
    }

    @Test
    void unaChatConUnaPizzaSconosciutaVieneSegnalataComeDatoCorrotto() throws Exception {
        RolePlay chat = nuovaChat();
        factory.getRolePlayDAO().salva(chat);
        try (Connection connessione = DriverManager.getConnection("jdbc:sqlite:" + cartella.resolve("atraai.db"));
             Statement istruzione = connessione.createStatement()) {
            assertEquals(1, istruzione.executeUpdate("UPDATE roleplay SET modello = 'NDUJA'"));
        }

        DAOFactory riaperta = dopoIlRiavvio();

        assertThrows(PersistenzaException.class, () -> riaperta.getRolePlayDAO().trova(chat.getId()));
    }

    @Test
    void eliminareUnaChatCancellaAncheISuoiMessaggi() throws Exception {
        RolePlay chat = nuovaChat();
        chat.getConversazione().aggiungi("Non deve restare.", Mittente.UTENTE);
        factory.getRolePlayDAO().salva(chat);

        factory.getRolePlayDAO().elimina(chat.getId());
        assertTrue(factory.getRolePlayDAO().trova(chat.getId()).isEmpty());

        // Il numero si riusa: una chat nuova con lo stesso id non deve ereditare i vecchi messaggi
        RolePlay nuova = RolePlay.avvia(factory.getRolePlayDAO().nuovoId(), ID_PROPRIETARIO, chat.getBot(), chat.getPersona(), Modello.MARGHERITA);
        factory.getRolePlayDAO().salva(nuova);
        assertEquals(chat.getId(), nuova.getId());
        assertEquals(1, factory.getRolePlayDAO().trova(nuova.getId()).orElseThrow().getConversazione().getMessaggi().size());
    }

    private DAOFactory dopoIlRiavvio() {
        return new JdbcDAOFactory(cartella);
    }

    private Bot salvaBot() throws DatiNonValidiException, PersistenzaException {
        Bot bot = new Bot(factory.getBotDAO().nuovoId(), ID_PROPRIETARIO, "Virgilio", 50, Sesso.M, OGGI);
        bot.setMsgBenvenuto("Sono Virgilio, la tua guida.");
        factory.getBotDAO().salva(bot);
        return bot;
    }

    private RolePlay nuovaChat() throws DatiNonValidiException, PersistenzaException {
        Persona persona = new Persona(factory.getPersonaDAO().nuovoId(), ID_PROPRIETARIO, "Dante", 35, Sesso.M, OGGI);
        factory.getPersonaDAO().salva(persona);
        // Una chat si può avviare solo con un bot approvato
        Bot bot = salvaBot();
        bot.approva("");
        factory.getBotDAO().salva(bot);
        return RolePlay.avvia(factory.getRolePlayDAO().nuovoId(), ID_PROPRIETARIO, bot, persona, Modello.MARGHERITA);
    }
}
