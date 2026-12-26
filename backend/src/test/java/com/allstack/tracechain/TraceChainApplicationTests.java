package com.allstack.tracechain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TraceChainApplicationTests {
    @Autowired
    private TestRestTemplate rest;

    @Test
    void healthAndGenealogyLookupWork() {
        ResponseEntity<Map> health = rest.getForEntity("/api/health", Map.class);
        assertThat(health.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(health.getBody().get("status")).isEqualTo("ok");

        ResponseEntity<Map> lookup = rest.getForEntity("/api/trace/lookup/RAW-AL-100", Map.class);
        assertThat(lookup.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(lookup.getBody().get("found")).isEqualTo(true);

        ResponseEntity<Map> missing = rest.getForEntity("/api/trace/lookup/DOES-NOT-EXIST", Map.class);
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void duplicateLotReturnsConflictAndMissingRecallReturnsNotFound() {
        String code = "LOT-TEST-" + System.currentTimeMillis();
        Map<String, String> payload = Map.of("lot_code", code, "material_name", "Test Steel");
        ResponseEntity<Map> created = rest.postForEntity("/api/trace/lots", payload, Map.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<Map> dup = rest.postForEntity("/api/trace/lots", payload, Map.class);
        assertThat(dup.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Map> missingRecall = rest.postForEntity("/api/trace/recall/NO-SUCH-LOT", null, Map.class);
        assertThat(missingRecall.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
