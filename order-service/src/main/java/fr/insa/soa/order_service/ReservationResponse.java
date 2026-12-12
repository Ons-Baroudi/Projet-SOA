package fr.insa.soa.order_service;

import java.util.List;

public record ReservationResponse(boolean reserved, List<MissingItem> missing) {}