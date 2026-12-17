package ma.enset.billingservice;

import feign.FeignException;
import feign.Request;
import ma.enset.billingservice.feign.Customer;
import ma.enset.billingservice.feign.CustomerRestClient;
import ma.enset.billingservice.feign.Product;
import ma.enset.billingservice.feign.ProductRestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "eureka.client.enabled=false"})
@AutoConfigureMockMvc
class BillApiTest {
    @Autowired
    MockMvc mvc;
    @MockitoBean
    CustomerRestClient customerClient;
    @MockitoBean
    ProductRestClient productClient;

    @BeforeEach
    void otherServices() {
        when(customerClient.getCustomerById(anyLong())).thenReturn(new Customer(1L, "Mohamed", "mohamed@gmail.com"));
        when(productClient.getProductById(anyLong())).thenReturn(new Product(1L, "Ordinateur", new BigDecimal("3000")));
    }

    @Test
    void readsABillWithCustomerAndProducts() throws Exception {
        mvc.perform(get("/api/bills/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.customer.name").value("Mohamed"))
                .andExpect(jsonPath("$.items[0].productName").value("Ordinateur"))
                .andExpect(jsonPath("$.total").value(5798.0));
        mvc.perform(get("/api/bills/999")).andExpect(status().isNotFound());
    }

    @Test
    void createsABillWithTheCurrentPriceAndAsksForEachProductOnce() throws Exception {
        create("{\"customerId\":1,\"items\":[{\"productId\":1,\"quantity\":2},{\"productId\":1,\"quantity\":1}]}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(9000.0));
        verify(productClient, times(1)).getProductById(1L);
    }

    @Test
    void refusesInvalidRequests() throws Exception {
        create("{\"customerId\":1,\"items\":[]}").andExpect(status().isBadRequest());
        create("{\"customerId\":1,\"items\":[{\"productId\":1,\"quantity\":0}]}").andExpect(status().isBadRequest());
    }

    @Test
    void refusesAnUnknownCustomerAndReportsAnUnavailableService() throws Exception {
        Request request = Request.create(Request.HttpMethod.GET, "/", Map.of(), null, null, null);
        String body = "{\"customerId\":9,\"items\":[{\"productId\":1,\"quantity\":1}]}";
        when(customerClient.getCustomerById(9L)).thenThrow(new FeignException.NotFound("", request, null, null));
        create(body).andExpect(status().isBadRequest());
        doThrow(new FeignException.ServiceUnavailable("", request, null, null)).when(customerClient).getCustomerById(9L);
        create(body).andExpect(status().isServiceUnavailable());
    }

    private ResultActions create(String body) throws Exception {
        return mvc.perform(post("/api/bills").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
