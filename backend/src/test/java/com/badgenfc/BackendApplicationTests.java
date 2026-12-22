package com.badgenfc;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(BaseDeTestConfig.class)
class BackendApplicationTests extends TestIntegration {

	@Test
	void contextLoads() {
	}

}
