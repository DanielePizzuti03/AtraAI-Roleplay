package org.example.dao;

import org.example.exception.PersistenzaException;
import org.example.model.RolePlay;

import java.util.List;

/**
 * Salva ogni roleplay insieme ai suoi messaggi. Ricaricandolo, bot e persona
 * vengono letti dai rispettivi DAO, così la chat vede sempre la loro versione aggiornata.
 */
public interface RolePlayDAO extends CrudDAO<RolePlay> {

    List<RolePlay> trovaPerProprietario(int idProprietario) throws PersistenzaException;
}
