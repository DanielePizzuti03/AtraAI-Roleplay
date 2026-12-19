package org.example.applicativo;

import org.example.bean.BotBean;
import org.example.config.Configurazione;
import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.NotificaDAO;
import org.example.dao.UserDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Bot;
import org.example.model.Notifica;
import org.example.model.StatoBot;
import org.example.model.TipoNotifica;
import org.example.model.User;
import org.example.util.Orologio;

import java.util.ArrayList;
import java.util.List;

/**
 * Caso d'uso dell'amministratore (US-3): approvare o rifiutare i bot in attesa,
 * avvisando il proprietario con la motivazione.
 */
public class ModerazioneBotController {
    private final BotDAO botDAO;
    private final UserDAO userDAO;
    private final NotificaDAO notificaDAO;

    public ModerazioneBotController() {
        this(Configurazione.getDAOFactory());
    }

    public ModerazioneBotController(DAOFactory factory) {
        this.botDAO = factory.getBotDAO();
        this.userDAO = factory.getUserDAO();
        this.notificaDAO = factory.getNotificaDAO();
    }

    public List<BotBean> botInAttesa() throws PersistenzaException {
        verificaAmministratore();
        List<BotBean> risultato = new ArrayList<>();
        for (Bot bot : botDAO.trovaPerStato(StatoBot.IN_ATTESA)) {
            BotBean bean = Conversioni.daBot(bot);
            bean.setProprietario(userDAO.trova(bot.getIdProprietario()).map(User::getUsername).orElse("?"));
            risultato.add(bean);
        }
        return risultato;
    }

    public void approva(int idBot, String motivazione) throws DatiNonValidiException, PersistenzaException {
        verificaAmministratore();
        Bot bot = trovaInAttesa(idBot);
        bot.approva(motivazione);
        botDAO.salva(bot);
        avvisaProprietario(bot, TipoNotifica.BOT_APPROVATO, "è stato APPROVATO ed è pronto per il roleplay");
    }

    public void rifiuta(int idBot, String motivazione) throws DatiNonValidiException, PersistenzaException {
        verificaAmministratore();
        Bot bot = trovaInAttesa(idBot);
        bot.rifiuta(motivazione);
        botDAO.salva(bot);
        avvisaProprietario(bot, TipoNotifica.BOT_RIFIUTATO, "è stato RIFIUTATO");
    }

    private Bot trovaInAttesa(int idBot) throws DatiNonValidiException, PersistenzaException {
        Bot bot = botDAO.trova(idBot)
                .orElseThrow(() -> new DatiNonValidiException("Il bot è stato eliminato dal proprietario."));
        if (bot.getStato() != StatoBot.IN_ATTESA) {
            throw new DatiNonValidiException("Il bot '" + bot.getNome() + "' è già stato moderato.");
        }
        return bot;
    }

    private void avvisaProprietario(Bot bot, TipoNotifica tipo, String esito) throws PersistenzaException {
        String testo = "Il tuo bot '" + bot.getNome() + "' " + esito
                + (bot.getMotivazione().isEmpty() ? "." : ": " + bot.getMotivazione());
        notificaDAO.salva(new Notifica(notificaDAO.nuovoId(), bot.getIdProprietario(), bot.getId(),
                tipo, testo, Orologio.adesso()));
    }

    private static void verificaAmministratore() {
        if (!Sessione.getInstance().getUtente().isAmministratore()) {
            throw new IllegalStateException("Solo un amministratore può moderare i bot.");
        }
    }
}
