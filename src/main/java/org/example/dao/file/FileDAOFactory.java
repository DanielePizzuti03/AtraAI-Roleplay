package org.example.dao.file;

import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.NotificaDAO;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.dao.UserDAO;

import java.nio.file.Path;

/**
 * Versione full su file system: una sottocartella per ogni tipo di dato.
 */
public class FileDAOFactory extends DAOFactory {
    private final UserDAO userDAO;
    private final BotDAO botDAO;
    private final PersonaDAO personaDAO;
    private final NotificaDAO notificaDAO;
    private final RolePlayDAO rolePlayDAO;

    public FileDAOFactory(Path cartella) {
        this.userDAO = new FileUserDAO(cartella.resolve("utenti"));
        this.botDAO = new FileBotDAO(cartella.resolve("bot"));
        this.personaDAO = new FilePersonaDAO(cartella.resolve("persona"));
        this.notificaDAO = new FileNotificaDAO(cartella.resolve("notifiche"));
        this.rolePlayDAO = new FileRolePlayDAO(cartella.resolve("roleplay"), botDAO, personaDAO);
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
