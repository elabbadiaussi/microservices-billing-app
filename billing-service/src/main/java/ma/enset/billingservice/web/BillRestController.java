package ma.enset.billingservice.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.enset.billingservice.dtos.BillRequestDTO;
import ma.enset.billingservice.dtos.BillResponseDTO;
import ma.enset.billingservice.service.BillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillRestController {
    private final BillService billService;

    @GetMapping
    public List<BillResponseDTO> bills() {
        return billService.getBills();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BillResponseDTO> bill(@PathVariable Long id) {
        return ResponseEntity.of(billService.getBill(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponseDTO create(@Valid @RequestBody BillRequestDTO request) {
        return billService.createBill(request);
    }
}
