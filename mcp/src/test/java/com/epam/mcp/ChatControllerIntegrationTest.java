package com.epam.mcp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)

@AutoConfigureMockMvc

public class ChatControllerIntegrationTest {
	@Autowired
	MockMvc mockMvc;

	@Test
	void testGenerateEndpointRealCall() throws Exception {
		mockMvc.perform(MockMvcRequestBuilders.get("/ai/generate")
				.param("message", "Hello Ollama"))
				.andExpect(MockMvcResultMatchers.status().isOk());

	}
}
