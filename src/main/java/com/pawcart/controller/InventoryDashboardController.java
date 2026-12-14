package com.pawcart.controller;

import com.pawcart.inventory.InventoryClient;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

/**
 * Admin inventory dashboard: shows /api/stock/summary and /api/stock-levels from the Inventory
 * service. ADMIN only (see SecurityConfig). If the service is down the page still renders,
 * with an "Inventory service offline" banner instead of data.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class InventoryDashboardController {

    private static final Set<String> STATUSES = Set.of("OK", "LOW", "OUT");

    private final InventoryClient inventory;

    @GetMapping("/inventory")
    String dashboard(@RequestParam(required = false) String status, Model m) {
        String filter = status != null && STATUSES.contains(status.toUpperCase()) ? status.toUpperCase() : null;
        m.addAttribute("status", filter);
        try {
            m.addAttribute("summary", inventory.summary(null));
            m.addAttribute("stock", inventory.stockLevels(null, filter));
        } catch (RestClientException e) {
            m.addAttribute("inventoryError", InventoryClient.describe(e));
            m.addAttribute("inventoryOffline", InventoryClient.isOffline(e));
        }
        return "admin/inventory";
    }
}
