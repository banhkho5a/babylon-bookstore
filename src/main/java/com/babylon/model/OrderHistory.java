package com.babylon.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** An order, its payment, and its lines. Built by the service, not stored as one table. */
public class OrderHistory {

    private Order order;
    private Payment payment;
    private List<OrderLine> lines = new ArrayList<>();

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public void setLines(List<OrderLine> lines) {
        this.lines = lines;
    }

    /** Copies across every line of the order. */
    public int getCopies() {
        int copies = 0;
        for (OrderLine line : lines) {
            copies += line.getQuantity();
        }
        return copies;
    }

    /** Sum of the line totals at the purchase price. */
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            total = total.add(line.getLineTotal());
        }
        return total;
    }
}
