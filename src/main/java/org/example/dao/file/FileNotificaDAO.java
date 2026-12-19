package org.example.dao.file;

import org.example.dao.NotificaDAO;
import org.example.exception.PersistenzaException;
import org.example.model.Notifica;
import org.example.model.TipoNotifica;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

public class FileNotificaDAO extends FileDAO<Notifica> implements NotificaDAO {
    private static final String ID = "id";
    private static final String DESTINATARIO = "idDestinatario";
    private static final String BOT = "idBot";
    private static final String TIPO = "tipo";
    private static final String TESTO = "testo";
    private static final String DATA = "data";
    private static final String LETTA = "letta";

    public FileNotificaDAO(Path cartella) {
        super(cartella, "notifiche", Notifica::getId);
    }

    @Override
    public List<Notifica> trovaPerDestinatario(int idDestinatario) throws PersistenzaException {
        return filtra(n -> n.getIdDestinatario() == idDestinatario);
    }

    @Override
    protected Properties converti(Notifica notifica) {
        Properties dati = new Properties();
        dati.setProperty(ID, String.valueOf(notifica.getId()));
        dati.setProperty(DESTINATARIO, String.valueOf(notifica.getIdDestinatario()));
        dati.setProperty(BOT, String.valueOf(notifica.getIdBot()));
        dati.setProperty(TIPO, notifica.getTipo().name());
        dati.setProperty(TESTO, notifica.getTesto());
        dati.setProperty(DATA, notifica.getData().toString());
        dati.setProperty(LETTA, String.valueOf(notifica.isLetta()));
        return dati;
    }

    @Override
    protected Notifica ricostruisci(Properties dati) {
        Notifica notifica = new Notifica(
                intero(dati, ID),
                intero(dati, DESTINATARIO),
                intero(dati, BOT),
                TipoNotifica.valueOf(valore(dati, TIPO)),
                valore(dati, TESTO),
                LocalDateTime.parse(valore(dati, DATA)));
        if (Boolean.parseBoolean(dati.getProperty(LETTA))) {
            notifica.segnaComeLetta();
        }
        return notifica;
    }
}
