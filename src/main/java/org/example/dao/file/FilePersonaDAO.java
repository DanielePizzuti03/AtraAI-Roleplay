package org.example.dao.file;

import org.example.dao.PersonaDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.Persona;

import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public class FilePersonaDAO extends FileDAO<Persona> implements PersonaDAO {
    private static final String GUSTI_PIACE = "gustiPiace";
    private static final String GUSTI_NON_PIACE = "gustiNonPiace";

    public FilePersonaDAO(Path cartella) {
        super(cartella, "persona", Persona::getId);
    }

    @Override
    public List<Persona> trovaPerProprietario(int idProprietario) throws PersistenzaException {
        return filtra(p -> p.getIdProprietario() == idProprietario);
    }

    @Override
    protected Properties converti(Persona persona) {
        Properties dati = ProprietaEntita.scrivi(persona);
        dati.setProperty(GUSTI_PIACE, persona.getGustiPiace());
        dati.setProperty(GUSTI_NON_PIACE, persona.getGustiNonPiace());
        return dati;
    }

    @Override
    protected Persona ricostruisci(Properties dati) throws DatiNonValidiException {
        Persona persona = new Persona(
                ProprietaEntita.leggiId(dati),
                ProprietaEntita.leggiProprietario(dati),
                ProprietaEntita.leggiNome(dati),
                ProprietaEntita.leggiEta(dati),
                ProprietaEntita.leggiSesso(dati),
                ProprietaEntita.leggiDataCreazione(dati));
        ProprietaEntita.leggi(dati, persona);
        persona.setGustiPiace(dati.getProperty(GUSTI_PIACE, ""));
        persona.setGustiNonPiace(dati.getProperty(GUSTI_NON_PIACE, ""));
        return persona;
    }
}
