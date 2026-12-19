package org.example.dao;

/**
 * Abstract Factory dei DAO: ogni sottoclasse crea la famiglia di DAO
 * per un tipo di persistenza (memoria, database, file system).
 * Quale usare lo decide {@link org.example.config.Configurazione} all'avvio.
 */
public abstract class DAOFactory {

    public abstract UserDAO getUserDAO();

    public abstract BotDAO getBotDAO();

    public abstract PersonaDAO getPersonaDAO();

    public abstract NotificaDAO getNotificaDAO();

    public abstract RolePlayDAO getRolePlayDAO();
}
