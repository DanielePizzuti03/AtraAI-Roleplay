package org.example.dao.jdbc;

import org.example.dao.UserDAO;
import org.example.exception.PersistenzaException;
import org.example.model.Amm;
import org.example.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class JdbcUserDAO extends JdbcCrudDAO<User> implements UserDAO {
    private static final String SQL_SELEZIONA =
            "SELECT id, username, password_hash, email, data_reg, amministratore FROM utenti";
    private static final String SQL_PER_USERNAME = SQL_SELEZIONA + " WHERE username = ?";
    private static final String SQL_AMMINISTRATORI = SQL_SELEZIONA + " WHERE amministratore = 1 ORDER BY id";
    private static final String SQL_SALVA =
            "INSERT OR REPLACE INTO utenti (id, username, password_hash, email, data_reg, amministratore) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

    public JdbcUserDAO(ConnessioneDB db) {
        super(db, "utenti", SQL_SELEZIONA);
    }

    @Override
    public void salva(User utente) throws PersistenzaException {
        esegui(SQL_SALVA, statement -> {
            statement.setInt(1, utente.getId());
            statement.setString(2, utente.getUsername());
            statement.setString(3, utente.getPasswordHash());
            statement.setString(4, utente.getEmail());
            statement.setString(5, utente.getDataReg().toString());
            statement.setBoolean(6, utente.isAmministratore());
        });
    }

    @Override
    public Optional<User> trovaPerUsername(String username) throws PersistenzaException {
        return interroga(SQL_PER_USERNAME, statement -> statement.setString(1, username)).stream().findFirst();
    }

    @Override
    public List<User> trovaAmministratori() throws PersistenzaException {
        return interroga(SQL_AMMINISTRATORI, statement -> { });
    }

    @Override
    protected User mappa(ResultSet riga) throws SQLException {
        int id = riga.getInt("id");
        String username = riga.getString("username");
        String hash = riga.getString("password_hash");
        String email = riga.getString("email");
        LocalDate dataReg = LocalDate.parse(riga.getString("data_reg"));
        return riga.getBoolean("amministratore")
                ? new Amm(id, username, hash, email, dataReg)
                : new User(id, username, hash, email, dataReg);
    }
}
