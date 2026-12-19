package org.example.dao;

import org.example.exception.PersistenzaException;

import java.util.Optional;

/**
 * Operazioni comuni a tutti i DAO, indipendenti da dove vengono salvati i dati.
 */
public interface CrudDAO<T> {

    int nuovoId() throws PersistenzaException;

    /**
     * Inserisce l'elemento se non esiste, altrimenti lo aggiorna.
     */
    void salva(T elemento) throws PersistenzaException;

    Optional<T> trova(int id) throws PersistenzaException;

    void elimina(int id) throws PersistenzaException;
}
