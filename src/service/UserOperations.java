package service;

import model.User;
import exception.InvalidInputException;

public interface UserOperations {

    void validateUser(User user) throws InvalidInputException;

    boolean login(User user, String username, String password)
            throws InvalidInputException;
}
