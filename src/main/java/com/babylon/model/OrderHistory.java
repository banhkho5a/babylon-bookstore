package com.babylon.model;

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
}
