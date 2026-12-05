package com.babylon.service;

import com.babylon.dao.CartItemDao;
import com.babylon.dao.InventoryRecordDao;
import com.babylon.db.Db;
import com.babylon.model.CartItem;
import com.babylon.model.CartLine;
import com.babylon.model.InventoryRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Add, change, and remove cart lines for one member. */
public final class CartService {

    private final CartItemDao carts = new CartItemDao();
    private final InventoryRecordDao inventory = new InventoryRecordDao();

    public List<CartLine> list(int userId) throws ServiceException {
        return Connections.query(conn -> carts.findLinesByUser(conn, userId));
    }

    public void add(int userId, int bookId, int quantity) throws ServiceException {
        if (quantity < 1) {
            throw new ServiceException("Quantity must be at least 1.");
        }
        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                InventoryRecord stock = inventory.findByBookId(conn, bookId);
                if (stock == null) {
                    throw new ServiceException("That book is not in the catalog.");
                }
                CartItem existing = carts.findByUserAndBook(conn, userId, bookId);
                int nextQuantity = quantity + (existing == null ? 0 : existing.getQuantity());
                if (nextQuantity > stock.getInventoryQuantity()) {
                    throw new ServiceException("Not enough copies are in stock.");
                }
                if (existing == null) {
                    CartItem item = new CartItem();
                    item.setUserId(userId);
                    item.setBookId(bookId);
                    item.setQuantity(quantity);
                    carts.insert(conn, item);
                } else {
                    carts.updateQuantity(conn, existing.getCartItemId(), userId, nextQuantity);
                }
                conn.commit();
            } catch (ServiceException e) {
                conn.rollback();
                throw e;
            } catch (SQLException e) {
                conn.rollback();
                throw new ServiceException("The cart could not be updated.", e);
            }
        } catch (SQLException e) {
            throw new ServiceException("The cart could not be updated.", e);
        }
    }

    public void updateQuantity(int userId, int cartItemId, int quantity) throws ServiceException {
        if (quantity < 1) {
            throw new ServiceException("Quantity must be at least 1.");
        }
        try (Connection conn = Db.getConnection()) {
            CartItem item = carts.findById(conn, cartItemId);
            if (item == null || item.getUserId() != userId) {
                throw new ServiceException("That cart item does not exist.");
            }
            InventoryRecord stock = inventory.findByBookId(conn, item.getBookId());
            if (stock == null || quantity > stock.getInventoryQuantity()) {
                throw new ServiceException("Not enough copies are in stock.");
            }
            carts.updateQuantity(conn, cartItemId, userId, quantity);
        } catch (SQLException e) {
            throw new ServiceException("The cart could not be updated.", e);
        }
    }

    /** Removes one cart line and returns what it held, so the page can offer to put it back. */
    public CartItem remove(int userId, int cartItemId) throws ServiceException {
        try (Connection conn = Db.getConnection()) {
            CartItem item = carts.findById(conn, cartItemId);
            if (item == null || item.getUserId() != userId
                    || carts.deleteForUser(conn, cartItemId, userId) == 0) {
                throw new ServiceException("That cart item does not exist.");
            }
            return item;
        } catch (SQLException e) {
            throw new ServiceException("The cart item could not be removed.", e);
        }
    }
}
