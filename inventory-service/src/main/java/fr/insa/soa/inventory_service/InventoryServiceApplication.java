package fr.insa.soa.inventory_service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryServiceApplication {
	@Bean 
	public CommandLineRunner initData(ProductRepository repository) {
		return (args) -> {
   repository.save(new  Product("Robe", 69.99 , 20)); 
   repository.save(new Product("Jupe", 49.99 , 15)); 
   repository.save(new Product("Pull en Mérinos", 39.99 , 25)) ;
	};}
	public static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

}
