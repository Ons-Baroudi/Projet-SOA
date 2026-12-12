package fr.insa.soa.order_service;

public record OrderLineRequest(Long productId, int quantity) {}