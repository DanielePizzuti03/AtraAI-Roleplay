package org.example.applicativo;

import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.PersonaDAO;
import org.example.dao.UserDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Amm;
import org.example.model.Bot;
import org.example.model.Persona;
import org.example.model.Sesso;
import org.example.model.User;
import org.example.util.PasswordUtil;
import org.example.util.Orologio;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Account creati all'avvio a partire da dati-iniziali.properties:
 * <ul>
 *     <li>l'amministratore, sempre: nessuno può diventarlo registrandosi
 *     e senza di lui i bot non verrebbero mai approvati. Parte vuoto;</li>
 *     <li>un utente di prova, facoltativo, con un bot già approvato e una persona
 *     (anch'essi facoltativi): serve per provare subito la chat senza registrarsi.</li>
 * </ul>
 * In più, solo sul computer dello sviluppatore, un amministratore personale descritto in
 * dati/admin-personale.properties: il file è fuori da git (la cartella dati è in .gitignore), quindi chi scarica
 * il progetto non ha né le sue credenziali né il suo account.
 * Chi si registra dall'applicazione parte sempre vuoto.
 * Le password sono nel file solo come hash; quelle in chiaro, per accedere, sono nel README.
 */
public final class DatiIniziali {
    private static final String RISORSA = "/org/example/dati-iniziali.properties";
    private static final String BOT = "utente.bot.";
    private static final String PERSONA = "utente.persona.";
    private static final Path ADMIN_PERSONALE = Path.of("dati", "admin-personale.properties");

    private DatiIniziali() {
    }

    public static void creaAccountIniziali(DAOFactory factory) throws PersistenzaException {
        creaAccountIniziali(factory, leggiAccount());
        creaAdminPersonaleSeConfigurato(factory.getUserDAO(), leggiAdminPersonale());
    }

    /**
     * Versione con le proprietà già lette, utile anche nei test.
     */
    public static void creaAccountIniziali(DAOFactory factory, Properties account) throws PersistenzaException {
        creaAmministratoreSeAssente(factory.getUserDAO(), account);
        creaUtenteDiProvaSeConfigurato(factory, account);
    }

    private static void creaAmministratoreSeAssente(UserDAO userDAO, Properties account) throws PersistenzaException {
        if (!userDAO.trovaAmministratori().isEmpty()) {
            return;
        }
        String username = account.getProperty("admin.username");
        if (userDAO.trovaPerUsername(username).isPresent()) {
            throw new PersistenzaException("Manca l'amministratore e lo username '" + username
                    + "' è già usato da un utente normale: controlla i dati salvati.");
        }
        userDAO.salva(new Amm(userDAO.nuovoId(), username, hashPassword(account, "admin.password.hash"),
                account.getProperty("admin.email"), Orologio.oggi()));
    }

    /**
     * Crea l'utente di prova (con bot e persona) solo se le righe utente.* sono presenti
     * e lo username è ancora libero: così nella versione full succede una volta sola.
     */
    private static void creaUtenteDiProvaSeConfigurato(DAOFactory factory, Properties account)
            throws PersistenzaException {
        UserDAO userDAO = factory.getUserDAO();
        String username = testo(account, "utente.username");
        if (username.isEmpty() || userDAO.trovaPerUsername(username).isPresent()) {
            return;
        }

        // Si costruisce tutto prima di salvare: se un dato non è valido non resta un account a metà
        String hash = hashPassword(account, "utente.password.hash");
        User utente;
        Optional<Bot> bot;
        Optional<Persona> persona;
        try {
            utente = new User(userDAO.nuovoId(), username, hash, testo(account, "utente.email"), Orologio.oggi());
            bot = botDiProva(factory.getBotDAO(), utente.getId(), account);
            persona = personaDiProva(factory.getPersonaDAO(), utente.getId(), account);
        } catch (DatiNonValidiException e) {
            throw new PersistenzaException("Dati dell'utente di prova non validi in dati-iniziali.properties: "
                    + e.getMessage(), e);
        }

        userDAO.salva(utente);
        if (bot.isPresent()) {
            factory.getBotDAO().salva(bot.get());
        }
        if (persona.isPresent()) {
            factory.getPersonaDAO().salva(persona.get());
        }
    }

    /**
     * Crea l'amministratore personale (chiavi username, email e password.hash) se è descritto e lo username è
     * ancora libero: nella versione full succede una volta sola. Senza file non succede niente.
     */
    static void creaAdminPersonaleSeConfigurato(UserDAO userDAO, Properties personale) throws PersistenzaException {
        String username = testo(personale, "username");
        if (username.isEmpty()) {
            return;
        }
        Optional<User> esistente = userDAO.trovaPerUsername(username);
        if (esistente.isPresent()) {
            if (!esistente.get().isAmministratore()) {
                throw new PersistenzaException("Lo username '" + username + "' di " + ADMIN_PERSONALE
                        + " è già usato da un utente normale: scegline un altro.");
            }
            return;
        }
        String hash = testo(personale, "password.hash");
        if (!PasswordUtil.formatoValido(hash)) {
            throw new PersistenzaException("'password.hash' in " + ADMIN_PERSONALE + " non è un hash di password valido.");
        }
        userDAO.salva(new Amm(userDAO.nuovoId(), username, hash, testo(personale, "email"), Orologio.oggi()));
    }

    private static Optional<Bot> botDiProva(BotDAO botDAO, int idProprietario, Properties account)
            throws DatiNonValidiException, PersistenzaException {
        String nome = testo(account, BOT + "nome");
        if (nome.isEmpty()) {
            return Optional.empty();
        }
        Bot bot = new Bot(botDAO.nuovoId(), idProprietario, nome, eta(account, BOT + "eta"),
                sesso(account, BOT + "sesso"), Orologio.oggi());
        bot.setIntroduzione(testo(account, BOT + "introduzione"));
        bot.setAspettoFisico(testo(account, BOT + "aspetto"));
        bot.setCarattere(testo(account, BOT + "carattere"));
        bot.setScenario(testo(account, BOT + "scenario"));
        bot.setMsgBenvenuto(testo(account, BOT + "benvenuto"));
        bot.setInfoSec(testo(account, BOT + "altreInfo"));
        // Già approvato, così è subito utilizzabile in un roleplay
        bot.approva("");
        return Optional.of(bot);
    }

    private static Optional<Persona> personaDiProva(PersonaDAO personaDAO, int idProprietario, Properties account)
            throws DatiNonValidiException, PersistenzaException {
        String nome = testo(account, PERSONA + "nome");
        if (nome.isEmpty()) {
            return Optional.empty();
        }
        Persona persona = new Persona(personaDAO.nuovoId(), idProprietario, nome, eta(account, PERSONA + "eta"),
                sesso(account, PERSONA + "sesso"), Orologio.oggi());
        persona.setIntroduzione(testo(account, PERSONA + "introduzione"));
        persona.setAspettoFisico(testo(account, PERSONA + "aspetto"));
        persona.setCarattere(testo(account, PERSONA + "carattere"));
        persona.setGustiPiace(testo(account, PERSONA + "piace"));
        persona.setGustiNonPiace(testo(account, PERSONA + "nonPiace"));
        return Optional.of(persona);
    }

    // ==================== LETTURA DEL FILE ====================

    /**
     * Nel file c'è solo l'hash della password (PasswordUtil), mai la password in chiaro:
     * al login la password scritta dall'utente viene confrontata con questo hash.
     */
    private static String hashPassword(Properties account, String chiave) throws PersistenzaException {
        String hash = testo(account, chiave);
        if (!PasswordUtil.formatoValido(hash)) {
            throw new PersistenzaException("'" + chiave + "' in dati-iniziali.properties non è un hash di password valido.");
        }
        return hash;
    }

    private static String testo(Properties account, String chiave) {
        return account.getProperty(chiave, "").strip();
    }

    private static int eta(Properties account, String chiave) throws DatiNonValidiException {
        try {
            return Integer.parseInt(testo(account, chiave));
        } catch (NumberFormatException _) {
            throw new DatiNonValidiException("'" + chiave + "' deve essere un numero intero.");
        }
    }

    private static Sesso sesso(Properties account, String chiave) throws DatiNonValidiException {
        try {
            return Sesso.valueOf(testo(account, chiave).toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException _) {
            throw new DatiNonValidiException("'" + chiave + "' deve essere M, F oppure N.");
        }
    }

    private static Properties leggiAdminPersonale() throws PersistenzaException {
        Properties personale = new Properties();
        if (!Files.exists(ADMIN_PERSONALE)) {
            return personale;
        }
        try (Reader reader = Files.newBufferedReader(ADMIN_PERSONALE, StandardCharsets.UTF_8)) {
            personale.load(reader);
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile leggere " + ADMIN_PERSONALE + ".", e);
        }
        return personale;
    }

    private static Properties leggiAccount() throws PersistenzaException {
        InputStream input = DatiIniziali.class.getResourceAsStream(RISORSA);
        if (input == null) {
            throw new PersistenzaException("Risorsa non trovata: " + RISORSA);
        }
        Properties account = new Properties();
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            account.load(reader);
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile leggere gli account iniziali.", e);
        }
        return account;
    }
}
