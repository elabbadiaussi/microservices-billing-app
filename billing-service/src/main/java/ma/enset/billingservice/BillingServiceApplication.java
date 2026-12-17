package ma.enset.billingservice;

import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.entities.ProductItem;
import ma.enset.billingservice.repository.BillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
@EnableFeignClients
public class BillingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }

    /** Factures d'exemple pour les clients et les produits d'exemple des deux autres services. */
    @Bean
    CommandLineRunner sampleData(BillRepository repository) {
        return args -> repository.saveAll(List.of(
                new Bill(LocalDate.now().minusDays(2), 1L, List.of(
                        new ProductItem(1L, new BigDecimal("3200"), 1),
                        new ProductItem(2L, new BigDecimal("1299"), 2))),
                new Bill(LocalDate.now(), 2L, List.of(
                        new ProductItem(3L, new BigDecimal("5400"), 1)))));
    }
}
