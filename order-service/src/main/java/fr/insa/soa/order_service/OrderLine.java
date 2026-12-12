package fr.insa.soa.order_service;

import jakarta.persistence.Embeddable;

@Embeddable
public class OrderLine {

    private Long productId;
    private int quantity;

    protected OrderLine() {}

    public OrderLine(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}