package com.example.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"eureka.client.service-url.defaultZone=http://localhost:8761/eureka/",
		"eureka.client.enabled=false",
		"cors.allowed-origin-patterns=*"
})
class ApiGatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
