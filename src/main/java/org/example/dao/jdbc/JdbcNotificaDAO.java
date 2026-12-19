package org.example.dao.jdbc;

import org.example.dao.NotificaDAO;
import org.example.exception.PersistenzaException;
import org.example.model.Notifica;
import org.example.model.TipoNotifica;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class JdbcNotificaDAO extends JdbcCrudDAO<Notifica> implements NotificaDAO {
    private static final String SQL_SELEZIONA =
            "SELECT id, id_destinatario, id_bot, tipo, testo, data, letta FROM notifiche";
    private static final String SQL_PER_DESTINATARIO = SQL_SELEZIONA + " WHERE id_destinatario = ? ORDER BY id";
    private static final String SQL_SALVA =
            "INSERT OR REPLACE INTO notifiche (id, id_destinatario, id_bot, tipo, testo, data, letta) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    public JdbcNotificaDAO(ConnessioneDB db) {
        super(db, "notifiche", SQL_SELEZIONA);
    }

    @Override
    public void salva(Notifica notifica) throws PersistenzaException {
        esegui(SQL_SALVA, statement -> {
            statement.setInt(1, notifica.getId());
            statement.setInt(2, notifica.getIdDestinatario());
            statement.setInt(3, notifica.getIdBot());
            statement.setString(4, notifica.getTipo().name());
            statement.setString(5, notifica.getTesto());
            statement.setString(6, notifica.getData().toString());
            statement.setBoolean(7, notifica.isLetta());
        });
    }

    @Override
    public List<Notifica> trovaPerDestinatario(int idDestinatario) throws PersistenzaException {
        return interroga(SQL_PER_DESTINATARIO, statement -> statement.setInt(1, idDestinatario));
    }

    @Override
    protected Notifica mappa(ResultSet riga) throws SQLException {
        Notifica notifica = new Notifica(
                riga.getInt("id"),
                riga.getInt("id_destinatario"),
                riga.getInt("id_bot"),
                TipoNotifica.valueOf(riga.getString("tipo")),
                riga.getString("testo"),
                LocalDateTime.parse(riga.getString("data")));
        if (riga.getBoolean("letta")) {
            notifica.segnaComeLetta();
        }
        return notifica;
    }
}
