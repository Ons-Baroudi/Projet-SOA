package fr.insa.soa.inventory_service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/restock-requests")
public class RestockController {

    private final InventoryService service;

    public RestockController(InventoryService service) {
        this.service = service;
    }

    // POST /restock-requests : appelé par OrderService quand une commande passe en attente
    @PostMapping
    public ResponseEntity<List<RestockRequest>> create(@RequestBody RestockRequestBody body) {
        List<RestockRequest> created = service.createRestockRequests(body.orderId(), body.missing());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /restock-requests : ce qu'il faut réapprovisionner
    @GetMapping
    public List<RestockRequest> getAll() {
        return service.getAllRestockRequests();
    }
}