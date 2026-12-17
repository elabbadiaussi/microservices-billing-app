package ma.enset.customerservice;

import ma.enset.customerservice.entities.Customer;
import ma.enset.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner sampleData(CustomerRepository repository) {
        return args -> repository.saveAll(List.of(
                new Customer("Mohamed", "mohamed@gmail.com"),
                new Customer("Imane", "imane@gmail.com"),
                new Customer("Yassine", "yassine@gmail.com")));
    }
}
