package org.example.dao.jdbc;

import org.example.dao.BotDAO;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.exception.PersistenzaException;
import org.example.model.Bot;
import org.example.model.Messaggio;
import org.example.model.Modello;
import org.example.model.Persona;
import org.example.model.RolePlay;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tabella roleplay + tabella messaggi. Il salvataggio riscrive la chat e i suoi messaggi
 * in un'unica transazione, così non restano mai messaggi a metà.
 */
public class JdbcRolePlayDAO extends JdbcDAO<JdbcRolePlayDAO.Riga> implements RolePlayDAO {

    /**
     * Una riga della tabella roleplay: bot e persona sono solo id, poi si ricaricano dai loro DAO.
     */
    record Riga(int id, int idProprietario, int idBot, int idPersona, Modello modello,
                LocalDateTime dataCreazione) {
    }

    private static final String SQL_SELEZIONA =
            "SELECT id, id_proprietario, id_bot, id_persona, modello, data_creazione FROM roleplay";
    private static final String SQL_TROVA = SQL_SELEZIONA + " WHERE id = ?";
    private static final String SQL_PER_PROPRIETARIO = SQL_SELEZIONA + " WHERE id_proprietario = ? ORDER BY id";
    private static final String SQL_SALVA =
            "INSERT OR REPLACE INTO roleplay (id, id_proprietario, id_bot, id_persona, modello, data_creazione) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_ELIMINA = "DELETE FROM roleplay WHERE id = ?";
    private static final String SQL_ELIMINA_MESSAGGI = "DELETE FROM messaggi WHERE id_roleplay = ?";
    private static final String SQL_INSERISCI_MESSAGGIO =
            "INSERT INTO messaggi (id_roleplay, id, testo, data, mittente) VALUES (?, ?, ?, ?, ?)";

    private final BotDAO botDAO;
    private final PersonaDAO personaDAO;
    private final JdbcMessaggi messaggi;

    public JdbcRolePlayDAO(ConnessioneDB db, BotDAO botDAO, PersonaDAO personaDAO) {
        super(db, "roleplay");
        this.botDAO = botDAO;
        this.personaDAO = personaDAO;
        this.messaggi = new JdbcMessaggi(db);
    }

    @Override
    public void salva(RolePlay roleplay) throws PersistenzaException {
        eseguiInTransazione(connessione -> scrivi(connessione, roleplay));
    }

    @Override
    public Optional<RolePlay> trova(int id) throws PersistenzaException {
        List<Riga> righe = interroga(SQL_TROVA, statement -> statement.setInt(1, id));
        return righe.isEmpty() ? Optional.empty() : Optional.of(assembla(righe.getFirst()));
    }

    @Override
    public List<RolePlay> trovaPerProprietario(int idProprietario) throws PersistenzaException {
        List<Riga> righe = interroga(SQL_PER_PROPRIETARIO, statement -> statement.setInt(1, idProprietario));
        List<RolePlay> risultati = new ArrayList<>();
        for (Riga riga : righe) {
            risultati.add(assembla(riga));
        }
        return risultati;
    }

    @Override
    public void elimina(int id) throws PersistenzaException {
        eseguiInTransazione(connessione -> cancella(connessione, id));
    }

    @Override
    protected Riga mappa(ResultSet riga) throws SQLException {
        return new Riga(
                riga.getInt("id"),
                riga.getInt("id_proprietario"),
                riga.getInt("id_bot"),
                riga.getInt("id_persona"),
                Modello.valueOf(riga.getString("modello")),
                LocalDateTime.parse(riga.getString("data_creazione")));
    }

    private RolePlay assembla(Riga riga) throws PersistenzaException {
        Bot bot = botDAO.trova(riga.idBot()).orElseThrow(() -> new PersistenzaException(
                "La chat " + riga.id() + " è collegata a un bot che non esiste più."));
        Persona persona = personaDAO.trova(riga.idPersona()).orElseThrow(() -> new PersistenzaException(
                "La chat " + riga.id() + " è collegata a una persona che non esiste più."));
        RolePlay roleplay;
        try {
            roleplay = new RolePlay(riga.id(), riga.idProprietario(), bot, persona, riga.modello(), riga.dataCreazione());
        } catch (IllegalArgumentException e) {
            throw new PersistenzaException("Dati della chat " + riga.id() + " incoerenti nel database.", e);
        }
        for (Messaggio messaggio : messaggi.perRoleplay(riga.id())) {
            roleplay.getConversazione().carica(messaggio);
        }
        return roleplay;
    }

    private static void scrivi(Connection connessione, RolePlay roleplay) throws SQLException {
        try (PreparedStatement statement = connessione.prepareStatement(SQL_SALVA)) {
            statement.setInt(1, roleplay.getId());
            statement.setInt(2, roleplay.getIdProprietario());
            statement.setInt(3, roleplay.getBot().getId());
            statement.setInt(4, roleplay.getPersona().getId());
            statement.setString(5, roleplay.getModello().name());
            statement.setString(6, roleplay.getDataCreazione().toString());
            statement.executeUpdate();
        }
        cancellaMessaggi(connessione, roleplay.getId());
        try (PreparedStatement statement = connessione.prepareStatement(SQL_INSERISCI_MESSAGGIO)) {
            for (Messaggio messaggio : roleplay.getConversazione().getMessaggi()) {
                statement.setInt(1, roleplay.getId());
                statement.setInt(2, messaggio.getId());
                statement.setString(3, messaggio.getTesto());
                statement.setString(4, messaggio.getData().toString());
                statement.setString(5, messaggio.getMittente().name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void cancella(Connection connessione, int idRoleplay) throws SQLException {
        cancellaMessaggi(connessione, idRoleplay);
        try (PreparedStatement statement = connessione.prepareStatement(SQL_ELIMINA)) {
            statement.setInt(1, idRoleplay);
            statement.executeUpdate();
        }
    }

    private static void cancellaMessaggi(Connection connessione, int idRoleplay) throws SQLException {
        try (PreparedStatement statement = connessione.prepareStatement(SQL_ELIMINA_MESSAGGI)) {
            statement.setInt(1, idRoleplay);
            statement.executeUpdate();
        }
    }
}
