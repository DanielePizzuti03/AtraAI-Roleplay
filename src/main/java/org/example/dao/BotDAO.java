package org.example.dao;

import org.example.exception.PersistenzaException;
import org.example.model.Bot;
import org.example.model.StatoBot;

import java.util.List;

public interface BotDAO extends CrudDAO<Bot> {

    List<Bot> trovaPerProprietario(int idProprietario) throws PersistenzaException;

    List<Bot> trovaPerStato(StatoBot stato) throws PersistenzaException;
}
