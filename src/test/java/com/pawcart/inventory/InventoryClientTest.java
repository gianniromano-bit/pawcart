package com.pawcart.inventory;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import com.pawcart.model.Item;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** Client behaviour against a mocked Inventory service (no real server needed). */
class InventoryClientTest {

    private static final String BASE = "http://localhost:8081";

    private MockRestServiceServer server;
    private InventoryClient client;

    @BeforeEach
    void setUp() {
        RestTemplate rest = new RestTemplateBuilder().rootUri(BASE).build();
        server = MockRestServiceServer.bindTo(rest).build();
        client = new InventoryClient(rest, 1L, 0, 10);
    }

    private static Item item(long id) {
        Item i = new Item();
        i.setId(id);
        i.setName("Test Item");
        i.setSku("TEST-01");
        return i;
    }

    @Test
    void createStockPostsTheItemWithDefaultStockLine() {
        server.expect(requestTo(BASE + "/api/stock-levels"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.itemId").value(9))
                .andExpect(jsonPath("$.sku").value("TEST-01"))
                .andExpect(jsonPath("$.itemName").value("Test Item"))
                .andExpect(jsonPath("$.centreId").value(1))
                .andExpect(jsonPath("$.quantity").value(0))
                .andExpect(jsonPath("$.reorderLevel").value(10))
                .andRespond(withStatus(org.springframework.http.HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"id\":11,\"itemId\":9,\"status\":\"OUT\"}"));

        client.createStock(item(9));
        server.verify();
    }

    @Test
    void deleteStockForItemCallsByItemEndpoint() {
        server.expect(requestTo(BASE + "/api/stock-levels/by-item/9"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withNoContent());

        client.deleteStockForItem(9L);
        server.verify();
    }

    @Test
    void stockLevelsPassesFiltersAndParsesTheList() {
        server.expect(requestTo(BASE + "/api/stock-levels?status=LOW"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":3,\"itemId\":2,\"sku\":\"KG-DOG-01\","
                        + "\"itemName\":\"Classic Chew Toy\",\"centreId\":1,\"centreName\":\"GTA Hub\","
                        + "\"quantity\":8,\"reorderLevel\":10,\"status\":\"LOW\","
                        + "\"lastUpdated\":\"2026-12-13T10:15:30\",\"somethingNew\":true}]",
                        MediaType.APPLICATION_JSON));

        List<StockLevelDto> levels = client.stockLevels(null, "LOW");

        assertEquals(1, levels.size());
        assertEquals("Classic Chew Toy", levels.get(0).itemName());
        assertEquals("LOW", levels.get(0).status());
        assertEquals(8, levels.get(0).quantity());
        server.verify();
    }

    @Test
    void stockLevelsWithoutFiltersHasNoQueryString() {
        server.expect(requestTo(BASE + "/api/stock-levels"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertTrue(client.stockLevels(null, null).isEmpty());
        server.verify();
    }

    @Test
    void summaryParsesTotalsAndPerCentreLines() {
        server.expect(requestTo(BASE + "/api/stock/summary"))
                .andRespond(withSuccess("{\"generatedAt\":\"2026-12-13T10:15:30\",\"totalUnits\":291,"
                        + "\"totalLines\":10,\"lowStockCount\":1,\"outOfStockCount\":1,"
                        + "\"byCentre\":[{\"centreId\":1,\"centreName\":\"GTA Hub\",\"lines\":5,"
                        + "\"totalUnits\":135,\"lowStockCount\":1,\"outOfStockCount\":1}],"
                        + "\"lowStockItems\":[]}", MediaType.APPLICATION_JSON));

        StockSummaryDto s = client.summary(null);

        assertEquals(291, s.totalUnits());
        assertEquals(10, s.totalLines());
        assertEquals("GTA Hub", s.byCentre().get(0).centreName());
        assertNotNull(s.generatedAt());
        server.verify();
    }

    @Test
    void serverErrorCountsAsOffline() {
        server.expect(requestTo(BASE + "/api/stock/summary")).andRespond(withServerError());

        RestClientException e = assertThrows(HttpServerErrorException.class, () -> client.summary(null));
        assertTrue(InventoryClient.isOffline(e));
        assertEquals("Inventory service offline", InventoryClient.describe(e));
    }

    @Test
    void conflictIsARejectionNotOffline() {
        server.expect(requestTo(BASE + "/api/stock-levels"))
                .andRespond(withStatus(org.springframework.http.HttpStatus.CONFLICT));

        RestClientException e = assertThrows(HttpClientErrorException.class, () -> client.createStock(item(1)));
        assertFalse(InventoryClient.isOffline(e));
        assertTrue(InventoryClient.describe(e).contains("409"));
    }

    @Test
    void unreachableServiceThrowsResourceAccessExceptionAndIsOffline() {
        // Nothing listens on port 1, so the connection is refused straight away.
        RestTemplate rest = new RestTemplateBuilder()
                .rootUri("http://localhost:1")
                .setConnectTimeout(Duration.ofMillis(500))
                .setReadTimeout(Duration.ofMillis(500))
                .build();
        InventoryClient offline = new InventoryClient(rest, 1L, 0, 10);

        RestClientException e = assertThrows(ResourceAccessException.class, () -> offline.summary(null));
        assertTrue(InventoryClient.isOffline(e));
        assertEquals("Inventory service offline", InventoryClient.describe(e));
    }
}
