package ma.enset.inventoryservice;

import ma.enset.inventoryservice.entities.Product;
import ma.enset.inventoryservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner sampleData(ProductRepository repository) {
        return args -> repository.saveAll(List.of(
                new Product("Ordinateur", new BigDecimal("3200"), 11),
                new Product("Imprimante", new BigDecimal("1299"), 10),
                new Product("Smartphone", new BigDecimal("5400"), 8)));
    }
}
