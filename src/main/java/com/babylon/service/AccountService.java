package com.babylon.service;

import com.babylon.dao.UserDao;
import com.babylon.db.Db;
import com.babylon.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.SQLException;

/** Register, log in, and profile updates. */
public final class AccountService {

    private final UserDao users = new UserDao();

    public User register(String firstName, String lastName, String address, String email, String password)
            throws ServiceException {
        String first = required(firstName, "First name");
        String last = required(lastName, "Last name");
        String home = required(address, "Address");
        String mail = required(email, "Email");
        if (password == null || password.length() < 8) {
            throw new ServiceException("Password must be at least 8 characters.");
        }

        try (Connection conn = Db.getConnection()) {
            if (users.findByEmail(conn, mail) != null) {
                throw new ServiceException("An account with that email already exists.");
            }
            User user = new User();
            user.setFirstName(first);
            user.setLastName(last);
            user.setAddress(home);
            user.setEmailAddress(mail);
            user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
            users.insert(conn, user);
            user.setPasswordHash("");
            return user;
        } catch (SQLException e) {
            throw new ServiceException("The account could not be created.", e);
        }
    }

    public User login(String email, String password) throws ServiceException {
        String mail = required(email, "Email");
        if (password == null || password.isBlank()) {
            throw new ServiceException("Email or password is incorrect.");
        }
        User user = Connections.query(conn -> users.findByEmail(conn, mail));
        if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new ServiceException("Email or password is incorrect.");
        }
        user.setPasswordHash("");
        return user;
    }

    public User updateProfile(int userId, String firstName, String lastName, String address) throws ServiceException {
        String first = required(firstName, "First name");
        String last = required(lastName, "Last name");
        String home = required(address, "Address");
        try (Connection conn = Db.getConnection()) {
            User user = users.findById(conn, userId);
            if (user == null) {
                throw new ServiceException("That account does not exist.");
            }
            users.updateProfile(conn, userId, first, last, home);
            user.setFirstName(first);
            user.setLastName(last);
            user.setAddress(home);
            user.setPasswordHash("");
            return user;
        } catch (SQLException e) {
            throw new ServiceException("The profile could not be updated.", e);
        }
    }

    public User findById(int userId) throws ServiceException {
        User user = Connections.query(conn -> users.findById(conn, userId));
        if (user != null) {
            user.setPasswordHash("");
        }
        return user;
    }

    private static String required(String value, String label) throws ServiceException {
        if (value == null || value.isBlank()) {
            throw new ServiceException(label + " is required.");
        }
        return value.trim();
    }
}
