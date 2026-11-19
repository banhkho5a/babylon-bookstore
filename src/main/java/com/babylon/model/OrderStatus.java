package com.babylon.model;

/** Values allowed by Orders.status. */
public final class OrderStatus {

    public static final String PLACED = "Placed";
    public static final String EN_ROUTE = "En route";
    public static final String DELIVERED = "Delivered";
    public static final String CANCELLED = "Cancelled";

    private OrderStatus() {
    }
}
