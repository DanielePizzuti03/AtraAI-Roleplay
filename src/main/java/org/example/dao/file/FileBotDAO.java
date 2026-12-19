package org.example.dao.file;

import org.example.dao.BotDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Bot;
import org.example.model.StatoBot;

import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public class FileBotDAO extends FileDAO<Bot> implements BotDAO {
    private static final String SCENARIO = "scenario";
    private static final String INFO_SEC = "infoSec";
    private static final String MSG_BENVENUTO = "msgBenvenuto";
    private static final String STATO = "stato";
    private static final String MOTIVAZIONE = "motivazione";

    public FileBotDAO(Path cartella) {
        super(cartella, "bot", Bot::getId);
    }

    @Override
    public List<Bot> trovaPerProprietario(int idProprietario) throws PersistenzaException {
        return filtra(b -> b.getIdProprietario() == idProprietario);
    }

    @Override
    public List<Bot> trovaPerStato(StatoBot stato) throws PersistenzaException {
        return filtra(b -> b.getStato() == stato);
    }

    @Override
    protected Properties converti(Bot bot) {
        Properties dati = ProprietaEntita.scrivi(bot);
        dati.setProperty(SCENARIO, bot.getScenario());
        dati.setProperty(INFO_SEC, bot.getInfoSec());
        dati.setProperty(MSG_BENVENUTO, bot.getMsgBenvenuto());
        dati.setProperty(STATO, bot.getStato().name());
        dati.setProperty(MOTIVAZIONE, bot.getMotivazione());
        return dati;
    }

    @Override
    protected Bot ricostruisci(Properties dati) throws DatiNonValidiException {
        Bot bot = new Bot(
                ProprietaEntita.leggiId(dati),
                ProprietaEntita.leggiProprietario(dati),
                ProprietaEntita.leggiNome(dati),
                ProprietaEntita.leggiEta(dati),
                ProprietaEntita.leggiSesso(dati),
                ProprietaEntita.leggiDataCreazione(dati));
        ProprietaEntita.leggi(dati, bot);
        bot.setScenario(dati.getProperty(SCENARIO, ""));
        bot.setInfoSec(dati.getProperty(INFO_SEC, ""));
        bot.setMsgBenvenuto(dati.getProperty(MSG_BENVENUTO, ""));
        bot.ripristinaModerazione(StatoBot.valueOf(valore(dati, STATO)), dati.getProperty(MOTIVAZIONE, ""));
        return bot;
    }
}
