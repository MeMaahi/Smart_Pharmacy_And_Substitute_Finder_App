package service;

import model.User;
import exception.InvalidInputException;

public class UserService implements UserOperations {

    // Validate user registration details
    @Override
    public void validateUser(User user) throws InvalidInputException {

        if (user == null) {
            throw new InvalidInputException("User information cannot be empty.");
        }

        String username = user.getUsername();
        String password = user.getPassword();

        // Username validation
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Username cannot be empty.");
        }

        if (username.length() < 5) {
            throw new InvalidInputException(
                    "Username must contain at least 5 characters."
            );
        }

        // Password validation
        if (password == null || password.length() < 8) {
            throw new InvalidInputException(
                    "Password must contain at least 8 characters."
            );
        }

        // Check whether password contains a digit
        boolean hasDigit = false;

        for (int i = 0; i < password.length(); i++) {

            if (Character.isDigit(password.charAt(i))) {
                hasDigit = true;
                break;
            }
        }

        if (!hasDigit) {
            throw new InvalidInputException(
                    "Password must contain at least one digit."
            );
        }
    }

    // Login operation
    @Override
    public boolean login(User user, String username, String password)
            throws InvalidInputException {

        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Login username cannot be empty.");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new InvalidInputException("Login password cannot be empty.");
        }

        if (user.getUsername().equals(username)
                && user.getPassword().equals(password)) {

            return true;
        }

        return false;
    }
}
