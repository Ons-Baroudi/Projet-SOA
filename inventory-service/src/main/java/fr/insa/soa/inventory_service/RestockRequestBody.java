package fr.insa.soa.inventory_service;

import java.util.List;

public record RestockRequestBody(Long orderId, List<MissingItem> missing) {}