package org.example.cli;

import org.example.applicativo.GestionePersonaController;
import org.example.bean.PersonaBean;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.LimiteTesto;

import java.util.List;

/**
 * Libreria delle identità (Persona) della CLI: non passano dalla moderazione.
 */
final class LibreriaPersonaCli extends LibreriaCli<PersonaBean> {
    private final GestionePersonaController gestione = new GestionePersonaController();

    LibreriaPersonaCli(Terminale terminale) {
        super(terminale, "Le tue identità");
    }

    @Override
    protected List<PersonaBean> elenca() throws PersistenzaException {
        return gestione.elencaPersona();
    }

    @Override
    protected PersonaBean nuova() {
        return new PersonaBean();
    }

    @Override
    protected String descrivi(PersonaBean persona) {
        return persona.getNome() + ", " + persona.getEta() + " anni";
    }

    @Override
    protected void compilaAltriCampi(PersonaBean persona) {
        persona.setGustiPiace(chiedi(LimiteTesto.GUSTI_PIACE, persona.getGustiPiace()));
        persona.setGustiNonPiace(chiedi(LimiteTesto.GUSTI_NON_PIACE, persona.getGustiNonPiace()));
    }

    @Override
    protected void salva(PersonaBean persona) throws DatiNonValidiException, PersistenzaException {
        gestione.salvaPersona(persona);
        terminale.scrivi("Identità salvata.");
    }

    @Override
    protected void elimina(int id) throws DatiNonValidiException, PersistenzaException {
        gestione.eliminaPersona(id);
    }
}
