package org.example.dao.jdbc;

import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;

/**
 * Codice JDBC comune: apertura/chiusura delle risorse e traduzione degli errori
 * in {@link PersistenzaException}. Le query usano sempre PreparedStatement con parametri.
 */
abstract class JdbcDAO<T> {

    @FunctionalInterface
    interface Parametri {
        void imposta(PreparedStatement statement) throws SQLException;
    }

    @FunctionalInterface
    interface Lavoro {
        void esegui(Connection connessione) throws SQLException;
    }

    private final ConnessioneDB db;
    private final String tabella; // Es. "bot", usata anche nei messaggi di errore

    protected JdbcDAO(ConnessioneDB db, String tabella) {
        this.db = db;
        this.tabella = tabella;
    }

    /**
     * Ricostruisce l'entità dalla riga corrente del ResultSet.
     */
    protected abstract T mappa(ResultSet riga) throws SQLException, DatiNonValidiException;

    protected List<T> interroga(String sql, Parametri parametri) throws PersistenzaException {
        try (Connection connessione = db.apri();
             PreparedStatement statement = connessione.prepareStatement(sql)) {
            parametri.imposta(statement);
            try (ResultSet righe = statement.executeQuery()) {
                List<T> risultati = new ArrayList<>();
                while (righe.next()) {
                    risultati.add(mappa(righe));
                }
                return risultati;
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Errore nella lettura dei dati (" + tabella + ") dal database.", e);
        } catch (DatiNonValidiException | IllegalArgumentException | DateTimeException e) {
            throw new PersistenzaException("Dati corrotti nel database (" + tabella + ").", e);
        }
    }

    protected void esegui(String sql, Parametri parametri) throws PersistenzaException {
        try (Connection connessione = db.apri();
             PreparedStatement statement = connessione.prepareStatement(sql)) {
            parametri.imposta(statement);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenzaException("Errore nel salvataggio dei dati (" + tabella + ") nel database.", e);
        }
    }

    /**
     * Più istruzioni come un'unica operazione: o vanno a buon fine tutte o nessuna
     * (es. un roleplay e tutti i suoi messaggi).
     */
    protected void eseguiInTransazione(Lavoro lavoro) throws PersistenzaException {
        try (Connection connessione = db.apri()) {
            connessione.setAutoCommit(false);
            confermaOAnnulla(connessione, lavoro);
        } catch (SQLException e) {
            throw new PersistenzaException("Errore nel salvataggio dei dati (" + tabella + ") nel database.", e);
        }
    }

    private static void confermaOAnnulla(Connection connessione, Lavoro lavoro) throws SQLException {
        try {
            lavoro.esegui(connessione);
            connessione.commit();
        } catch (SQLException e) {
            connessione.rollback();
            throw e;
        }
    }

    public int nuovoId() throws PersistenzaException {
        return interrogaIntero("SELECT COALESCE(MAX(id), 0) + 1 FROM " + tabella);
    }

    protected String getTabella() {
        return tabella;
    }

    private int interrogaIntero(String sql) throws PersistenzaException {
        try (Connection connessione = db.apri();
             PreparedStatement statement = connessione.prepareStatement(sql);
             ResultSet riga = statement.executeQuery()) {
            return riga.next() ? riga.getInt(1) : 0;
        } catch (SQLException e) {
            throw new PersistenzaException("Errore nella lettura dei dati (" + tabella + ") dal database.", e);
        }
    }
}
