package ma.enset.billingservice.entities;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/** La facture garde seulement l'identifiant du client, qui appartient à customer-service. */
@Entity
@Getter
@NoArgsConstructor
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate billingDate;
    private Long customerId;
    @ElementCollection(fetch = FetchType.EAGER)
    private List<ProductItem> productItems;

    public Bill(LocalDate billingDate, Long customerId, List<ProductItem> productItems) {
        this.billingDate = billingDate;
        this.customerId = customerId;
        this.productItems = productItems;
    }
}
