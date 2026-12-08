package fr.insa.soa.inventory_service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final ProductRepository repository;

    public InventoryService(ProductRepository repository) {
        this.repository = repository;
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
   
    public Boolean deleteProduct(Long id) {
    	if(repository.findById(id)== null) {
    		return false ;
    	} else {
    	
    	repository.deleteById(id)
    	;
    	return true ;
    			}
    }
}