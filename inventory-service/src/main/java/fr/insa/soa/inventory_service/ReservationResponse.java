package fr.insa.soa.inventory_service;

import java.util.List;

public record ReservationResponse(boolean reserved, List<MissingItem> missingItem) {

}
