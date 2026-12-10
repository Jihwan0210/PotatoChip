package com.example.potatochip;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

// 지표는 관리 포트에서만 나오고 서비스 포트에서는 나오지 않아야 한다.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "management.server.port=0")
@AutoConfigureObservability
class ActuatorPrometheusTest {

    @LocalServerPort
    int serverPort;

    @LocalManagementPort
    int managementPort;

    @Autowired
    TestRestTemplate rest;

    @Test
    void 관리_포트에서_지표가_나온다() {
        rest.getForEntity("http://localhost:" + serverPort + "/login", String.class);

        ResponseEntity<String> res = rest.getForEntity(
                "http://localhost:" + managementPort + "/actuator/prometheus", String.class);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).contains("jvm_memory_used_bytes").contains("application=\"potatochip\"");
        // 응답 시간 구간은 설정한 6개와 +Inf만 나온다
        assertThat(res.getBody().lines()
                .filter(l -> l.startsWith("http_server_requests_seconds_bucket") && l.contains("uri=\"/login\""))
                .count()).isEqualTo(7);
    }

    @Test
    void 서비스_포트에서는_지표가_나오지_않는다() {
        ResponseEntity<String> res = rest.getForEntity(
                "http://localhost:" + serverPort + "/actuator/prometheus", String.class);

        assertThat(res.getStatusCode()).isNotEqualTo(HttpStatus.OK);
    }
}
