package org.example.dao.memoria;

import org.example.dao.PersonaDAO;
import org.example.model.Persona;

import java.util.List;

public class MemoriaPersonaDAO extends MemoriaDAO<Persona> implements PersonaDAO {

    public MemoriaPersonaDAO() {
        super(Persona::getId);
    }

    @Override
    public List<Persona> trovaPerProprietario(int idProprietario) {
        return filtra(p -> p.getIdProprietario() == idProprietario);
    }
}
