package org.example.applicativo;

import org.example.bean.MessaggioBean;
import org.example.bean.RegistrazioneBean;
import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.NotificaDAO;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.dao.UserDAO;
import org.example.dao.file.FileDAOFactory;
import org.example.exception.ModelloNonDisponibileException;
import org.example.exception.PersistenzaException;
import org.example.ia.ServizioIA;
import org.example.model.Bot;
import org.example.model.Persona;
import org.example.model.RolePlay;
import org.example.model.Sesso;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test della chat (GestioneRoleplayController) sui DAO della versione full su file, in una cartella temporanea:
 * la chat aperta resta in memoria, quindi si legge dal DAO una volta sola e dopo si va al DAO solo per salvare.
 * Il modello IA è finto e risponde subito.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class GestioneRoleplayControllerTest {

    private static final String BENVENUTO = "Sono Virgilio, la tua guida.";
    private static final String RISPOSTA = "Seguimi nella selva.";

    @TempDir
    Path cartella;

    private FactoryContata factory;
    private RolePlayDAOContato chatDAO;
    private boolean modelloSpento;
    private final ServizioIA modelloFinto = (modello, contesto) -> {
        if (modelloSpento) {
            throw new ModelloNonDisponibileException("Ollama non risponde.");
        }
        return RISPOSTA;
    };
    private int idChat;

    @BeforeEach
    void preparaUnaChatSalvata() throws Exception {
        factory = new FactoryContata(cartella);
        chatDAO = factory.rolePlayDAO;
        new AutenticazioneController(factory).registra(registrazione());
        int idUtente = Sessione.getInstance().getUtente().getId();

        Bot bot = new Bot(factory.getBotDAO().nuovoId(), idUtente, "Virgilio", 70, Sesso.M, LocalDate.now());
        bot.setMsgBenvenuto(BENVENUTO);
        bot.approva("");
        factory.getBotDAO().salva(bot);
        Persona persona = new Persona(factory.getPersonaDAO().nuovoId(), idUtente, "Dante", 35, Sesso.M, LocalDate.now());
        factory.getPersonaDAO().salva(persona);
        idChat = new GestioneRoleplayController(factory, modelloFinto)
                .creaRoleplay(bot.getId(), persona.getId(), "MARGHERITA").id();
        chatDAO.azzeraContatori();
    }

    @AfterEach
    void chiudiLaSessione() {
        Sessione.getInstance().chiudi();
    }

    @Test
    void unoScambioDiMessaggiLeggeLaChatDalDAOUnaVoltaSola() throws Exception {
        // Come la schermata della chat: un controller per tutta la durata della schermata
        GestioneRoleplayController chat = new GestioneRoleplayController(factory, modelloFinto);

        chat.caricaRoleplay(idChat);
        chat.scriviMessaggio(idChat, "Chi sei?");
        chat.generaRisposta(idChat);
        List<MessaggioBean> messaggi = chat.elencaMessaggi(idChat);

        assertEquals(List.of(BENVENUTO, "Chi sei?", RISPOSTA), messaggi.stream().map(MessaggioBean::testo).toList());
        assertEquals(1, chatDAO.letture, "la chat va letta solo all'apertura");
        assertEquals(2, chatDAO.scritture, "un salvataggio per il messaggio dell'utente e uno per la risposta");
    }

    @Test
    void seIlSalvataggioFallisceLaChatTornaComeESalvata() throws Exception {
        GestioneRoleplayController chat = new GestioneRoleplayController(factory, modelloFinto);
        chat.caricaRoleplay(idChat);

        chatDAO.guasto = true;
        assertThrows(PersistenzaException.class, () -> chat.scriviMessaggio(idChat, "Questo non viene salvato."));
        chatDAO.guasto = false;

        // La copia in memoria aveva il messaggio non salvato: è stata scartata e la chat riletta dal DAO
        assertEquals(List.of(BENVENUTO), chat.elencaMessaggi(idChat).stream().map(MessaggioBean::testo).toList());
        assertEquals(2, chatDAO.letture);
    }

    @Test
    void seIlModelloNonRispondeLaRispostaDaRigenerareResta() throws Exception {
        GestioneRoleplayController chat = new GestioneRoleplayController(factory, modelloFinto);
        chat.scriviMessaggio(idChat, "Chi sei?");
        chat.generaRisposta(idChat);

        modelloSpento = true;
        assertThrows(ModelloNonDisponibileException.class, () -> chat.rigeneraRisposta(idChat));

        List<MessaggioBean> messaggi = chat.elencaMessaggi(idChat);
        assertEquals(RISPOSTA, messaggi.getLast().testo());
        assertEquals(3, messaggi.size());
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

    /**
     * I DAO su file, con quello delle chat sostituito da uno che conta letture e scritture.
     */
    private static final class FactoryContata extends DAOFactory {
        private final DAOFactory file;
        private final RolePlayDAOContato rolePlayDAO;

        private FactoryContata(Path cartella) {
            file = new FileDAOFactory(cartella);
            rolePlayDAO = new RolePlayDAOContato(file.getRolePlayDAO());
        }

        @Override
        public UserDAO getUserDAO() {
            return file.getUserDAO();
        }

        @Override
        public BotDAO getBotDAO() {
            return file.getBotDAO();
        }

        @Override
        public PersonaDAO getPersonaDAO() {
            return file.getPersonaDAO();
        }

        @Override
        public NotificaDAO getNotificaDAO() {
            return file.getNotificaDAO();
        }

        @Override
        public RolePlayDAO getRolePlayDAO() {
            return rolePlayDAO;
        }
    }

    /**
     * Passa tutto al DAO vero contando gli accessi; con {@code guasto} il salvataggio fallisce come con il disco pieno.
     */
    private static final class RolePlayDAOContato implements RolePlayDAO {
        private final RolePlayDAO vero;
        private int letture;
        private int scritture;
        private boolean guasto;

        private RolePlayDAOContato(RolePlayDAO vero) {
            this.vero = vero;
        }

        private void azzeraContatori() {
            letture = 0;
            scritture = 0;
        }

        @Override
        public int nuovoId() throws PersistenzaException {
            return vero.nuovoId();
        }

        @Override
        public void salva(RolePlay roleplay) throws PersistenzaException {
            if (guasto) {
                throw new PersistenzaException("Salvataggio non riuscito (simulato).");
            }
            scritture++;
            vero.salva(roleplay);
        }

        @Override
        public Optional<RolePlay> trova(int id) throws PersistenzaException {
            letture++;
            return vero.trova(id);
        }

        @Override
        public List<RolePlay> trovaPerProprietario(int idProprietario) throws PersistenzaException {
            letture++;
            return vero.trovaPerProprietario(idProprietario);
        }

        @Override
        public void elimina(int id) throws PersistenzaException {
            scritture++;
            vero.elimina(id);
        }
    }
}
