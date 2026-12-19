package org.example.applicativo;

import org.example.bean.BotBean;
import org.example.bean.RegistrazioneBean;
import org.example.dao.BotDAO;
import org.example.dao.UserDAO;
import org.example.exception.DatiNonValidiException;
import org.example.dao.memoria.MemoriaDAOFactory;
import org.example.model.Amm;
import org.example.model.Bot;
import org.example.model.Notifica;
import org.example.model.Sesso;
import org.example.model.StatoBot;
import org.example.model.TipoNotifica;
import org.example.util.PasswordUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test del salvataggio dei bot (GestioneBotController) sui DAO in memoria: un bot nuovo o modificato torna
 * "In Attesa" e gli amministratori ricevono una notifica (FR-3); senza le dichiarazioni non si salva niente.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class GestioneBotControllerTest {

    private MemoriaDAOFactory factory;
    private GestioneBotController gestione;
    private int idAmministratore;
    private int idUtente;

    @BeforeEach
    void preparaUtenteEAmministratore() throws Exception {
        factory = new MemoriaDAOFactory();
        UserDAO userDAO = factory.getUserDAO();
        Amm amministratore = new Amm(userDAO.nuovoId(), "admin", PasswordUtil.hash("AdminProva1"),
                "admin@esempio.it", LocalDate.now());
        userDAO.salva(amministratore);
        idAmministratore = amministratore.getId();

        new AutenticazioneController(factory).registra(registrazione());
        idUtente = Sessione.getInstance().getUtente().getId();
        gestione = new GestioneBotController(factory);
    }

    @AfterEach
    void chiudiLaSessione() {
        Sessione.getInstance().chiudi();
    }

    @Test
    void unBotNuovoVaInAttesaEGliAmministratoriVengonoAvvisati() throws Exception {
        BotBean salvato = gestione.salvaBot(nuovoBot());

        assertEquals(StatoBot.IN_ATTESA, salvato.getStato());
        assertTrue(gestione.elencaBotUtilizzabili().isEmpty(), "in chat si usano solo i bot approvati");
        List<Notifica> notifiche = notificheAmministratore();
        assertEquals(1, notifiche.size());
        Notifica notifica = notifiche.getFirst();
        assertEquals(TipoNotifica.BOT_DA_REVISIONARE, notifica.getTipo());
        assertEquals(salvato.getId(), notifica.getIdBot());
        assertTrue(notifica.getTesto().contains("dante_alighieri") && notifica.getTesto().contains("Virgilio"),
                notifica.getTesto());
    }

    @Test
    void modificareUnBotApprovatoLoRimetteInAttesa() throws Exception {
        int id = salvaBot(StatoBot.APPROVATO, "");
        assertEquals(1, gestione.elencaBotUtilizzabili().size());

        BotBean modifica = gestione.caricaBot(id);
        modifica.setCarattere("Saggio, ma ora anche severo.");
        modifica.setDichiarazioniAccettate(true);
        BotBean salvato = gestione.salvaBot(modifica);

        assertEquals(id, salvato.getId(), "la modifica non crea un bot nuovo");
        assertEquals(StatoBot.IN_ATTESA, salvato.getStato(), "le modifiche vanno riviste dall'amministratore");
        assertTrue(gestione.elencaBotUtilizzabili().isEmpty());
        assertEquals(1, notificheAmministratore().size());
    }

    @Test
    void senzaLeDichiarazioniIlBotNonVieneSalvato() throws Exception {
        BotBean senzaDichiarazioni = nuovoBot();
        senzaDichiarazioni.setDichiarazioniAccettate(false);

        assertThrows(DatiNonValidiException.class, () -> gestione.salvaBot(senzaDichiarazioni));
        assertTrue(gestione.elencaBot().isEmpty());
        assertFalse(notificheAmministratore().stream().anyMatch(notifica -> notifica.getIdDestinatario() == idAmministratore));
    }

    private static BotBean nuovoBot() throws Exception {
        BotBean bot = new BotBean();
        bot.setNome("Virgilio");
        bot.setEta("70");
        bot.setSesso("M");
        bot.setCarattere("Saggio e paziente.");
        bot.setMsgBenvenuto("Sono Virgilio, la tua guida.");
        bot.setDichiarazioniAccettate(true);
        return bot;
    }

    private int salvaBot(StatoBot stato, String motivazione) throws Exception {
        BotDAO botDAO = factory.getBotDAO();
        Bot bot = new Bot(botDAO.nuovoId(), idUtente, "Virgilio", 70, Sesso.M, LocalDate.now());
        bot.ripristinaModerazione(stato, motivazione);
        botDAO.salva(bot);
        return bot.getId();
    }

    private List<Notifica> notificheAmministratore() throws Exception {
        return factory.getNotificaDAO().trovaPerDestinatario(idAmministratore);
    }

    private static RegistrazioneBean registrazione() {
        RegistrazioneBean dati = new RegistrazioneBean();
        dati.setUsername("dante_alighieri");
        dati.setEmail("dante@esempio.it");
        dati.setPassword("Beatrice1300");
        dati.setConfermaPassword("Beatrice1300");
        dati.setMaggiorenne(true);
        dati.setTosAccettati(true);
        return dati;
    }
}
