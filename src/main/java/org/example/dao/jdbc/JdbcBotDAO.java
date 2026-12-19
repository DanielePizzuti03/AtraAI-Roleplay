package org.example.dao.jdbc;

import org.example.dao.BotDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Bot;
import org.example.model.Sesso;
import org.example.model.StatoBot;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class JdbcBotDAO extends JdbcCrudDAO<Bot> implements BotDAO {
    private static final String SQL_SELEZIONA =
            "SELECT id, id_proprietario, nome, eta, sesso, aspetto_fisico, carattere, foto, introduzione, "
                    + "data_creazione, scenario, info_sec, msg_benvenuto, stato, motivazione FROM bot";
    private static final String SQL_PER_PROPRIETARIO = SQL_SELEZIONA + " WHERE id_proprietario = ? ORDER BY id";
    private static final String SQL_PER_STATO = SQL_SELEZIONA + " WHERE stato = ? ORDER BY id";
    private static final String SQL_SALVA =
            "INSERT OR REPLACE INTO bot (id, id_proprietario, nome, eta, sesso, aspetto_fisico, carattere, foto, "
                    + "introduzione, data_creazione, scenario, info_sec, msg_benvenuto, stato, motivazione) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    public JdbcBotDAO(ConnessioneDB db) {
        super(db, "bot", SQL_SELEZIONA);
    }

    @Override
    public void salva(Bot bot) throws PersistenzaException {
        esegui(SQL_SALVA, statement -> {
            ColonneEntita.scrivi(statement, bot);
            int base = ColonneEntita.NUMERO;
            statement.setString(base + 1, bot.getScenario());
            statement.setString(base + 2, bot.getInfoSec());
            statement.setString(base + 3, bot.getMsgBenvenuto());
            statement.setString(base + 4, bot.getStato().name());
            statement.setString(base + 5, bot.getMotivazione());
        });
    }

    @Override
    public List<Bot> trovaPerProprietario(int idProprietario) throws PersistenzaException {
        return interroga(SQL_PER_PROPRIETARIO, statement -> statement.setInt(1, idProprietario));
    }

    @Override
    public List<Bot> trovaPerStato(StatoBot stato) throws PersistenzaException {
        return interroga(SQL_PER_STATO, statement -> statement.setString(1, stato.name()));
    }

    @Override
    protected Bot mappa(ResultSet riga) throws SQLException, DatiNonValidiException {
        Bot bot = new Bot(
                riga.getInt("id"),
                riga.getInt("id_proprietario"),
                riga.getString("nome"),
                riga.getInt("eta"),
                Sesso.valueOf(riga.getString("sesso")),
                LocalDate.parse(riga.getString("data_creazione")));
        ColonneEntita.leggi(riga, bot);
        bot.setScenario(riga.getString("scenario"));
        bot.setInfoSec(riga.getString("info_sec"));
        bot.setMsgBenvenuto(riga.getString("msg_benvenuto"));
        bot.ripristinaModerazione(StatoBot.valueOf(riga.getString("stato")), riga.getString("motivazione"));
        return bot;
    }
}
