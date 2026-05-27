package pl.edu.pl.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRequireTokenForProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowDeleteForProductOwner() throws Exception {
        String username = "user_" + System.nanoTime();
        String userToken = registerAndGetToken(username, "user123");

        String productPayload = """
                {
                  "name": "Telefon",
                  "price": 1499.99,
                  "description": "Nowy model"
                }
                """;

        String createResponse = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productPayload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long productId = extractLongValue(createResponse, "\"id\":");

        mockMvc.perform(delete("/api/products/" + productId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldBlockDeleteForOtherUser() throws Exception {
        String owner = "owner_" + System.nanoTime();
        String other = "other_" + System.nanoTime();
        String ownerToken = registerAndGetToken(owner, "user123");
        String otherToken = registerAndGetToken(other, "user123");

        String productPayload = """
                {
                  "name": "Telefon",
                  "price": 1499.99,
                  "description": "Nowy model"
                }
                """;

        String createResponse = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productPayload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long productId = extractLongValue(createResponse, "\"id\":");

        mockMvc.perform(delete("/api/products/" + productId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowDeleteForAdmin() throws Exception {
        String adminToken = loginAndGetToken("admin", "admin123");

        String productPayload = """
                {
                  "name": "Monitor",
                  "price": 899.99,
                  "description": "27 cali"
                }
                """;

        String createResponse = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productPayload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long productId = extractLongValue(createResponse, "\"id\":");

        mockMvc.perform(delete("/api/products/" + productId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    private String registerAndGetToken(String username, String password) throws Exception {
        String payload = """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return readToken(response);
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String payload = """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return readToken(response);
    }

    private String readToken(String json) throws Exception {
        String marker = "\"token\":\"";
        int start = json.indexOf(marker);
        if (start < 0) {
            throw new IllegalStateException("Brak tokenu w odpowiedzi: " + json);
        }
        int valueStart = start + marker.length();
        int valueEnd = json.indexOf("\"", valueStart);
        return json.substring(valueStart, valueEnd);
    }

    private Long extractLongValue(String json, String marker) {
        int start = json.indexOf(marker);
        if (start < 0) {
            throw new IllegalStateException("Brak pola " + marker + " w odpowiedzi: " + json);
        }
        int valueStart = start + marker.length();
        int valueEnd = valueStart;
        while (valueEnd < json.length() && Character.isDigit(json.charAt(valueEnd))) {
            valueEnd++;
        }
        return Long.parseLong(json.substring(valueStart, valueEnd));
    }
}
