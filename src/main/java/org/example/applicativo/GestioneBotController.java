package org.example.applicativo;

import org.example.bean.BotBean;
import org.example.config.Configurazione;
import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.NotificaDAO;
import org.example.dao.RolePlayDAO;
import org.example.dao.UserDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Bot;
import org.example.model.Notifica;
import org.example.model.RolePlay;
import org.example.model.TipoNotifica;
import org.example.model.User;
import org.example.util.Orologio;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Casi d'uso della libreria bot: elenco, creazione/modifica con invio all'amministratore
 * ed eliminazione. I bot sono privati: si lavora solo sui propri.
 */
public class GestioneBotController {
    // In ordine di creazione
    private static final Comparator<Bot> ORDINE_LIBRERIA = Comparator.comparingInt(Bot::getId);

    private final BotDAO botDAO;
    private final UserDAO userDAO;
    private final NotificaDAO notificaDAO;
    private final RolePlayDAO rolePlayDAO;

    public GestioneBotController() {
        this(Configurazione.getDAOFactory());
    }

    public GestioneBotController(DAOFactory factory) {
        this.botDAO = factory.getBotDAO();
        this.userDAO = factory.getUserDAO();
        this.notificaDAO = factory.getNotificaDAO();
        this.rolePlayDAO = factory.getRolePlayDAO();
    }

    /**
     * I bot dell'utente, in ordine di creazione.
     */
    public List<BotBean> elencaBot() throws PersistenzaException {
        return botDAO.trovaPerProprietario(utente().getId()).stream()
                .sorted(ORDINE_LIBRERIA)
                .map(Conversioni::daBot)
                .toList();
    }

    /**
     * Solo i bot approvati dall'amministratore possono essere usati in un roleplay.
     */
    public List<BotBean> elencaBotUtilizzabili() throws PersistenzaException {
        return botDAO.trovaPerProprietario(utente().getId()).stream()
                .filter(Bot::isUtilizzabile)
                .sorted(ORDINE_LIBRERIA)
                .map(Conversioni::daBot)
                .toList();
    }

    public BotBean caricaBot(int idBot) throws DatiNonValidiException, PersistenzaException {
        return Conversioni.daBot(trovaBotDelUtente(idBot));
    }

    /**
     * Crea un nuovo bot oppure ne aggiorna uno esistente; in entrambi i casi
     * il bot torna "In Attesa" e gli amministratori ricevono una notifica.
     */
    public BotBean salvaBot(BotBean dati) throws DatiNonValidiException, PersistenzaException {
        if (!dati.isDichiarazioniAccettate()) {
            throw new DatiNonValidiException(
                    "Devi accettare i TOS e dichiarare di non usare l'IA per scopi illegali.");
        }
        ValidatoreFoto.valida(dati.getFoto());

        Optional<Bot> salvato = dati.isNuova() ? Optional.empty() : Optional.of(trovaBotDelUtente(dati.getId()));
        int id = salvato.isPresent() ? dati.getId() : botDAO.nuovoId();
        LocalDate dataCreazione = salvato.map(Bot::getDataCreazione).orElseGet(Orologio::oggi);
        // Si costruisce sempre un oggetto nuovo: se la validazione fallisce, quello salvato resta intatto
        Bot bot = new Bot(id, utente().getId(), dati.getNome(), dati.getEta(), dati.getSesso(), dataCreazione);
        Conversioni.applicaSuBot(dati, bot);
        bot.verificaLunghezze();
        botDAO.salva(bot);
        notificaAmministratori(bot);
        return Conversioni.daBot(bot);
    }

    /**
     * Elimina il bot insieme alle chat fatte con lui, che senza bot non potrebbero più essere aperte.
     */
    public void eliminaBot(int idBot) throws DatiNonValidiException, PersistenzaException {
        Bot bot = trovaBotDelUtente(idBot);
        for (RolePlay roleplay : rolePlayDAO.trovaPerProprietario(bot.getIdProprietario())) {
            if (roleplay.getBot().getId() == bot.getId()) {
                rolePlayDAO.elimina(roleplay.getId());
            }
        }
        botDAO.elimina(bot.getId());
    }

    private Bot trovaBotDelUtente(int idBot) throws DatiNonValidiException, PersistenzaException {
        Bot bot = botDAO.trova(idBot)
                .orElseThrow(() -> new DatiNonValidiException("Il bot richiesto non esiste più."));
        if (bot.getIdProprietario() != utente().getId()) {
            throw new DatiNonValidiException("Il bot richiesto non appartiene al tuo account.");
        }
        return bot;
    }

    private void notificaAmministratori(Bot bot) throws PersistenzaException {
        String testo = "L'utente " + utente().getUsername() + " ha inviato il bot '" + bot.getNome()
                + "' per l'approvazione.";
        for (User amministratore : userDAO.trovaAmministratori()) {
            notificaDAO.salva(new Notifica(notificaDAO.nuovoId(), amministratore.getId(), bot.getId(),
                    TipoNotifica.BOT_DA_REVISIONARE, testo, Orologio.adesso()));
        }
    }

    private static User utente() {
        return Sessione.getInstance().getUtente();
    }
}
