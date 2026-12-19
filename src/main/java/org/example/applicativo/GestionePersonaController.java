package org.example.applicativo;

import org.example.bean.PersonaBean;
import org.example.config.Configurazione;
import org.example.dao.DAOFactory;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Persona;
import org.example.util.Orologio;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Casi d'uso della libreria Persona: le identità dell'utente non richiedono moderazione.
 */
public class GestionePersonaController {
    private final PersonaDAO personaDAO;
    private final RolePlayDAO rolePlayDAO;

    public GestionePersonaController() {
        this(Configurazione.getDAOFactory());
    }

    public GestionePersonaController(DAOFactory factory) {
        this.personaDAO = factory.getPersonaDAO();
        this.rolePlayDAO = factory.getRolePlayDAO();
    }

    public List<PersonaBean> elencaPersona() throws PersistenzaException {
        return personaDAO.trovaPerProprietario(idUtente()).stream()
                .sorted(Comparator.comparingInt(Persona::getId))
                .map(Conversioni::daPersona)
                .toList();
    }

    public PersonaBean caricaPersona(int idPersona) throws DatiNonValidiException, PersistenzaException {
        return Conversioni.daPersona(trovaPersonaDelUtente(idPersona));
    }

    public PersonaBean salvaPersona(PersonaBean dati) throws DatiNonValidiException, PersistenzaException {
        ValidatoreFoto.valida(dati.getFoto());

        Optional<Persona> salvato = dati.isNuova() ? Optional.empty() : Optional.of(trovaPersonaDelUtente(dati.getId()));
        int id = salvato.isPresent() ? dati.getId() : personaDAO.nuovoId();
        LocalDate dataCreazione = salvato.map(Persona::getDataCreazione).orElseGet(Orologio::oggi);
        Persona persona = new Persona(id, idUtente(), dati.getNome(), dati.getEta(), dati.getSesso(), dataCreazione);
        Conversioni.applicaSuPersona(dati, persona);
        persona.verificaLunghezze();
        personaDAO.salva(persona);
        return Conversioni.daPersona(persona);
    }

    /**
     * Un'identità usata in una chat non si può cancellare: la chat resterebbe senza interlocutore.
     */
    public void eliminaPersona(int idPersona) throws DatiNonValidiException, PersistenzaException {
        Persona persona = trovaPersonaDelUtente(idPersona);
        long chat = rolePlayDAO.trovaPerProprietario(idUtente()).stream()
                .filter(r -> r.getPersona().getId() == persona.getId())
                .count();
        if (chat > 0) {
            throw new DatiNonValidiException("L'identità '" + persona.getNome() + "' è usata in " + chat
                    + (chat == 1 ? " chat" : " chat diverse") + ": elimina prima quelle chat.");
        }
        personaDAO.elimina(persona.getId());
    }

    private Persona trovaPersonaDelUtente(int idPersona) throws DatiNonValidiException, PersistenzaException {
        Persona persona = personaDAO.trova(idPersona)
                .orElseThrow(() -> new DatiNonValidiException("La persona richiesta non esiste più."));
        if (persona.getIdProprietario() != idUtente()) {
            throw new DatiNonValidiException("La persona richiesta non appartiene al tuo account.");
        }
        return persona;
    }

    private static int idUtente() {
        return Sessione.getInstance().getUtente().getId();
    }
}
