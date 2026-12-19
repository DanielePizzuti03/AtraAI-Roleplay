package org.example.applicativo;

import org.example.bean.NotificaBean;
import org.example.config.Configurazione;
import org.example.dao.DAOFactory;
import org.example.dao.NotificaDAO;
import org.example.exception.PersistenzaException;
import org.example.model.Notifica;

import java.util.Comparator;
import java.util.List;

/**
 * Cronologia delle comunicazioni mostrata nel profilo.
 */
public class NotificheController {
    private final NotificaDAO notificaDAO;

    public NotificheController() {
        this(Configurazione.getDAOFactory());
    }

    public NotificheController(DAOFactory factory) {
        this.notificaDAO = factory.getNotificaDAO();
    }

    /**
     * Le notifiche dell'utente, dalla più recente.
     */
    public List<NotificaBean> elencaNotifiche() throws PersistenzaException {
        return notificaDAO.trovaPerDestinatario(idUtente()).stream()
                .sorted(Comparator.comparing(Notifica::getData).reversed())
                .map(Conversioni::daNotifica)
                .toList();
    }

    public void segnaTutteLette() throws PersistenzaException {
        for (Notifica notifica : notificaDAO.trovaPerDestinatario(idUtente())) {
            if (!notifica.isLetta()) {
                notifica.segnaComeLetta();
                notificaDAO.salva(notifica);
            }
        }
    }

    private static int idUtente() {
        return Sessione.getInstance().getUtente().getId();
    }
}
