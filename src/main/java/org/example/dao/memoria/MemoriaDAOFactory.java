package org.example.dao.memoria;

import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.NotificaDAO;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.dao.UserDAO;

/**
 * Versione demo: i DAO vengono creati una sola volta, così i dati
 * restano condivisi tra le schermate finché l'applicazione è aperta.
 */
public class MemoriaDAOFactory extends DAOFactory {
    private final UserDAO userDAO = new MemoriaUserDAO();
    private final MemoriaBotDAO botDAO = new MemoriaBotDAO();
    private final MemoriaPersonaDAO personaDAO = new MemoriaPersonaDAO();
    private final NotificaDAO notificaDAO = new MemoriaNotificaDAO();
    private final RolePlayDAO rolePlayDAO = new MemoriaRolePlayDAO(botDAO, personaDAO);

    @Override
    public UserDAO getUserDAO() { return userDAO; }

    @Override
    public BotDAO getBotDAO() { return botDAO; }

    @Override
    public PersonaDAO getPersonaDAO() { return personaDAO; }

    @Override
    public NotificaDAO getNotificaDAO() { return notificaDAO; }

    @Override
    public RolePlayDAO getRolePlayDAO() { return rolePlayDAO; }
}
