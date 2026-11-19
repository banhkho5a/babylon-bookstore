package com.babylon.service;

import com.babylon.db.Db;

import java.sql.Connection;
import java.sql.SQLException;

/** Opens a connection for a single-statement service call. */
final class Connections {

    @FunctionalInterface
    interface Query<T> {
        T run(Connection conn) throws SQLException, ServiceException;
    }

    static <T> T query(Query<T> query) throws ServiceException {
        try (Connection conn = Db.getConnection()) {
            return query.run(conn);
        } catch (SQLException e) {
            throw new ServiceException("The database could not complete that request.", e);
        }
    }

    private Connections() {
    }
}
