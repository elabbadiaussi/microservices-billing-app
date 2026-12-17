package ma.enset.inventoryservice.repository;

import ma.enset.inventoryservice.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

/** Spring Data REST crée l'API /api/products à partir de ce repository. */
@RepositoryRestResource
public interface ProductRepository extends JpaRepository<Product, Long> {
}
