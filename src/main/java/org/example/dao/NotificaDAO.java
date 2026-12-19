package org.example.dao;

import org.example.exception.PersistenzaException;
import org.example.model.Notifica;

import java.util.List;

public interface NotificaDAO extends CrudDAO<Notifica> {

    List<Notifica> trovaPerDestinatario(int idDestinatario) throws PersistenzaException;
}
