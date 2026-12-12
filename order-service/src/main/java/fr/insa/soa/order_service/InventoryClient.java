package fr.insa.soa.order_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(@Value("${inventory.url}") String inventoryUrl) {
        this.restClient = RestClient.create(inventoryUrl);
    }

    public ReservationResponse reserve(ReservationRequest request) {
        return restClient.post()
                .uri("/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange((req, res) -> res.bodyTo(ReservationResponse.class));
    }

    public void createRestockRequests(RestockRequestBody body) {
        restClient.post()
                .uri("/restock-requests")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }
}