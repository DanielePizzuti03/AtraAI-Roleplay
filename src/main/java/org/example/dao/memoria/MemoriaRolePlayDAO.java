package org.example.dao.memoria;

import org.example.dao.RolePlayDAO;
import org.example.model.Bot;
import org.example.model.Messaggio;
import org.example.model.Persona;
import org.example.model.RolePlay;

import java.util.List;
import java.util.Optional;

public class MemoriaRolePlayDAO extends MemoriaDAO<RolePlay> implements RolePlayDAO {
    private final MemoriaBotDAO botDAO;
    private final MemoriaPersonaDAO personaDAO;

    public MemoriaRolePlayDAO(MemoriaBotDAO botDAO, MemoriaPersonaDAO personaDAO) {
        super(RolePlay::getId);
        this.botDAO = botDAO;
        this.personaDAO = personaDAO;
    }

    @Override
    public Optional<RolePlay> trova(int id) {
        return super.trova(id).map(this::conDatiAggiornati);
    }

    @Override
    public List<RolePlay> trovaPerProprietario(int idProprietario) {
        return filtra(r -> r.getIdProprietario() == idProprietario).stream()
                .map(this::conDatiAggiornati)
                .toList();
    }

    /**
     * In memoria il roleplay tiene gli oggetti Bot e Persona di quando è stato salvato:
     * se nel frattempo sono stati modificati (e quindi sostituiti), si ricollegano quelli attuali.
     */
    private RolePlay conDatiAggiornati(RolePlay salvato) {
        Bot bot = botDAO.trova(salvato.getBot().getId()).orElse(salvato.getBot());
        Persona persona = personaDAO.trova(salvato.getPersona().getId()).orElse(salvato.getPersona());
        if (bot == salvato.getBot() && persona == salvato.getPersona()) {
            return salvato;
        }
        RolePlay aggiornato = new RolePlay(salvato.getId(), salvato.getIdProprietario(), bot, persona,
                salvato.getModello(), salvato.getDataCreazione());
        for (Messaggio messaggio : salvato.getConversazione().getMessaggi()) {
            aggiornato.getConversazione().carica(messaggio);
        }
        salva(aggiornato);
        return aggiornato;
    }
}
