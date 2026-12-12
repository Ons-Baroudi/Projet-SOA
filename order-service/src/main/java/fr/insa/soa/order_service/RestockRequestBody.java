package fr.insa.soa.order_service;

import java.util.List;

public record RestockRequestBody(Long orderId, List<MissingItem> missing) {}