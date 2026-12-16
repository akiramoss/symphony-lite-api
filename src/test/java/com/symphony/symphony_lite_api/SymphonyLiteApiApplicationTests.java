package com.symphony.symphony_lite_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SymphonyLiteApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
