package fr.insa.soa.order_service;

import java.util.List;

public record ReservationRequest(List<ReservationItem> items) {}