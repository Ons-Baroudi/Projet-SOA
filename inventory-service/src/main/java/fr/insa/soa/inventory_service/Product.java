package fr.insa.soa.inventory_service;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   
    private Long id;
    private String name;
    private Double price;
    private int quantity;

    protected Product() {}

    // Plus d'id en paramètre : c'est la base qui le génère
    public Product(String name, Double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    @Override   
    public String toString() {
 
        return String.format("Product[id=%d, name='%s', price=%.2f, quantity=%d]",
                id, name, price, quantity);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {       
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {  
        this.quantity = quantity;
    }
}