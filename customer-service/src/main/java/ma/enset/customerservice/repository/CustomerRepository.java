package ma.enset.customerservice.repository;

import ma.enset.customerservice.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

/** Spring Data REST crée l'API /api/customers à partir de ce repository. */
@RepositoryRestResource
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
