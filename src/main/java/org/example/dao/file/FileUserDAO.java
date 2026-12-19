package org.example.dao.file;

import org.example.dao.UserDAO;
import org.example.exception.PersistenzaException;
import org.example.model.Amm;
import org.example.model.User;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class FileUserDAO extends FileDAO<User> implements UserDAO {
    private static final String ID = "id";
    private static final String USERNAME = "username";
    private static final String HASH = "hash";
    private static final String EMAIL = "email";
    private static final String DATA_REG = "dataReg";
    private static final String AMMINISTRATORE = "amministratore";

    public FileUserDAO(Path cartella) {
        super(cartella, "utenti", User::getId);
    }

    @Override
    public Optional<User> trovaPerUsername(String username) throws PersistenzaException {
        return filtra(u -> u.getUsername().equalsIgnoreCase(username)).stream().findFirst();
    }

    @Override
    public List<User> trovaAmministratori() throws PersistenzaException {
        return filtra(User::isAmministratore);
    }

    @Override
    protected Properties converti(User utente) {
        Properties dati = new Properties();
        dati.setProperty(ID, String.valueOf(utente.getId()));
        dati.setProperty(USERNAME, utente.getUsername());
        dati.setProperty(HASH, utente.getPasswordHash());
        dati.setProperty(EMAIL, utente.getEmail());
        dati.setProperty(DATA_REG, utente.getDataReg().toString());
        dati.setProperty(AMMINISTRATORE, String.valueOf(utente.isAmministratore()));
        return dati;
    }

    @Override
    protected User ricostruisci(Properties dati) {
        int id = intero(dati, ID);
        String username = valore(dati, USERNAME);
        String hash = valore(dati, HASH);
        String email = valore(dati, EMAIL);
        LocalDate dataReg = LocalDate.parse(valore(dati, DATA_REG));
        return Boolean.parseBoolean(dati.getProperty(AMMINISTRATORE))
                ? new Amm(id, username, hash, email, dataReg)
                : new User(id, username, hash, email, dataReg);
    }
}
