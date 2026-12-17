package ma.enset.billingservice.feign;

import java.math.BigDecimal;

public record Product(Long id, String name, BigDecimal price) {
}
