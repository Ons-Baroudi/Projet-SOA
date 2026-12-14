package fr.insa.soa.inventory_service;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class ProductController {
	

	private final InventoryService service; 
	ProductController(InventoryService service){
		this.service=service; 
		
	}
	
	  @GetMapping("/products")
	  List<Product> all() {
	    return service.getAllProducts();
	  }
	  
	  @PostMapping("/products")
	  Product newProduct(@RequestBody Product newProduct) {
	    return service.createProduct(newProduct);
	  }
	  
	  @GetMapping("/products/{id}")
	  ResponseEntity<Product> one(@PathVariable Long id) {
	      return service.getProduct(id)
	              .map(ResponseEntity::ok)
	              .orElse(ResponseEntity.notFound().build());
	  }
	  
	  @PutMapping("/products/{id}")
	  ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product newProduct) {
	      return service.updateProduct(id, newProduct)
	              .map(ResponseEntity::ok)
	              .orElse(ResponseEntity.notFound().build());
	  }
	  @DeleteMapping("/products/{id}")
	   ResponseEntity<Void> deleteProduct(@PathVariable Long id) { 
		  if (!service.deleteProduct(id)) {
		        return ResponseEntity.notFound().build();
		    }
	    
	    return ResponseEntity.noContent().build();
	  }

	  
	  
	
	
	
	
}
