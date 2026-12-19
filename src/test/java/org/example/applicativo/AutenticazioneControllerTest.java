package org.example.applicativo;

import org.example.bean.CredenzialiBean;
import org.example.bean.RegistrazioneBean;
import org.example.bean.UtenteBean;
import org.example.dao.memoria.MemoriaDAOFactory;
import org.example.exception.DatiNonValidiException;
import org.example.util.PasswordUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test della registrazione e dell'accesso (AutenticazioneController), con i DAO in memoria
 * della versione demo: nessun file e nessun database vengono toccati.
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class AutenticazioneControllerTest {

    private static final String USERNAME = "mario_rossi";
    private static final String PASSWORD = "Segreta123";

    private AutenticazioneController autenticazione;

    @BeforeEach
    void preparaUnUtenteRegistrato() throws Exception {
        autenticazione = new AutenticazioneController(new MemoriaDAOFactory());
        autenticazione.registra(registrazione(USERNAME, true));
        autenticazione.logout();
    }

    @AfterEach
    void chiudiLaSessione() {
        autenticazione.logout();
    }

    @Test
    void conLeCredenzialiGiusteSiEntra() throws Exception {
        UtenteBean utente = autenticazione.login(new CredenzialiBean(USERNAME, PASSWORD));

        assertEquals(USERNAME, utente.username());
        assertTrue(Sessione.getInstance().isAperta());
    }

    @Test
    void conLaPasswordSbagliataNonSiEntra() {
        CredenzialiBean sbagliate = new CredenzialiBean(USERNAME, "PasswordSbagliata");

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> autenticazione.login(sbagliate));
        // Lo stesso messaggio per username e password: non si rivela quali username esistono
        assertEquals("Username o password errati.", errore.getMessage());
        assertFalse(Sessione.getInstance().isAperta());
    }

    @Test
    void conLePasswordDelReadmeSiEntraNegliAccountIniziali() throws Exception {
        // dati-iniziali.properties contiene solo gli hash: le password in chiaro sono quelle del README
        MemoriaDAOFactory factory = new MemoriaDAOFactory();
        DatiIniziali.creaAccountIniziali(factory);
        AutenticazioneController conAccountIniziali = new AutenticazioneController(factory);

        assertTrue(conAccountIniziali.login(new CredenzialiBean("admin", "AtraAdmin1")).amministratore());
        conAccountIniziali.logout();
        assertFalse(conAccountIniziali.login(new CredenzialiBean("user", "UserProva1")).amministratore());
    }

    @Test
    void lAmministratorePersonaleNasceSoloSeDescrittoEUnaVoltaSola() throws Exception {
        MemoriaDAOFactory factory = new MemoriaDAOFactory();
        // Senza il file (properties vuote) non si crea nessuno
        DatiIniziali.creaAdminPersonaleSeConfigurato(factory.getUserDAO(), new Properties());
        assertTrue(factory.getUserDAO().trovaAmministratori().isEmpty());

        Properties personale = new Properties();
        personale.setProperty("username", "admin_personale");
        personale.setProperty("email", "personale@esempio.it");
        personale.setProperty("password.hash", PasswordUtil.hash(PASSWORD));
        DatiIniziali.creaAdminPersonaleSeConfigurato(factory.getUserDAO(), personale);
        DatiIniziali.creaAdminPersonaleSeConfigurato(factory.getUserDAO(), personale);

        assertEquals(1, factory.getUserDAO().trovaAmministratori().size());
        AutenticazioneController conAdminPersonale = new AutenticazioneController(factory);
        assertTrue(conAdminPersonale.login(new CredenzialiBean("admin_personale", PASSWORD)).amministratore());
    }

    @Test
    void nonSiPuoRegistrareDueVolteLoStessoUsername() {
        RegistrazioneBean doppione = registrazione(USERNAME, true);

        assertThrows(DatiNonValidiException.class, () -> autenticazione.registra(doppione));
    }

    @Test
    void senzaDichiarareLaMaggioreEtaNonCiSiRegistra() {
        RegistrazioneBean minorenne = registrazione("nuovo_utente", false);

        assertThrows(DatiNonValidiException.class, () -> autenticazione.registra(minorenne));
        assertFalse(Sessione.getInstance().isAperta());
    }

    private static RegistrazioneBean registrazione(String username, boolean maggiorenne) {
        RegistrazioneBean dati = new RegistrazioneBean();
        dati.setUsername(username);
        dati.setEmail(username + "@esempio.it");
        dati.setPassword(PASSWORD);
        dati.setConfermaPassword(PASSWORD);
        dati.setMaggiorenne(maggiorenne);
        dati.setTosAccettati(true);
        return dati;
    }
}
