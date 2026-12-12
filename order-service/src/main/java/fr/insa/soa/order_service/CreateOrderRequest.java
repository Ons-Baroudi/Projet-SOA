package fr.insa.soa.order_service;

import java.util.List;

public record CreateOrderRequest(Long customerId, List<OrderLineRequest> lines) {}