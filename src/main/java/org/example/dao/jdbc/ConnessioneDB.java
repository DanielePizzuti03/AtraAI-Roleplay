package org.example.dao.jdbc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Apre le connessioni al database SQLite (un file nella cartella dati)
 * e alla prima apertura crea le tabelle se non esistono.
 */
public class ConnessioneDB {
    private static final String NOME_FILE = "atraai.db";
    private static final List<String> SCHEMA = List.of(
            """
            CREATE TABLE IF NOT EXISTS utenti (
                id INTEGER PRIMARY KEY,
                username TEXT NOT NULL UNIQUE COLLATE NOCASE,
                password_hash TEXT NOT NULL,
                email TEXT NOT NULL,
                data_reg TEXT NOT NULL,
                amministratore INTEGER NOT NULL DEFAULT 0
            )""",
            """
            CREATE TABLE IF NOT EXISTS bot (
                id INTEGER PRIMARY KEY,
                id_proprietario INTEGER NOT NULL,
                nome TEXT NOT NULL,
                eta INTEGER NOT NULL,
                sesso TEXT NOT NULL,
                aspetto_fisico TEXT,
                carattere TEXT,
                foto TEXT,
                introduzione TEXT,
                data_creazione TEXT NOT NULL,
                scenario TEXT,
                info_sec TEXT,
                msg_benvenuto TEXT,
                stato TEXT NOT NULL,
                motivazione TEXT
            )""",
            """
            CREATE TABLE IF NOT EXISTS persona (
                id INTEGER PRIMARY KEY,
                id_proprietario INTEGER NOT NULL,
                nome TEXT NOT NULL,
                eta INTEGER NOT NULL,
                sesso TEXT NOT NULL,
                aspetto_fisico TEXT,
                carattere TEXT,
                foto TEXT,
                introduzione TEXT,
                data_creazione TEXT NOT NULL,
                gusti_piace TEXT,
                gusti_non_piace TEXT
            )""",
            """
            CREATE TABLE IF NOT EXISTS notifiche (
                id INTEGER PRIMARY KEY,
                id_destinatario INTEGER NOT NULL,
                id_bot INTEGER NOT NULL,
                tipo TEXT NOT NULL,
                testo TEXT NOT NULL,
                data TEXT NOT NULL,
                letta INTEGER NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS roleplay (
                id INTEGER PRIMARY KEY,
                id_proprietario INTEGER NOT NULL,
                id_bot INTEGER NOT NULL,
                id_persona INTEGER NOT NULL,
                modello TEXT NOT NULL,
                data_creazione TEXT NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS messaggi (
                id_roleplay INTEGER NOT NULL,
                id INTEGER NOT NULL,
                testo TEXT NOT NULL,
                data TEXT NOT NULL,
                mittente TEXT NOT NULL,
                PRIMARY KEY (id_roleplay, id)
            )""");

    private final Path cartellaDati;
    private boolean schemaPronto = false;

    public ConnessioneDB(Path cartellaDati) {
        this.cartellaDati = cartellaDati;
    }

    /**
     * Ogni DAO apre una connessione per operazione e la chiude con try-with-resources.
     */
    public synchronized Connection apri() throws SQLException {
        try {
            Files.createDirectories(cartellaDati);
        } catch (IOException e) {
            throw new SQLException("Impossibile creare la cartella dati " + cartellaDati.toAbsolutePath(), e);
        }
        Connection connessione = DriverManager.getConnection("jdbc:sqlite:" + cartellaDati.resolve(NOME_FILE));
        if (!schemaPronto) {
            try (Statement statement = connessione.createStatement()) {
                for (String ddl : SCHEMA) {
                    statement.addBatch(ddl);
                }
                statement.executeBatch();
            } catch (SQLException e) {
                connessione.close();
                throw e;
            }
            schemaPronto = true;
        }
        return connessione;
    }
}
