package org.example.dao.jdbc;

import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.NotificaDAO;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.dao.UserDAO;

import java.nio.file.Path;

/**
 * Versione full su database: tutti i DAO condividono lo stesso file SQLite.
 */
public class JdbcDAOFactory extends DAOFactory {
    private final UserDAO userDAO;
    private final BotDAO botDAO;
    private final PersonaDAO personaDAO;
    private final NotificaDAO notificaDAO;
    private final RolePlayDAO rolePlayDAO;

    public JdbcDAOFactory(Path cartellaDati) {
        ConnessioneDB db = new ConnessioneDB(cartellaDati);
        this.userDAO = new JdbcUserDAO(db);
        this.botDAO = new JdbcBotDAO(db);
        this.personaDAO = new JdbcPersonaDAO(db);
        this.notificaDAO = new JdbcNotificaDAO(db);
        this.rolePlayDAO = new JdbcRolePlayDAO(db, botDAO, personaDAO);
    }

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
