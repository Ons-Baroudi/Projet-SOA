package fr.insa.soa.inventory_service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
public class InventoryService {

    private final ProductRepository repository;

   

    private final RestockRequestRepository restockRepository;

    public InventoryService(ProductRepository repository, RestockRequestRepository restockRepository) {
        this.repository = repository;
        this.restockRepository = restockRepository;
    }
    
    
 // Une ligne en base par produit manquant
    public List<RestockRequest> createRestockRequests(Long orderId, List<MissingItem> missing) {
        List<RestockRequest> created = new ArrayList<>();
        for (MissingItem item : missing) {
            RestockRequest request = new RestockRequest(orderId, item.productId(), item.missingQuantity());
            created.add(restockRepository.save(request));
        }
        return created;
    }

    // Toutes les demandes en attente
    public List<RestockRequest> getAllRestockRequests() {
        return restockRepository.findAll();
    } 
   public List<Product> getAllProducts(){
	   
	   return repository.findAll();
   }
    
    public Optional<Product> getProduct(Long id){
    	return repository.findById(id);	
    }
    
   
    public Product createProduct(Product p) {
        return repository.save(p);
    }
    
    public Optional<Product> updateProduct(Long id, Product p) {
    
        Optional<Product> existing = repository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Product product = existing.get();
        product.setName(p.getName());
        product.setPrice(p.getPrice());
        product.setQuantity(p.getQuantity());
        return Optional.of(repository.save(product));
    }
   
    public boolean deleteProduct(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
    @Transactional
    public ReservationResponse reserve(List<ReservationItem> items) {
        List<MissingItem> missing = new ArrayList<>();      // la liste des manques, vide au départ

        // 1. Vérifier TOUTES les lignes, sans rien modifier
        for (ReservationItem item : items) {
            Optional<Product> product = repository.findById(item.productId());
            int available = product.isPresent() ? product.get().getQuantity() : 0;   // produit inconnu = stock 0
            if (available < item.quantity()) {
                missing.add(new MissingItem(item.productId(), item.quantity() - available));
            }
        }

        // 2. S'il manque quelque chose : on ne touche à rien
        if (!missing.isEmpty()) {
            return new ReservationResponse(false, missing);
        }

        // 3. Tout est disponible : on décrémente chaque produit
        for (ReservationItem item : items) {
            Product product = repository.findById(item.productId()).get();
            product.setQuantity(product.getQuantity() - item.quantity());
            repository.save(product);
        }
        return new ReservationResponse(true, List.of());   // List.of() = liste vide
    }
    
}