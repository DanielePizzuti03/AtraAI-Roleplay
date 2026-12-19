package org.example.dao.jdbc;

import org.example.dao.CrudDAO;
import org.example.exception.PersistenzaException;

import java.util.Optional;

/**
 * Base dei DAO che salvano ogni elemento in una riga sola della loro tabella: ricerca ed eliminazione per id.
 * Il nome della tabella e le colonne sono costanti delle sottoclassi, mai testi scritti dall'utente.
 */
abstract class JdbcCrudDAO<T> extends JdbcDAO<T> implements CrudDAO<T> {
    private final String sqlSeleziona;

    protected JdbcCrudDAO(ConnessioneDB db, String tabella, String sqlSeleziona) {
        super(db, tabella);
        this.sqlSeleziona = sqlSeleziona;
    }

    @Override
    public Optional<T> trova(int id) throws PersistenzaException {
        return interroga(sqlSeleziona + " WHERE id = ?", statement -> statement.setInt(1, id)).stream().findFirst();
    }

    @Override
    public void elimina(int id) throws PersistenzaException {
        esegui("DELETE FROM " + getTabella() + " WHERE id = ?", statement -> statement.setInt(1, id));
    }
}
