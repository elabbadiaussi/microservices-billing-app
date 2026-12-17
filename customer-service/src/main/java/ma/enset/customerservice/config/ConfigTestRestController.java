package ma.enset.customerservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Montre les valeurs reçues de config-service. POST /actuator/refresh les relit sans redémarrer. */
@RestController
@RefreshScope
public class ConfigTestRestController {
    @Value("${global.params.p1:}")
    private String p1;
    @Value("${global.params.p2:}")
    private String p2;
    @Value("${customer.params.x:}")
    private String x;
    @Value("${customer.params.y:}")
    private String y;

    @GetMapping("/config-test")
    public Map<String, String> configTest() {
        return Map.of("p1", p1, "p2", p2, "x", x, "y", y);
    }
}
