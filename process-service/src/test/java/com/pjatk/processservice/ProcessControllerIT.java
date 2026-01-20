package com.pjatk.processervice;

import com.pjatk.grpc.resource.ItemResponse;
import com.pjatk.processservice.integration.ResourceClient;
import com.pjatk.processservice.repository.ExchangeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProcessControllerIT {

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:latest");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.12-management");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExchangeRepository exchangeRepository;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private ResourceClient resourceClient;

    @BeforeEach
    void setUp() {
        exchangeRepository.deleteAll();
    }

    @Test
    void createProposal_ShouldReturn200() throws Exception {
        when(resourceClient.getItem("item1")).thenReturn(
                ItemResponse.newBuilder().setItemId("item1").setOwnerId("user1").setIsAvailable(true).build()
        );
        when(resourceClient.getItem("item2")).thenReturn(
                ItemResponse.newBuilder().setItemId("item2").setOwnerId("user2").setIsAvailable(true).build()
        );

        String jsonBody = """
            {
                "offeredItemId": "item1",
                "requestedItemId": "item2"
            }
        """;

        mockMvc.perform(post("/api/exchanges")
                        .with(jwt().jwt(jwt -> jwt.subject("user1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk());
    }
}
