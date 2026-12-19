package org.example.dao.jdbc;

import org.example.model.Entita;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Le tabelle bot e persona condividono le prime 10 colonne (i campi di Entita):
 * qui c'è il codice per scriverle e rileggerle una volta sola.
 */
final class ColonneEntita {
    static final int NUMERO = 10;

    private ColonneEntita() {
    }

    static void scrivi(PreparedStatement statement, Entita entita) throws SQLException {
        statement.setInt(1, entita.getId());
        statement.setInt(2, entita.getIdProprietario());
        statement.setString(3, entita.getNome());
        statement.setInt(4, entita.getEta());
        statement.setString(5, entita.getSesso().name());
        statement.setString(6, entita.getAspettoFisico());
        statement.setString(7, entita.getCarattere());
        statement.setString(8, entita.getFoto());
        statement.setString(9, entita.getIntroduzione());
        statement.setString(NUMERO, entita.getDataCreazione().toString());
    }

    /**
     * Legge i campi descrittivi; quelli obbligatori li passa ogni DAO al costruttore.
     */
    static void leggi(ResultSet riga, Entita entita) throws SQLException {
        entita.setAspettoFisico(riga.getString("aspetto_fisico"));
        entita.setCarattere(riga.getString("carattere"));
        entita.setFoto(riga.getString("foto"));
        entita.setIntroduzione(riga.getString("introduzione"));
    }
}
