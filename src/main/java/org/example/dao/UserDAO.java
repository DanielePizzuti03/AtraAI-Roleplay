package org.example.dao;

import org.example.exception.PersistenzaException;
import org.example.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDAO extends CrudDAO<User> {

    Optional<User> trovaPerUsername(String username) throws PersistenzaException;

    List<User> trovaAmministratori() throws PersistenzaException;
}
