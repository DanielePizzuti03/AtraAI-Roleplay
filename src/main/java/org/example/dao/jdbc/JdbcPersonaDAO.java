package org.example.dao.jdbc;

import org.example.dao.PersonaDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Persona;
import org.example.model.Sesso;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class JdbcPersonaDAO extends JdbcCrudDAO<Persona> implements PersonaDAO {
    private static final String SQL_SELEZIONA =
            "SELECT id, id_proprietario, nome, eta, sesso, aspetto_fisico, carattere, foto, introduzione, "
                    + "data_creazione, gusti_piace, gusti_non_piace FROM persona";
    private static final String SQL_PER_PROPRIETARIO = SQL_SELEZIONA + " WHERE id_proprietario = ? ORDER BY id";
    private static final String SQL_SALVA =
            "INSERT OR REPLACE INTO persona (id, id_proprietario, nome, eta, sesso, aspetto_fisico, carattere, "
                    + "foto, introduzione, data_creazione, gusti_piace, gusti_non_piace) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    public JdbcPersonaDAO(ConnessioneDB db) {
        super(db, "persona", SQL_SELEZIONA);
    }

    @Override
    public void salva(Persona persona) throws PersistenzaException {
        esegui(SQL_SALVA, statement -> {
            ColonneEntita.scrivi(statement, persona);
            int base = ColonneEntita.NUMERO;
            statement.setString(base + 1, persona.getGustiPiace());
            statement.setString(base + 2, persona.getGustiNonPiace());
        });
    }

    @Override
    public List<Persona> trovaPerProprietario(int idProprietario) throws PersistenzaException {
        return interroga(SQL_PER_PROPRIETARIO, statement -> statement.setInt(1, idProprietario));
    }

    @Override
    protected Persona mappa(ResultSet riga) throws SQLException, DatiNonValidiException {
        Persona persona = new Persona(
                riga.getInt("id"),
                riga.getInt("id_proprietario"),
                riga.getString("nome"),
                riga.getInt("eta"),
                Sesso.valueOf(riga.getString("sesso")),
                LocalDate.parse(riga.getString("data_creazione")));
        ColonneEntita.leggi(riga, persona);
        persona.setGustiPiace(riga.getString("gusti_piace"));
        persona.setGustiNonPiace(riga.getString("gusti_non_piace"));
        return persona;
    }
}
