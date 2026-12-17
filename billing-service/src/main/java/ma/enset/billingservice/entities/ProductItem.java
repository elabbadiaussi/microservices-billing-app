package ma.enset.billingservice.entities;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Le prix est celui du jour de la facture : il ne change pas si le produit change de prix. */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProductItem {
    private Long productId;
    private BigDecimal unitPrice;
    private int quantity;
}
