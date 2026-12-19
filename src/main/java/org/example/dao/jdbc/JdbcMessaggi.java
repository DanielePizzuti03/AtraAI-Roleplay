package org.example.dao.jdbc;

import org.example.exception.PersistenzaException;
import org.example.model.Messaggio;
import org.example.model.Mittente;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Lettura dei messaggi di una chat; il salvataggio lo fa JdbcRolePlayDAO insieme al roleplay.
 */
class JdbcMessaggi extends JdbcDAO<Messaggio> {
    private static final String SQL_PER_ROLEPLAY =
            "SELECT id, testo, data, mittente FROM messaggi WHERE id_roleplay = ? ORDER BY id";

    JdbcMessaggi(ConnessioneDB db) {
        super(db, "messaggi");
    }

    List<Messaggio> perRoleplay(int idRoleplay) throws PersistenzaException {
        return interroga(SQL_PER_ROLEPLAY, statement -> statement.setInt(1, idRoleplay));
    }

    @Override
    protected Messaggio mappa(ResultSet riga) throws SQLException {
        return new Messaggio(
                riga.getInt("id"),
                riga.getString("testo"),
                LocalDateTime.parse(riga.getString("data")),
                Mittente.valueOf(riga.getString("mittente")));
    }
}
