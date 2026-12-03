package com.musthave.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "musthave.import.enabled=false")
class MusthaveApiApplicationTests {
	@Test
	void contextLoads() {
	}

}
