package gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "passerelle.lecture-active=false")
class GatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
