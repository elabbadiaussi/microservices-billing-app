package ma.enset.billingservice.dtos;

import ma.enset.billingservice.feign.Customer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BillResponseDTO(Long id, LocalDate billingDate, Customer customer, BigDecimal total, List<Item> items) {

    public record Item(Long productId, String productName, BigDecimal unitPrice, int quantity) {
    }
}
