package dev.mike.pulse.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Full stack: HTTP → security → validation → service → JPA → H2 (Flyway-migrated). */
@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private static final String ORDER = """
            {"tableNumber": 4, "items": [{"productId": 1, "quantity": 2}]}
            """;

    @Test
    void productsArePublic() throws Exception {
        mvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void ordersRequireAuthentication() throws Exception {
        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(ORDER))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void staffCannotCreateProducts() throws Exception {
        mvc.perform(post("/api/v1/products").with(httpBasic("staff", "staff-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Tequeños\",\"priceCents\":1800,\"category\":\"STARTER\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidBodyReturnsProblemDetail() throws Exception {
        mvc.perform(post("/api/v1/orders").with(httpBasic("staff", "staff-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tableNumber\": 0, \"items\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.items").exists())
                .andExpect(jsonPath("$.errors.tableNumber").exists());
    }

    @Test
    void fullLifecycleAndIllegalTransition() throws Exception {
        String body = mvc.perform(post("/api/v1/orders").with(httpBasic("staff", "staff-test"))
                        .contentType(MediaType.APPLICATION_JSON).content(ORDER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalCents").value(7200))
                .andReturn().getResponse().getContentAsString();
        JsonNode created = json.readTree(body);
        long id = created.get("id").asLong();

        mvc.perform(patch("/api/v1/orders/{id}/status", id).with(httpBasic("staff", "staff-test"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PREPARING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PREPARING"));

        mvc.perform(patch("/api/v1/orders/{id}/status", id).with(httpBasic("staff", "staff-test"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PAID\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Invalid status transition"));
    }

    @Test
    void unknownOrderIs404() throws Exception {
        mvc.perform(get("/api/v1/orders/999999").with(httpBasic("admin", "admin-test")))
                .andExpect(status().isNotFound());
    }
}
