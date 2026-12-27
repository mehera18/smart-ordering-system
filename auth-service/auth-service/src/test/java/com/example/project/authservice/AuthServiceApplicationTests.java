package com.example.project.authservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auth;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.datasource.driver-class-name=org.h2.Driver",
        "jwt.secret=smartoms-test-secret-with-at-least-32-bytes",
    "eureka.client.service-url.defaultZone=http://localhost:8761/eureka/",
    "cors.allowed-origin-patterns=*",
        "eureka.client.enabled=false"
})
class AuthServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}