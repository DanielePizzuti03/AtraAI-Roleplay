package org.example.dao.memoria;

import org.example.dao.BotDAO;
import org.example.model.Bot;
import org.example.model.StatoBot;

import java.util.List;

public class MemoriaBotDAO extends MemoriaDAO<Bot> implements BotDAO {

    public MemoriaBotDAO() {
        super(Bot::getId);
    }

    @Override
    public List<Bot> trovaPerProprietario(int idProprietario) {
        return filtra(b -> b.getIdProprietario() == idProprietario);
    }

    @Override
    public List<Bot> trovaPerStato(StatoBot stato) {
        return filtra(b -> b.getStato() == stato);
    }
}
