package com.babylon.service;

import com.babylon.dao.CartItemDao;
import com.babylon.dao.InventoryRecordDao;
import com.babylon.dao.OrderDao;
import com.babylon.dao.OrderItemDao;
import com.babylon.dao.PaymentDao;
import com.babylon.db.Db;
import com.babylon.model.CartItem;
import com.babylon.model.InventoryRecord;
import com.babylon.model.Order;
import com.babylon.model.OrderHistory;
import com.babylon.model.OrderItem;
import com.babylon.model.OrderStatus;
import com.babylon.model.Payment;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Place an order, cancel one that has not shipped, and read order history. */
public final class OrderService {

    private final OrderDao orders = new OrderDao();
    private final OrderItemDao items = new OrderItemDao();
    private final PaymentDao payments = new PaymentDao();
    private final CartItemDao carts = new CartItemDao();
    private final InventoryRecordDao inventory = new InventoryRecordDao();

    public int placeOrder(int userId, String paymentMethod, LocalDate arrivalDate) throws ServiceException {
        if (!"card".equals(paymentMethod) && !"paypal".equals(paymentMethod)) {
            throw new ServiceException("Payment method must be card or paypal.");
        }
        if (arrivalDate == null || arrivalDate.isBefore(LocalDate.now())) {
            throw new ServiceException("The arrival date must be today or later.");
        }

        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<CartItem> cart = carts.findByUser(conn, userId);
                if (cart.isEmpty()) {
                    throw new ServiceException("Your cart is empty.");
                }

                BigDecimal total = BigDecimal.ZERO;
                for (CartItem line : cart) {
                    InventoryRecord stock = inventory.findByBookId(conn, line.getBookId());
                    if (stock == null || stock.getInventoryQuantity() < line.getQuantity()) {
                        throw new ServiceException("Not enough copies are in stock.");
                    }
                    total = total.add(stock.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
                }

                Order order = new Order();
                order.setUserId(userId);
                order.setOrderDate(LocalDate.now());
                order.setArrivalDate(arrivalDate);
                order.setStatus(OrderStatus.PLACED);
                int orderId = orders.insert(conn, order);

                for (CartItem line : cart) {
                    InventoryRecord stock = inventory.findByBookId(conn, line.getBookId());
                    if (!inventory.addQuantity(conn, line.getBookId(), -line.getQuantity())) {
                        throw new ServiceException("Not enough copies are in stock.");
                    }
                    OrderItem item = new OrderItem();
                    item.setOrderId(orderId);
                    item.setBookId(line.getBookId());
                    item.setQuantity(line.getQuantity());
                    item.setPriceAtPurchase(stock.getPrice());
                    items.insert(conn, item);
                }

                Payment payment = new Payment();
                payment.setOrderId(orderId);
                payment.setPaymentMethod(paymentMethod);
                payment.setAmount(total);
                payment.setPaymentStatus("paid");
                payments.insert(conn, payment);
                carts.deleteByUser(conn, userId);
                conn.commit();
                return orderId;
            } catch (ServiceException e) {
                conn.rollback();
                throw e;
            } catch (SQLException e) {
                conn.rollback();
                throw new ServiceException("The order could not be placed.", e);
            }
        } catch (SQLException e) {
            throw new ServiceException("The order could not be placed.", e);
        }
    }

    public void cancel(int userId, int orderId) throws ServiceException {
        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (orders.cancelIfPlaced(conn, orderId, userId) != 1 || payments.refundForOrder(conn, orderId) != 1) {
                    throw new ServiceException("Only a placed order can be cancelled.");
                }
                for (OrderItem line : items.findByOrder(conn, orderId)) {
                    if (!inventory.addQuantity(conn, line.getBookId(), line.getQuantity())) {
                        throw new ServiceException("The order could not be cancelled.");
                    }
                }
                conn.commit();
            } catch (ServiceException e) {
                conn.rollback();
                throw e;
            } catch (SQLException e) {
                conn.rollback();
                throw new ServiceException("The order could not be cancelled.", e);
            }
        } catch (SQLException e) {
            throw new ServiceException("The order could not be cancelled.", e);
        }
    }

    public List<OrderHistory> history(int userId) throws ServiceException {
        return Connections.query(conn -> {
            List<OrderHistory> history = new ArrayList<>();
            for (Order order : orders.findByUser(conn, userId)) {
                OrderHistory row = new OrderHistory();
                row.setOrder(order);
                row.setPayment(payments.findByOrder(conn, order.getOrderId()));
                row.setLines(items.findLinesByOrder(conn, order.getOrderId()));
                history.add(row);
            }
            return history;
        });
    }

    public int countFor(int userId) throws ServiceException {
        return Connections.query(conn -> orders.countByUser(conn, userId));
    }

    public void markEnRoute(int orderId) throws ServiceException {
        try (Connection conn = Db.getConnection()) {
            if (orders.markEnRoute(conn, orderId) != 1) {
                throw new ServiceException("Only a placed order can be marked en route.");
            }
        } catch (SQLException e) {
            throw new ServiceException("The order status could not be changed.", e);
        }
    }

    public void markDelivered(int orderId, LocalDate actualArrival) throws ServiceException {
        if (actualArrival == null) {
            throw new ServiceException("The delivery date is required.");
        }
        try (Connection conn = Db.getConnection()) {
            if (orders.markDelivered(conn, orderId, actualArrival) != 1) {
                throw new ServiceException("Only an en route order can be marked delivered.");
            }
        } catch (SQLException e) {
            throw new ServiceException("The order status could not be changed.", e);
        }
    }
}
