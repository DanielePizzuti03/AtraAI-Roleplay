package org.example.dao.memoria;

import org.example.dao.NotificaDAO;
import org.example.model.Notifica;

import java.util.List;

public class MemoriaNotificaDAO extends MemoriaDAO<Notifica> implements NotificaDAO {

    public MemoriaNotificaDAO() {
        super(Notifica::getId);
    }

    @Override
    public List<Notifica> trovaPerDestinatario(int idDestinatario) {
        return filtra(n -> n.getIdDestinatario() == idDestinatario);
    }
}
