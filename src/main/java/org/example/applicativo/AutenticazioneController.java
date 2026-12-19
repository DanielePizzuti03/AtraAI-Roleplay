package org.example.applicativo;

import org.example.bean.CredenzialiBean;
import org.example.bean.RegistrazioneBean;
import org.example.bean.UtenteBean;
import org.example.config.Configurazione;
import org.example.dao.DAOFactory;
import org.example.dao.UserDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.User;
import org.example.util.PasswordUtil;
import org.example.util.Orologio;

import java.util.Optional;

/**
 * Casi d'uso: login, registrazione e logout.
 */
public class AutenticazioneController {
    private static final String CARATTERI_USERNAME = "\\w{3,20}";

    private final UserDAO userDAO;

    public AutenticazioneController() {
        this(Configurazione.getDAOFactory());
    }

    public AutenticazioneController(DAOFactory factory) {
        this.userDAO = factory.getUserDAO();
    }

    public UtenteBean login(CredenzialiBean credenziali) throws DatiNonValidiException, PersistenzaException {
        if (credenziali.getUsername().isEmpty() || credenziali.getPassword().isEmpty()) {
            throw new DatiNonValidiException("Inserisci username e password.");
        }
        Optional<User> utente = userDAO.trovaPerUsername(credenziali.getUsername());
        // Stesso messaggio nei due casi: non si rivela quali username esistono
        if (utente.isEmpty() || !utente.get().verificaPassword(credenziali.getPassword())) {
            throw new DatiNonValidiException("Username o password errati.");
        }
        Sessione.getInstance().apri(utente.get());
        return Conversioni.daUtente(utente.get());
    }

    public UtenteBean registra(RegistrazioneBean dati) throws DatiNonValidiException, PersistenzaException {
        validaRegistrazione(dati);
        if (userDAO.trovaPerUsername(dati.getUsername()).isPresent()) {
            throw new DatiNonValidiException("Lo username '" + dati.getUsername() + "' è già in uso.");
        }
        User nuovo = new User(userDAO.nuovoId(), dati.getUsername(), PasswordUtil.hash(dati.getPassword()),
                dati.getEmail(), Orologio.oggi());
        userDAO.salva(nuovo);
        Sessione.getInstance().apri(nuovo);
        return Conversioni.daUtente(nuovo);
    }

    public void logout() {
        Sessione.getInstance().chiudi();
    }

    public UtenteBean utenteCorrente() {
        return Conversioni.daUtente(Sessione.getInstance().getUtente());
    }

    private static void validaRegistrazione(RegistrazioneBean dati) throws DatiNonValidiException {
        if (!dati.getUsername().matches(CARATTERI_USERNAME)) {
            throw new DatiNonValidiException("Lo username deve avere da 3 a 20 caratteri tra lettere, numeri e _.");
        }
        if (!emailValida(dati.getEmail())) {
            throw new DatiNonValidiException("Inserisci un indirizzo email valido.");
        }
        if (!dati.getPassword().equals(dati.getConfermaPassword())) {
            throw new DatiNonValidiException("Le password non coincidono.");
        }
        User.validaPassword(dati.getPassword());
        if (!dati.isMaggiorenne() || !dati.isTosAccettati()) {
            throw new DatiNonValidiException("Devi confermare di avere 18 anni e accettare i TOS.");
        }
    }

    private static boolean emailValida(String email) {
        int chiocciola = email.indexOf('@');
        int punto = email.lastIndexOf('.');
        return chiocciola > 0
                && chiocciola == email.lastIndexOf('@')
                && punto > chiocciola + 1
                && punto < email.length() - 1
                && email.chars().noneMatch(Character::isWhitespace);
    }
}
