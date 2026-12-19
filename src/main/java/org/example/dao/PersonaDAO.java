package org.example.dao;

import org.example.exception.PersistenzaException;
import org.example.model.Persona;

import java.util.List;

public interface PersonaDAO extends CrudDAO<Persona> {

    List<Persona> trovaPerProprietario(int idProprietario) throws PersistenzaException;
}
