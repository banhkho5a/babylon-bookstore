package com.babylon.model;

import java.math.BigDecimal;

/** One row of the InventoryRecord table. One row per book. */
public class InventoryRecord {

    private int inventoryRecordId;
    private int bookId;
    private BigDecimal price;
    private int inventoryQuantity;

    public int getInventoryRecordId() {
        return inventoryRecordId;
    }

    public void setInventoryRecordId(int inventoryRecordId) {
        this.inventoryRecordId = inventoryRecordId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getInventoryQuantity() {
        return inventoryQuantity;
    }

    public void setInventoryQuantity(int inventoryQuantity) {
        this.inventoryQuantity = inventoryQuantity;
    }
}
