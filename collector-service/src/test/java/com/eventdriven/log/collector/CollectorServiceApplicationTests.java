package com.eventdriven.log.collector;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.kafka.bootstrap-servers=localhost:9092"
})
class CollectorServiceApplicationTests {

    @Test
    void contextLoads() {
        // Context yükleme testi
    }
}

