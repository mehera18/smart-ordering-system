package com.example.project.product_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:product;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.kafka.bootstrap-servers=localhost:9092",
		"spring.kafka.listener.auto-startup=false",
		"spring.kafka.admin.auto-create=false",
		"spring.sql.init.mode=never",
		"jwt.secret=smartoms-test-secret-with-at-least-32-bytes",
		"eureka.client.service-url.defaultZone=http://localhost:8761/eureka/",
		"eureka.client.enabled=false",
		"cors.allowed-origin-patterns=*"
})
class ProductServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
