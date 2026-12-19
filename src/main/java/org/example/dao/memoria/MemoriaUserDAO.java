package org.example.dao.memoria;

import org.example.dao.UserDAO;
import org.example.model.User;

import java.util.List;
import java.util.Optional;

public class MemoriaUserDAO extends MemoriaDAO<User> implements UserDAO {

    public MemoriaUserDAO() {
        super(User::getId);
    }

    @Override
    public Optional<User> trovaPerUsername(String username) {
        return filtra(u -> u.getUsername().equalsIgnoreCase(username)).stream().findFirst();
    }

    @Override
    public List<User> trovaAmministratori() {
        return filtra(User::isAmministratore);
    }
}
