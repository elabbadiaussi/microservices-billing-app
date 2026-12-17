package ma.enset.billingservice.service;

import lombok.RequiredArgsConstructor;
import ma.enset.billingservice.dtos.BillRequestDTO;
import ma.enset.billingservice.dtos.BillResponseDTO;
import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.entities.ProductItem;
import ma.enset.billingservice.feign.Customer;
import ma.enset.billingservice.feign.CustomerRestClient;
import ma.enset.billingservice.feign.Product;
import ma.enset.billingservice.feign.ProductRestClient;
import ma.enset.billingservice.repository.BillRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BillService {
    private final BillRepository billRepository;
    private final CustomerRestClient customerClient;
    private final ProductRestClient productClient;

    public List<BillResponseDTO> getBills() {
        Lookup lookup = new Lookup();
        return billRepository.findAll().stream().map(lookup::toDTO).toList();
    }

    public Optional<BillResponseDTO> getBill(Long id) {
        return billRepository.findById(id).map(new Lookup()::toDTO);
    }

    /** Le client et les produits doivent exister. Le prix vient d'inventory-service, jamais de la requête. */
    public BillResponseDTO createBill(BillRequestDTO request) {
        Lookup lookup = new Lookup();
        lookup.customer(request.customerId());
        List<ProductItem> items = request.items().stream()
                .map(item -> new ProductItem(item.productId(), lookup.product(item.productId()).price(), item.quantity()))
                .toList();
        return lookup.toDTO(billRepository.save(new Bill(LocalDate.now(), request.customerId(), items)));
    }

    /** Pendant une requête, chaque client et chaque produit est demandé une seule fois. */
    private class Lookup {
        private final Map<Long, Customer> customers = new HashMap<>();
        private final Map<Long, Product> products = new HashMap<>();

        Customer customer(Long id) {
            return customers.computeIfAbsent(id, customerClient::getCustomerById);
        }

        Product product(Long id) {
            return products.computeIfAbsent(id, productClient::getProductById);
        }

        BillResponseDTO toDTO(Bill bill) {
            List<BillResponseDTO.Item> items = bill.getProductItems().stream()
                    .map(item -> new BillResponseDTO.Item(item.getProductId(), product(item.getProductId()).name(),
                            item.getUnitPrice(), item.getQuantity()))
                    .toList();
            BigDecimal total = items.stream()
                    .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new BillResponseDTO(bill.getId(), bill.getBillingDate(), customer(bill.getCustomerId()), total, items);
        }
    }
}
