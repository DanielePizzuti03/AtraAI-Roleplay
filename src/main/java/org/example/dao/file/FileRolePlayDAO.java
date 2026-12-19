package org.example.dao.file;

import org.example.dao.BotDAO;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.exception.PersistenzaException;
import org.example.model.Bot;
import org.example.model.Messaggio;
import org.example.model.Mittente;
import org.example.model.Modello;
import org.example.model.Persona;
import org.example.model.RolePlay;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

/**
 * Un file per chat: in testa i dati del roleplay, poi i messaggi numerati
 * (messaggio.1.testo, messaggio.2.testo, ...). Properties si occupa di andate a capo e caratteri speciali.
 */
public class FileRolePlayDAO extends FileDAO<RolePlay> implements RolePlayDAO {
    private static final String ID = "id";
    private static final String PROPRIETARIO = "idProprietario";
    private static final String BOT = "idBot";
    private static final String PERSONA = "idPersona";
    private static final String MODELLO = "modello";
    private static final String DATA_CREAZIONE = "dataCreazione";
    private static final String NUMERO_MESSAGGI = "messaggi";
    private static final String MESSAGGIO = "messaggio.";
    private static final String TESTO = "testo";
    private static final String DATA = "data";
    private static final String MITTENTE = "mittente";

    private final BotDAO botDAO;
    private final PersonaDAO personaDAO;

    public FileRolePlayDAO(Path cartella, BotDAO botDAO, PersonaDAO personaDAO) {
        super(cartella, "roleplay", RolePlay::getId);
        this.botDAO = botDAO;
        this.personaDAO = personaDAO;
    }

    @Override
    public List<RolePlay> trovaPerProprietario(int idProprietario) throws PersistenzaException {
        return filtraPerCampo(PROPRIETARIO, String.valueOf(idProprietario));
    }

    @Override
    protected Properties converti(RolePlay roleplay) {
        Properties dati = new Properties();
        dati.setProperty(ID, String.valueOf(roleplay.getId()));
        dati.setProperty(PROPRIETARIO, String.valueOf(roleplay.getIdProprietario()));
        dati.setProperty(BOT, String.valueOf(roleplay.getBot().getId()));
        dati.setProperty(PERSONA, String.valueOf(roleplay.getPersona().getId()));
        dati.setProperty(MODELLO, roleplay.getModello().name());
        dati.setProperty(DATA_CREAZIONE, roleplay.getDataCreazione().toString());

        List<Messaggio> messaggi = roleplay.getConversazione().getMessaggi();
        dati.setProperty(NUMERO_MESSAGGI, String.valueOf(messaggi.size()));
        for (int i = 0; i < messaggi.size(); i++) {
            Messaggio messaggio = messaggi.get(i);
            String prefisso = MESSAGGIO + (i + 1) + ".";
            dati.setProperty(prefisso + ID, String.valueOf(messaggio.getId()));
            dati.setProperty(prefisso + TESTO, messaggio.getTesto());
            dati.setProperty(prefisso + DATA, messaggio.getData().toString());
            dati.setProperty(prefisso + MITTENTE, messaggio.getMittente().name());
        }
        return dati;
    }

    @Override
    protected RolePlay ricostruisci(Properties dati) throws PersistenzaException {
        int id = intero(dati, ID);
        Bot bot = botDAO.trova(intero(dati, BOT)).orElseThrow(() -> new PersistenzaException(
                "La chat " + id + " è collegata a un bot che non esiste più."));
        Persona persona = personaDAO.trova(intero(dati, PERSONA)).orElseThrow(() -> new PersistenzaException(
                "La chat " + id + " è collegata a una persona che non esiste più."));
        RolePlay roleplay = new RolePlay(id, intero(dati, PROPRIETARIO), bot, persona,
                Modello.valueOf(valore(dati, MODELLO)), LocalDateTime.parse(valore(dati, DATA_CREAZIONE)));

        int numero = intero(dati, NUMERO_MESSAGGI);
        for (int i = 1; i <= numero; i++) {
            String prefisso = MESSAGGIO + i + ".";
            roleplay.getConversazione().carica(new Messaggio(
                    intero(dati, prefisso + ID),
                    valore(dati, prefisso + TESTO),
                    LocalDateTime.parse(valore(dati, prefisso + DATA)),
                    Mittente.valueOf(valore(dati, prefisso + MITTENTE))));
        }
        return roleplay;
    }
}
