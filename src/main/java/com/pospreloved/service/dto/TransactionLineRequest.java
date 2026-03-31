package com.pospreloved.service.dto;

public class TransactionLineRequest {
    private Long itemId;
    private int qty;

    public TransactionLineRequest() {}

    public TransactionLineRequest(Long itemId, int qty) {
        this.itemId = itemId;
        this.qty = qty;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }
}
