package fr.insa.soa.order_service;

public record MissingItem(Long productId, int missingQuantity) {}