package fr.insa.soa.inventory_service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReservationController {

    private final InventoryService service;

    public ReservationController(InventoryService service) {
        this.service = service;
    }

    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponse> reserve(@RequestBody ReservationRequest request) {
        ReservationResponse response = service.reserve(request.items());
        if (response.reserved()) {
            return ResponseEntity.ok(response);                                  // 200 : réservé
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);       // 409 : manquants
    }
}