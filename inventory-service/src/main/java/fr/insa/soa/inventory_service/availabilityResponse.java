package fr.insa.soa.inventory_service;

public record availabilityResponse(Long productId, String name, int quantity, String status, String message) {

}
