package fr.insa.soa.inventory_service;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class RestockRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;          // la commande qui attend (id venant d'OrderService)
    private Long productId;        // le produit qui manque
    private int missingQuantity;   // combien il en manque
    private LocalDateTime createdAt;

    protected RestockRequest() {}

    // ni id (généré par la base) ni date (remplie ici)
    public RestockRequest(Long orderId, Long productId, int missingQuantity) {
        this.orderId = orderId;
        this.productId = productId;
        this.missingQuantity = missingQuantity;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getProductId() {
        return productId;
    }

    public int getMissingQuantity() {
        return missingQuantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}