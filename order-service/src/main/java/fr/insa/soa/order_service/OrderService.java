package fr.insa.soa.order_service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

       
@Service
public class OrderService {

    private final OrderRepository repository;
    private final InventoryClient inventoryClient;
    private final CustomerService customerService;


    public OrderService(OrderRepository repository, InventoryClient inventoryClient,CustomerService customerService) {
        this.repository = repository;
        this.inventoryClient = inventoryClient;
        this.customerService = customerService;

    }

    public Order createOrder(CreateOrderRequest request) {
    	  // 0. Le client doit exister, sinon on refuse AVANT de toucher au stock
        if (!customerService.exists(request.customerId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client inconnu : " + request.customerId());
        }
    	// 1. Transformer les lignes de commande en lignes de réservation
        List<ReservationItem> items = request.lines().stream()
                .map(l -> new ReservationItem(l.productId(), l.quantity()))
                .toList();

        // 2. Demander à InventoryService de réserver le stock
        ReservationResponse reservation = inventoryClient.reserve(new ReservationRequest(items));

        // 3. Créer la commande avec le statut correspondant à la réponse
        List<OrderLine> lines = request.lines().stream()
                .map(l -> new OrderLine(l.productId(), l.quantity()))
                .toList();
        Order order = new Order(request.customerId(), lines);
        order.setStatus(reservation.reserved() ? OrderStatus.CONFIRMEE : OrderStatus.EN_ATTENTE_APPRO);

        // 4. L'enregistrer dans SA base (c'est ce qui lui donne son id)
        Order saved = repository.save(order);

        // 5. Si stock insuffisant : prévenir InventoryService avec l'id de la commande
        if (!reservation.reserved()) {
            inventoryClient.createRestockRequests(new RestockRequestBody(saved.getId(), reservation.missing()));
        }
        return saved;
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    public Optional<Order> getOrder(Long id) {
        return repository.findById(id);
    }
    
    public Optional<Order> updateStatus(Long id, OrderStatus status) {
        Optional<Order> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Order order = existing.get();
        order.setStatus(status);
        return Optional.of(repository.save(order));
    }

    public boolean deleteOrder(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}